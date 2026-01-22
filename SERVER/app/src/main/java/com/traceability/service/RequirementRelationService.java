package com.traceability.service;

import com.traceability.entity.Requirement;
import com.traceability.entity.RequirementRelation;
import com.traceability.entity.RequirementRelationType;
import com.traceability.exception.NotFoundException;
import com.traceability.repository.RequirementRelationRepository;
import com.traceability.repository.RequirementRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;

@Service
public class RequirementRelationService {

    private final RequirementRelationRepository relationRepository;
    private final RequirementRepository requirementRepository;
    private final DocumentVersionService documentVersionService;

    public RequirementRelationService(RequirementRelationRepository relationRepository,
                                      RequirementRepository requirementRepository,
                                      DocumentVersionService documentVersionService) {
        this.relationRepository = relationRepository;
        this.requirementRepository = requirementRepository;
        this.documentVersionService = documentVersionService;
    }

    @Transactional
    public RequirementRelation createRelation(Long fromRequirementId,
                                              Long toRequirementId,
                                              RequirementRelationType relationType) {
        Requirement from = requirementRepository.findById(fromRequirementId)
            .orElseThrow(() -> new NotFoundException("Requirement not found: " + fromRequirementId));
        Requirement to = requirementRepository.findById(toRequirementId)
            .orElseThrow(() -> new NotFoundException("Requirement not found: " + toRequirementId));

        documentVersionService.assertEditable(from.getDocumentVersion());
        documentVersionService.assertEditable(to.getDocumentVersion());

        RequirementRelation relation = new RequirementRelation();
        relation.setFromRequirement(from);
        relation.setToRequirement(to);
        relation.setRelationType(relationType);
        return relationRepository.save(relation);
    }

    @Transactional
    public RequirementRelation deleteRelation(Long relationId) {
        RequirementRelation relation = relationRepository.findById(relationId)
            .orElseThrow(() -> new NotFoundException("RequirementRelation not found: " + relationId));

        documentVersionService.assertEditable(relation.getFromRequirement().getDocumentVersion());
        documentVersionService.assertEditable(relation.getToRequirement().getDocumentVersion());

        relation.setDeletedAt(LocalDateTime.now());
        return relationRepository.save(relation);
    }
}
