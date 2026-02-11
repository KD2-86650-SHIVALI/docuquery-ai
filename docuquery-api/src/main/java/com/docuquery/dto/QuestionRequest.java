package com.docuquery.dto;

import lombok.*;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class QuestionRequest {
    private Long documentId;
    private String question;
}