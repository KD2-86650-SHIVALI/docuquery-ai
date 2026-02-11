package com.docuquery.dto;

import lombok.*;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class QuestionResponse {
    private String question;
    private String answer;
    private Long documentId;
}