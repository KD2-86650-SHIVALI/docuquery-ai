package com.docuquery.repository;

import com.docuquery.entity.Chunk;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import java.util.List;

public interface ChunkRepository extends JpaRepository<Chunk, Long> {

    List<Chunk> findByDocumentId(Long documentId);

    @Query("SELECT c FROM Chunk c WHERE c.document.id = :docId AND LOWER(c.content) LIKE LOWER(CONCAT('%', :keyword, '%'))")
    List<Chunk> searchByKeyword(Long docId, String keyword);
}