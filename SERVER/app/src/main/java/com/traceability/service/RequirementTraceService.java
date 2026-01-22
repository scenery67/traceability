package com.traceability.service;

import com.traceability.entity.Requirement;
import com.traceability.entity.RequirementTrace;
import com.traceability.entity.RequirementTraceType;
import com.traceability.entity.User;
import com.traceability.exception.NotFoundException;
import com.traceability.repository.RequirementRepository;
import com.traceability.repository.RequirementTraceRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class RequirementTraceService {

    private final RequirementTraceRepository traceRepository;
    private final RequirementRepository requirementRepository;
    private final DocumentVersionService documentVersionService;

    public RequirementTraceService(RequirementTraceRepository traceRepository,
                                   RequirementRepository requirementRepository,
                                   DocumentVersionService documentVersionService) {
        this.traceRepository = traceRepository;
        this.requirementRepository = requirementRepository;
        this.documentVersionService = documentVersionService;
    }

    @Transactional
    public RequirementTrace createManualTrace(Long requirementId,
                                              String commitId,
                                              String commitMessage,
                                              String changedFilesJson,
                                              User createdBy) {
        Requirement requirement = requirementRepository.findById(requirementId)
            .orElseThrow(() -> new NotFoundException("Requirement not found: " + requirementId));

        documentVersionService.assertEditable(requirement.getDocumentVersion());

        RequirementTrace trace = new RequirementTrace();
        trace.setRequirement(requirement);
        trace.setCommitId(commitId);
        trace.setCommitMessage(commitMessage);
        trace.setChangedFilesJson(changedFilesJson);
        trace.setTraceType(RequirementTraceType.MANUAL);
        trace.setCreatedBy(createdBy);
        return traceRepository.save(trace);
    }

    @Transactional
    public RequirementTrace createAutoCandidate(Long requirementId,
                                                String commitId,
                                                String commitMessage,
                                                String changedFilesJson,
                                                User createdBy) {
        Requirement requirement = requirementRepository.findById(requirementId)
            .orElseThrow(() -> new NotFoundException("Requirement not found: " + requirementId));

        documentVersionService.assertEditable(requirement.getDocumentVersion());

        RequirementTrace trace = new RequirementTrace();
        trace.setRequirement(requirement);
        trace.setCommitId(commitId);
        trace.setCommitMessage(commitMessage);
        trace.setChangedFilesJson(changedFilesJson);
        trace.setTraceType(RequirementTraceType.AUTO_CANDIDATE);
        trace.setCreatedBy(createdBy);
        return traceRepository.save(trace);
    }
}
