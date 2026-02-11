package com.docuquery.controller;

import com.docuquery.dto.*;
import com.docuquery.entity.*;
import com.docuquery.service.DocumentService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import java.io.IOException;
import java.util.List;

@RestController
@RequestMapping("/api/documents")
@CrossOrigin(origins = "*")
public class DocumentController {

    @Autowired
    private DocumentService documentService;

    // Upload file
    @PostMapping("/upload")
    public ResponseEntity<FileUploadResponse> uploadFile(
            @RequestParam("file") MultipartFile file) throws IOException {
        FileUploadResponse response = documentService.uploadFile(file);
        return ResponseEntity.ok(response);
    }

    // Ask question
    @PostMapping("/ask")
    public ResponseEntity<QuestionResponse> askQuestion(
            @RequestBody QuestionRequest request) {
        QuestionResponse response = documentService.askQuestion(request);
        return ResponseEntity.ok(response);
    }

    // Get all documents
    @GetMapping("/all")
    public ResponseEntity<List<Document>> getAllDocuments() {
        return ResponseEntity.ok(documentService.getAllDocuments());
    }

    // Get Q&A history
    @GetMapping("/history/{documentId}")
    public ResponseEntity<List<QAHistory>> getHistory(
            @PathVariable Long documentId) {
        return ResponseEntity.ok(documentService.getHistory(documentId));
    }
}