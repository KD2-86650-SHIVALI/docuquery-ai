package com.docuquery.dto;

import lombok.*;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class FileUploadResponse {
    private Long documentId;
    private String fileName;
    private String fileType;
    private int totalChunks;
    private String message;
}