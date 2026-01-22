package com.traceability.controller.dto;

import java.util.List;

public class GitWebhookResponse {

    private int createdCount;
    private int skippedLockedCount;
    private List<String> matchedRequirementUids;
    private List<String> missingRequirementUids;

    public GitWebhookResponse(int createdCount,
                              int skippedLockedCount,
                              List<String> matchedRequirementUids,
                              List<String> missingRequirementUids) {
        this.createdCount = createdCount;
        this.skippedLockedCount = skippedLockedCount;
        this.matchedRequirementUids = matchedRequirementUids;
        this.missingRequirementUids = missingRequirementUids;
    }

    public int getCreatedCount() { return createdCount; }
    public int getSkippedLockedCount() { return skippedLockedCount; }
    public List<String> getMatchedRequirementUids() { return matchedRequirementUids; }
    public List<String> getMissingRequirementUids() { return missingRequirementUids; }
}
