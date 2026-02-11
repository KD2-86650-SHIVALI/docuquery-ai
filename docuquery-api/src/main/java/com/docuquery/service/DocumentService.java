package com.docuquery.service;

import com.docuquery.dto.*;
import com.docuquery.entity.*;
import com.docuquery.repository.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;
import java.io.IOException;
import java.util.*;
import java.util.stream.Collectors;

@Service
public class DocumentService {

    @Autowired
    private DocumentRepository documentRepository;

    @Autowired
    private ChunkRepository chunkRepository;

    @Autowired
    private QAHistoryRepository qaHistoryRepository;

    @Autowired
    private FileParserService fileParserService;

    @Autowired
    private ChunkingService chunkingService;
    
    @Autowired
    private GroqService groqService;
    
    @Autowired
    private CalculationService calculationService;

    

    // Upload and process file
    public FileUploadResponse uploadFile(MultipartFile file) throws IOException {

        // 1. Parse file content
        String content = fileParserService.parseFile(file);
        String extension = fileParserService.getExtension(file.getOriginalFilename());

        // 2. Chunk the content
        List<String> chunks;
        if (extension.equals("csv")) {
            chunks = chunkingService.chunkCsv(content);
        } else {
            chunks = chunkingService.chunkText(content);
        }

        // 3. Save document
        Document document = new Document();
        document.setFileName(file.getOriginalFilename());
        document.setFileType(extension);
        document.setTotalChunks(chunks.size());
        document = documentRepository.save(document);

        // 4. Save chunks
        for (int i = 0; i < chunks.size(); i++) {
            Chunk chunk = new Chunk();
            chunk.setDocument(document);
            chunk.setChunkIndex(i);
            chunk.setContent(chunks.get(i));
            chunk.setKeywords(chunkingService.extractKeywords(chunks.get(i)));
            chunkRepository.save(chunk);
        }

        return new FileUploadResponse(
                document.getId(),
                document.getFileName(),
                document.getFileType(),
                document.getTotalChunks(),
                "File uploaded and processed successfully!"
        );
    }

    // Ask question about a document
    public QuestionResponse askQuestion(QuestionRequest request) {

        // 1. Find relevant chunks
        String[] words = request.getQuestion().toLowerCase().split(" ");
        Set<Chunk> relevantChunks = new LinkedHashSet<>();

        for (String word : words) {
            if (word.length() > 2) {
                List<Chunk> found = chunkRepository.searchByKeyword(
                        request.getDocumentId(), word);
                relevantChunks.addAll(found);
            }
        }

        // 2. If no keyword match, get all chunks
        if (relevantChunks.isEmpty()) {
            relevantChunks.addAll(chunkRepository.findByDocumentId(request.getDocumentId()));
        }

        // 3. Build context
        String context = relevantChunks.stream()
                .limit(5)
                .map(Chunk::getContent)
                .collect(Collectors.joining("\n\n"));

        // 4. Generate pre-calculated summary for CSV files
        Document doc = documentRepository.findById(request.getDocumentId()).orElse(null);
        String calculatedData = "";
        if (doc != null && doc.getFileType().equals("csv")) {
            calculatedData = calculationService.generateSummary(context);
        }

        // 5. Call AI with both raw data AND calculated summary
        String fullContext = context + "\n\n" + calculatedData;
        String answer = groqService.askQuestion(fullContext, request.getQuestion());

        // 6. Save Q&A history
        if (doc != null) {
            QAHistory qa = new QAHistory();
            qa.setDocument(doc);
            qa.setQuestion(request.getQuestion());
            qa.setAnswer(answer);
            qaHistoryRepository.save(qa);
        }

        return new QuestionResponse(
                request.getQuestion(),
                answer,
                request.getDocumentId()
        );
    }
    // Get all documents
    public List<Document> getAllDocuments() {
        return documentRepository.findAll();
    }

    // Get Q&A history for a document
    public List<QAHistory> getHistory(Long documentId) {
        return qaHistoryRepository.findByDocumentIdOrderByCreatedAtDesc(documentId);
    }
}