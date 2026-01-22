package com.traceability.entity;

import javax.persistence.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "requirement_histories")
public class RequirementHistory {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "requirement_id", nullable = false)
    private Requirement requirement;

    @Column(name = "snapshot_json", nullable = false, columnDefinition = "TEXT")
    private String snapshotJson;

    @Column(name = "changed_fields_json", columnDefinition = "TEXT")
    private String changedFieldsJson;

    @Enumerated(EnumType.STRING)
    @Column(name = "change_type", nullable = false)
    private RequirementHistoryChangeType changeType;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "changed_by_user_id")
    private User changedBy;

    @Column(name = "changed_at", nullable = false)
    private LocalDateTime changedAt;

    @Column(name = "mutable_flag", nullable = false)
    private boolean mutableFlag = false;

    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;

    @PrePersist
    protected void onCreate() {
        if (changedAt == null) {
            changedAt = LocalDateTime.now();
        }
        if (createdAt == null) {
            createdAt = LocalDateTime.now();
        }
        if (updatedAt == null) {
            updatedAt = createdAt;
        }
        if (changeType == null) {
            changeType = RequirementHistoryChangeType.UPDATE;
        }
    }

    @PreUpdate
    protected void onUpdate() {
        updatedAt = LocalDateTime.now();
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public Requirement getRequirement() { return requirement; }
    public void setRequirement(Requirement requirement) { this.requirement = requirement; }

    public String getSnapshotJson() { return snapshotJson; }
    public void setSnapshotJson(String snapshotJson) { this.snapshotJson = snapshotJson; }

    public String getChangedFieldsJson() { return changedFieldsJson; }
    public void setChangedFieldsJson(String changedFieldsJson) { this.changedFieldsJson = changedFieldsJson; }

    public RequirementHistoryChangeType getChangeType() { return changeType; }
    public void setChangeType(RequirementHistoryChangeType changeType) { this.changeType = changeType; }

    public User getChangedBy() { return changedBy; }
    public void setChangedBy(User changedBy) { this.changedBy = changedBy; }

    public LocalDateTime getChangedAt() { return changedAt; }
    public void setChangedAt(LocalDateTime changedAt) { this.changedAt = changedAt; }

    public boolean isMutableFlag() { return mutableFlag; }
    public void setMutableFlag(boolean mutableFlag) { this.mutableFlag = mutableFlag; }

    public LocalDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }

    public LocalDateTime getUpdatedAt() { return updatedAt; }
    public void setUpdatedAt(LocalDateTime updatedAt) { this.updatedAt = updatedAt; }
}
