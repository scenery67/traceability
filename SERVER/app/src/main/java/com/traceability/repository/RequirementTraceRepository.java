package com.traceability.repository;

import com.traceability.entity.RequirementTrace;
import org.springframework.data.jpa.repository.JpaRepository;

public interface RequirementTraceRepository extends JpaRepository<RequirementTrace, Long> {
}
