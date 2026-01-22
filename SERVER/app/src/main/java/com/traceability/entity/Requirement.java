package com.traceability.entity;

import javax.persistence.*;
import java.time.LocalDateTime;

@Entity
@Table(
    name = "requirements",
    uniqueConstraints = @UniqueConstraint(columnNames = {"document_version_id", "requirement_uid"})
)
public class Requirement {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "document_version_id", nullable = false)
    private DocumentVersion documentVersion;

    // Immutable: Requirement ID는 생성 후 변경 불가
    @Column(name = "requirement_uid", nullable = false)
    private String requirementUid;

    // LOCK 이후 수정 불가
    @Column(nullable = false)
    private String title;

    // LOCK 이후 수정 불가
    @Column(name = "description_plain", columnDefinition = "TEXT")
    private String descriptionPlain;

    // LOCK 이후 수정 불가
    @Column(name = "description_rich", columnDefinition = "TEXT")
    private String descriptionRich;

    @Enumerated(EnumType.STRING)
    // LOCK 이후 수정 불가
    @Column(nullable = false)
    private RequirementType type = RequirementType.SOFTWARE;

    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;

    @PrePersist
    protected void onCreate() {
        createdAt = LocalDateTime.now();
        updatedAt = createdAt;
        if (type == null) {
            type = RequirementType.SOFTWARE;
        }
    }

    @PreUpdate
    protected void onUpdate() {
        updatedAt = LocalDateTime.now();
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public DocumentVersion getDocumentVersion() { return documentVersion; }
    public void setDocumentVersion(DocumentVersion documentVersion) { this.documentVersion = documentVersion; }

    public String getRequirementUid() { return requirementUid; }
    public void setRequirementUid(String requirementUid) { this.requirementUid = requirementUid; }

    public String getTitle() { return title; }
    public void setTitle(String title) { this.title = title; }

    public String getDescriptionPlain() { return descriptionPlain; }
    public void setDescriptionPlain(String descriptionPlain) { this.descriptionPlain = descriptionPlain; }

    public String getDescriptionRich() { return descriptionRich; }
    public void setDescriptionRich(String descriptionRich) { this.descriptionRich = descriptionRich; }

    public RequirementType getType() { return type; }
    public void setType(RequirementType type) { this.type = type; }

    public LocalDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }

    public LocalDateTime getUpdatedAt() { return updatedAt; }
    public void setUpdatedAt(LocalDateTime updatedAt) { this.updatedAt = updatedAt; }
}
