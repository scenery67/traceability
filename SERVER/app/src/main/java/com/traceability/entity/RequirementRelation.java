package com.traceability.entity;

import javax.persistence.*;
import java.time.LocalDateTime;

@Entity
@Table(
    name = "requirement_relations",
    uniqueConstraints = @UniqueConstraint(columnNames = {"from_requirement_id", "to_requirement_id", "relation_type"})
)
public class RequirementRelation {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    // LOCK 이후 수정 불가
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "from_requirement_id", nullable = false)
    private Requirement fromRequirement;

    // LOCK 이후 수정 불가
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "to_requirement_id", nullable = false)
    private Requirement toRequirement;

    @Enumerated(EnumType.STRING)
    // LOCK 이후 수정 불가
    @Column(name = "relation_type", nullable = false)
    private RequirementRelationType relationType;

    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
    private LocalDateTime deletedAt;

    @PrePersist
    protected void onCreate() {
        createdAt = LocalDateTime.now();
        updatedAt = createdAt;
    }

    @PreUpdate
    protected void onUpdate() {
        updatedAt = LocalDateTime.now();
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public Requirement getFromRequirement() { return fromRequirement; }
    public void setFromRequirement(Requirement fromRequirement) { this.fromRequirement = fromRequirement; }

    public Requirement getToRequirement() { return toRequirement; }
    public void setToRequirement(Requirement toRequirement) { this.toRequirement = toRequirement; }

    public RequirementRelationType getRelationType() { return relationType; }
    public void setRelationType(RequirementRelationType relationType) { this.relationType = relationType; }

    public LocalDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }

    public LocalDateTime getUpdatedAt() { return updatedAt; }
    public void setUpdatedAt(LocalDateTime updatedAt) { this.updatedAt = updatedAt; }

    public LocalDateTime getDeletedAt() { return deletedAt; }
    public void setDeletedAt(LocalDateTime deletedAt) { this.deletedAt = deletedAt; }
}
