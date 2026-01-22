package com.traceability.repository;

import com.traceability.entity.RequirementHistory;
import org.springframework.data.jpa.repository.JpaRepository;

public interface RequirementHistoryRepository extends JpaRepository<RequirementHistory, Long> {
}
