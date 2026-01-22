package com.traceability.repository;

import com.traceability.entity.Requirement;
import org.springframework.data.jpa.repository.JpaRepository;

public interface RequirementRepository extends JpaRepository<Requirement, Long> {
    java.util.List<Requirement> findByDocumentVersionIdOrderByRequirementUid(Long documentVersionId);
    java.util.List<Requirement> findByRequirementUid(String requirementUid);
}
