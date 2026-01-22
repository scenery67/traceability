package com.traceability.service;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.traceability.entity.Requirement;
import com.traceability.entity.RequirementHistory;
import com.traceability.entity.RequirementHistoryChangeType;
import com.traceability.entity.User;
import com.traceability.repository.RequirementHistoryRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Map;

@Service
public class RequirementHistoryService {

    private final RequirementHistoryRepository historyRepository;
    private final ObjectMapper objectMapper;

    public RequirementHistoryService(RequirementHistoryRepository historyRepository,
                                     ObjectMapper objectMapper) {
        this.historyRepository = historyRepository;
        this.objectMapper = objectMapper;
    }

    @Transactional
    public RequirementHistory recordHistory(Requirement requirement,
                                            RequirementHistoryChangeType changeType,
                                            Map<String, Object> snapshot,
                                            Map<String, Object> changedFields,
                                            User changedBy) {
        RequirementHistory history = new RequirementHistory();
        history.setRequirement(requirement);
        history.setChangeType(changeType);
        history.setChangedBy(changedBy);
        history.setSnapshotJson(toJson(snapshot));
        history.setChangedFieldsJson(changedFields == null ? null : toJson(changedFields));
        return historyRepository.save(history);
    }

    private String toJson(Map<String, Object> payload) {
        try {
            return objectMapper.writeValueAsString(payload);
        } catch (JsonProcessingException e) {
            throw new IllegalStateException("Failed to serialize history payload", e);
        }
    }
}
