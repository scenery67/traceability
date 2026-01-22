package com.traceability.service;

import com.traceability.entity.Document;
import com.traceability.exception.NotFoundException;
import com.traceability.repository.DocumentRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class DocumentService {

    private final DocumentRepository documentRepository;

    public DocumentService(DocumentRepository documentRepository) {
        this.documentRepository = documentRepository;
    }

    @Transactional
    public Document createDocument(String title, String description) {
        Document document = new Document();
        document.setTitle(title);
        document.setDescription(description);
        return documentRepository.save(document);
    }

    @Transactional
    public Document updateDocument(Long documentId, String title, String description) {
        Document document = getDocumentOrThrow(documentId);
        if (title != null) {
            document.setTitle(title);
        }
        if (description != null) {
            document.setDescription(description);
        }
        return documentRepository.save(document);
    }

    @Transactional(readOnly = true)
    public Document getDocumentOrThrow(Long documentId) {
        return documentRepository.findById(documentId)
            .orElseThrow(() -> new NotFoundException("Document not found: " + documentId));
    }
}
