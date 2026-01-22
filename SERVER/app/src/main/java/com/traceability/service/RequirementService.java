package com.traceability.service;

import com.traceability.entity.DocumentVersion;
import com.traceability.entity.Requirement;
import com.traceability.entity.RequirementHistoryChangeType;
import com.traceability.entity.RequirementType;
import com.traceability.entity.User;
import com.traceability.exception.NotFoundException;
import com.traceability.repository.RequirementRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.HashMap;
import java.util.Map;
import java.util.Objects;

@Service
public class RequirementService {

    private final RequirementRepository requirementRepository;
    private final DocumentVersionService documentVersionService;
    private final RequirementHistoryService historyService;

    public RequirementService(RequirementRepository requirementRepository,
                              DocumentVersionService documentVersionService,
                              RequirementHistoryService historyService) {
        this.requirementRepository = requirementRepository;
        this.documentVersionService = documentVersionService;
        this.historyService = historyService;
    }

    @Transactional
    public Requirement createRequirement(Long documentVersionId,
                                         String requirementUid,
                                         String title,
                                         String descriptionPlain,
                                         String descriptionRich,
                                         RequirementType type,
                                         User changedBy,
                                         RequirementHistoryChangeType changeType) {
        DocumentVersion version = documentVersionService.getVersionOrThrow(documentVersionId);
        documentVersionService.assertEditable(version);

        Requirement requirement = new Requirement();
        requirement.setDocumentVersion(version);
        requirement.setRequirementUid(requirementUid);
        requirement.setTitle(title);
        requirement.setDescriptionPlain(descriptionPlain);
        requirement.setDescriptionRich(descriptionRich);
        requirement.setType(type == null ? RequirementType.SOFTWARE : type);

        Requirement saved = requirementRepository.save(requirement);
        historyService.recordHistory(saved,
            changeType == null ? RequirementHistoryChangeType.CREATE : changeType,
            buildSnapshot(saved),
            null,
            changedBy);
        return saved;
    }

    @Transactional
    public Requirement updateRequirement(Long requirementId,
                                         String title,
                                         String descriptionPlain,
                                         String descriptionRich,
                                         RequirementType type,
                                         User changedBy) {
        Requirement requirement = requirementRepository.findById(requirementId)
            .orElseThrow(() -> new NotFoundException("Requirement not found: " + requirementId));

        documentVersionService.assertEditable(requirement.getDocumentVersion());

        Map<String, Object> changedFields = new HashMap<>();

        if (title != null && !Objects.equals(title, requirement.getTitle())) {
            changedFields.put("title", diff(requirement.getTitle(), title));
            requirement.setTitle(title);
        }
        if (descriptionPlain != null && !Objects.equals(descriptionPlain, requirement.getDescriptionPlain())) {
            changedFields.put("descriptionPlain", diff(requirement.getDescriptionPlain(), descriptionPlain));
            requirement.setDescriptionPlain(descriptionPlain);
        }
        if (descriptionRich != null && !Objects.equals(descriptionRich, requirement.getDescriptionRich())) {
            changedFields.put("descriptionRich", diff(requirement.getDescriptionRich(), descriptionRich));
            requirement.setDescriptionRich(descriptionRich);
        }
        if (type != null && type != requirement.getType()) {
            changedFields.put("type", diff(requirement.getType(), type));
            requirement.setType(type);
        }

        Requirement saved = requirementRepository.save(requirement);
        historyService.recordHistory(saved,
            RequirementHistoryChangeType.UPDATE,
            buildSnapshot(saved),
            changedFields.isEmpty() ? null : changedFields,
            changedBy);
        return saved;
    }

    @Transactional(readOnly = true)
    public Requirement getRequirementOrThrow(Long requirementId) {
        return requirementRepository.findById(requirementId)
            .orElseThrow(() -> new NotFoundException("Requirement not found: " + requirementId));
    }

    private Map<String, Object> buildSnapshot(Requirement requirement) {
        Map<String, Object> snapshot = new HashMap<>();
        snapshot.put("id", requirement.getId());
        snapshot.put("documentVersionId", requirement.getDocumentVersion().getId());
        snapshot.put("requirementUid", requirement.getRequirementUid());
        snapshot.put("title", requirement.getTitle());
        snapshot.put("descriptionPlain", requirement.getDescriptionPlain());
        snapshot.put("descriptionRich", requirement.getDescriptionRich());
        snapshot.put("type", requirement.getType() == null ? null : requirement.getType().name());
        return snapshot;
    }

    private Map<String, Object> diff(Object from, Object to) {
        Map<String, Object> delta = new HashMap<>();
        delta.put("from", from);
        delta.put("to", to);
        return delta;
    }
}
