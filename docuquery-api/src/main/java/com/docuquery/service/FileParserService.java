package com.docuquery.service;

import org.apache.pdfbox.pdmodel.PDDocument;
import org.apache.pdfbox.text.PDFTextStripper;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;
import java.io.*;
import java.nio.charset.StandardCharsets;

@Service
public class FileParserService {

    public String parseFile(MultipartFile file) throws IOException {
        String fileName = file.getOriginalFilename();
        String extension = getExtension(fileName);

        switch (extension) {
            case "txt":
                return parseTxt(file);
            case "csv":
                return parseCsv(file);
            case "json":
                return parseJson(file);
            case "pdf":
                return parsePdf(file);
            default:
                throw new IllegalArgumentException("Unsupported file type: " + extension);
        }
    }

    private String parseTxt(MultipartFile file) throws IOException {
        return new String(file.getBytes(), StandardCharsets.UTF_8);
    }

    private String parseCsv(MultipartFile file) throws IOException {
        return new String(file.getBytes(), StandardCharsets.UTF_8);
    }

    private String parseJson(MultipartFile file) throws IOException {
        return new String(file.getBytes(), StandardCharsets.UTF_8);
    }

    private String parsePdf(MultipartFile file) throws IOException {
        PDDocument document = PDDocument.load(file.getInputStream());
        PDFTextStripper stripper = new PDFTextStripper();
        String text = stripper.getText(document);
        document.close();
        return text;
    }

    public String getExtension(String fileName) {
        if (fileName == null) return "";
        int lastDot = fileName.lastIndexOf(".");
        if (lastDot == -1) return "";
        return fileName.substring(lastDot + 1).toLowerCase();
    }
}