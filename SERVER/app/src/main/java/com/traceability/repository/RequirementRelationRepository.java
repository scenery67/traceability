package com.traceability.repository;

import com.traceability.entity.RequirementRelation;
import org.springframework.data.jpa.repository.JpaRepository;

public interface RequirementRelationRepository extends JpaRepository<RequirementRelation, Long> {
    java.util.List<RequirementRelation> findByFromRequirementIdAndDeletedAtIsNull(Long fromRequirementId);
}
