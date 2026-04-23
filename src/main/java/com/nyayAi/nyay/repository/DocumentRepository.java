package com.nyayAi.nyay.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import com.nyayAi.nyay.entity.Case;
import com.nyayAi.nyay.entity.Document;

public interface DocumentRepository extends JpaRepository<Document, Long>{
	 List<Document> findByCourtCase(Case courtCase);
	    List<Document> findByCourtCaseAndDocumentType(Case courtCase, Document.DocumentType type);
}
