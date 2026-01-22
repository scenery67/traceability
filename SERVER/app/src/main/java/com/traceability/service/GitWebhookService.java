package com.traceability.service;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.traceability.controller.dto.GitWebhookResponse;
import com.traceability.entity.DocumentVersionStatus;
import com.traceability.entity.Requirement;
import com.traceability.exception.LockedDocumentVersionException;
import com.traceability.repository.RequirementRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.*;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

@Service
public class GitWebhookService {

    private static final Pattern REQUIREMENT_PATTERN = Pattern.compile("REQ-[A-Z0-9-]+", Pattern.CASE_INSENSITIVE);

    private final RequirementRepository requirementRepository;
    private final RequirementTraceService traceService;
    private final ObjectMapper objectMapper;

    public GitWebhookService(RequirementRepository requirementRepository,
                             RequirementTraceService traceService,
                             ObjectMapper objectMapper) {
        this.requirementRepository = requirementRepository;
        this.traceService = traceService;
        this.objectMapper = objectMapper;
    }

    @Transactional
    public GitWebhookResponse handleWebhook(String commitId,
                                            String commitMessage,
                                            List<String> changedFiles) {
        Set<String> requirementUids = new LinkedHashSet<>();
        extractRequirementUids(commitMessage, requirementUids);
        for (String path : changedFiles) {
            extractRequirementUids(path, requirementUids);
        }

        List<String> matchedUids = new ArrayList<>();
        List<String> missingUids = new ArrayList<>();
        int createdCount = 0;
        int skippedLocked = 0;

        String changedFilesJson = toJson(changedFiles);

        for (String uid : requirementUids) {
            List<Requirement> requirements = requirementRepository.findByRequirementUid(uid);
            if (requirements.isEmpty()) {
                missingUids.add(uid);
                continue;
            }
            matchedUids.add(uid);
            for (Requirement requirement : requirements) {
                if (requirement.getDocumentVersion().getStatus() == DocumentVersionStatus.LOCKED) {
                    skippedLocked++;
                    continue;
                }
                try {
                    traceService.createAutoCandidate(
                        requirement.getId(),
                        commitId,
                        commitMessage,
                        changedFilesJson,
                        null
                    );
                    createdCount++;
                } catch (LockedDocumentVersionException e) {
                    skippedLocked++;
                }
            }
        }

        return new GitWebhookResponse(createdCount, skippedLocked, matchedUids, missingUids);
    }

    private void extractRequirementUids(String input, Set<String> results) {
        if (input == null || input.trim().isEmpty()) {
            return;
        }
        Matcher matcher = REQUIREMENT_PATTERN.matcher(input);
        while (matcher.find()) {
            results.add(matcher.group().toUpperCase());
        }
    }

    private String toJson(List<String> changedFiles) {
        try {
            return objectMapper.writeValueAsString(changedFiles);
        } catch (JsonProcessingException e) {
            throw new IllegalStateException("변경 파일 목록 직렬화 실패", e);
        }
    }
}
