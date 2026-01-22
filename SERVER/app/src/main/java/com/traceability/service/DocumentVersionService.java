package com.traceability.service;

import com.traceability.entity.Document;
import com.traceability.entity.DocumentVersion;
import com.traceability.entity.DocumentVersionStatus;
import com.traceability.exception.LockedDocumentVersionException;
import com.traceability.exception.NotFoundException;
import com.traceability.repository.DocumentRepository;
import com.traceability.repository.DocumentVersionRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;

@Service
public class DocumentVersionService {

    private final DocumentRepository documentRepository;
    private final DocumentVersionRepository documentVersionRepository;

    public DocumentVersionService(DocumentRepository documentRepository,
                                  DocumentVersionRepository documentVersionRepository) {
        this.documentRepository = documentRepository;
        this.documentVersionRepository = documentVersionRepository;
    }

    @Transactional
    public DocumentVersion createVersion(Long documentId, String versionLabel) {
        Document document = documentRepository.findById(documentId)
            .orElseThrow(() -> new NotFoundException("Document not found: " + documentId));
        DocumentVersion version = new DocumentVersion();
        version.setDocument(document);
        version.setVersionLabel(versionLabel);
        version.setStatus(DocumentVersionStatus.DRAFT);
        return documentVersionRepository.save(version);
    }

    @Transactional
    public DocumentVersion lockVersion(Long documentVersionId) {
        DocumentVersion version = getVersionOrThrow(documentVersionId);
        if (version.getStatus() == DocumentVersionStatus.LOCKED) {
            return version;
        }
        version.setStatus(DocumentVersionStatus.LOCKED);
        version.setLockedAt(LocalDateTime.now());
        return documentVersionRepository.save(version);
    }

    @Transactional(readOnly = true)
    public DocumentVersion getVersionOrThrow(Long documentVersionId) {
        return documentVersionRepository.findById(documentVersionId)
            .orElseThrow(() -> new NotFoundException("DocumentVersion not found: " + documentVersionId));
    }

    @Transactional(readOnly = true)
    public void assertEditable(DocumentVersion version) {
        if (version.getStatus() == DocumentVersionStatus.LOCKED) {
            throw new LockedDocumentVersionException("DocumentVersion is locked: " + version.getId());
        }
    }
}
