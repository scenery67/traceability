package com.traceability.entity;

import javax.persistence.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "requirement_traces")
public class RequirementTrace {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    // LOCK 이후 수정 불가
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "requirement_id", nullable = false)
    private Requirement requirement;

    // LOCK 이후 수정 불가
    @Column(name = "commit_id", nullable = false)
    private String commitId;

    // LOCK 이후 수정 불가
    @Column(name = "commit_message", columnDefinition = "TEXT")
    private String commitMessage;

    // LOCK 이후 수정 불가
    @Column(name = "changed_files_json", columnDefinition = "TEXT")
    private String changedFilesJson;

    @Enumerated(EnumType.STRING)
    // LOCK 이후 수정 불가
    @Column(name = "trace_type", nullable = false)
    private RequirementTraceType traceType = RequirementTraceType.MANUAL;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "created_by_user_id")
    private User createdBy;

    @Column(name = "created_at", nullable = false)
    private LocalDateTime createdAt;

    private LocalDateTime updatedAt;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "approved_by_user_id")
    private User approvedBy;

    private LocalDateTime approvedAt;

    @PrePersist
    protected void onCreate() {
        if (createdAt == null) {
            createdAt = LocalDateTime.now();
        }
        if (updatedAt == null) {
            updatedAt = createdAt;
        }
        if (traceType == null) {
            traceType = RequirementTraceType.MANUAL;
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

    public String getCommitId() { return commitId; }
    public void setCommitId(String commitId) { this.commitId = commitId; }

    public String getCommitMessage() { return commitMessage; }
    public void setCommitMessage(String commitMessage) { this.commitMessage = commitMessage; }

    public String getChangedFilesJson() { return changedFilesJson; }
    public void setChangedFilesJson(String changedFilesJson) { this.changedFilesJson = changedFilesJson; }

    public RequirementTraceType getTraceType() { return traceType; }
    public void setTraceType(RequirementTraceType traceType) { this.traceType = traceType; }

    public User getCreatedBy() { return createdBy; }
    public void setCreatedBy(User createdBy) { this.createdBy = createdBy; }

    public LocalDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }

    public LocalDateTime getUpdatedAt() { return updatedAt; }
    public void setUpdatedAt(LocalDateTime updatedAt) { this.updatedAt = updatedAt; }

    public User getApprovedBy() { return approvedBy; }
    public void setApprovedBy(User approvedBy) { this.approvedBy = approvedBy; }

    public LocalDateTime getApprovedAt() { return approvedAt; }
    public void setApprovedAt(LocalDateTime approvedAt) { this.approvedAt = approvedAt; }
}
