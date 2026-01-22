package com.traceability.repository;

import com.traceability.entity.RequirementImage;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface RequirementImageRepository extends JpaRepository<RequirementImage, Long> {
    Optional<RequirementImage> findByImageId(String imageId);
}
