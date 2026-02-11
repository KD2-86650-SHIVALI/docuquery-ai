package com.docuquery.repository;

import com.docuquery.entity.QAHistory;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface QAHistoryRepository extends JpaRepository<QAHistory, Long> {
    List<QAHistory> findByDocumentIdOrderByCreatedAtDesc(Long documentId);
    List<QAHistory> findByUserIdOrderByCreatedAtDesc(Long userId);
}