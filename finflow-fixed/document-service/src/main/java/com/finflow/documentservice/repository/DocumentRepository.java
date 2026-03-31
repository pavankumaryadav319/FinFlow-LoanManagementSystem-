package com.finflow.documentservice.repository;

import com.finflow.documentservice.entity.Document;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface DocumentRepository extends JpaRepository<Document, Long> {
    List<Document> findByApplicationId(Long applicationId);
    List<Document> findByUploadedBy(Long uploadedBy);
    List<Document> findByStatus(Document.DocumentStatus status);
    List<Document> findByApplicationIdAndDocumentType(Long applicationId, String documentType);
}
