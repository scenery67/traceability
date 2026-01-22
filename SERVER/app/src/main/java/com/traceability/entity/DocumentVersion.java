package com.traceability.entity;

import javax.persistence.*;
import java.time.LocalDateTime;

@Entity
@Table(
    name = "document_versions",
    uniqueConstraints = @UniqueConstraint(columnNames = {"document_id", "version_label"})
)
public class DocumentVersion {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "document_id", nullable = false)
    private Document document;

    // LOCK 이후 수정 불가
    @Column(name = "version_label", nullable = false)
    private String versionLabel;

    @Enumerated(EnumType.STRING)
    // LOCK 이후 수정 불가 (DRAFT -> LOCKED 전환만 허용)
    @Column(nullable = false)
    private DocumentVersionStatus status = DocumentVersionStatus.DRAFT;

    private LocalDateTime lockedAt;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;

    @PrePersist
    protected void onCreate() {
        createdAt = LocalDateTime.now();
        updatedAt = createdAt;
        if (status == null) {
            status = DocumentVersionStatus.DRAFT;
        }
    }

    @PreUpdate
    protected void onUpdate() {
        updatedAt = LocalDateTime.now();
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public Document getDocument() { return document; }
    public void setDocument(Document document) { this.document = document; }

    public String getVersionLabel() { return versionLabel; }
    public void setVersionLabel(String versionLabel) { this.versionLabel = versionLabel; }

    public DocumentVersionStatus getStatus() { return status; }
    public void setStatus(DocumentVersionStatus status) { this.status = status; }

    public LocalDateTime getLockedAt() { return lockedAt; }
    public void setLockedAt(LocalDateTime lockedAt) { this.lockedAt = lockedAt; }

    public LocalDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }

    public LocalDateTime getUpdatedAt() { return updatedAt; }
    public void setUpdatedAt(LocalDateTime updatedAt) { this.updatedAt = updatedAt; }
}
