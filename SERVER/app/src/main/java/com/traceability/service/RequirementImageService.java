package com.traceability.service;

import com.traceability.entity.Requirement;
import com.traceability.entity.RequirementImage;
import com.traceability.exception.NotFoundException;
import com.traceability.repository.RequirementImageRepository;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.UUID;

@Service
public class RequirementImageService {

    private final RequirementImageRepository imageRepository;
    private final String imageRoot;

    public RequirementImageService(RequirementImageRepository imageRepository,
                                   @Value("${app.storage.image-root:./storage/images}") String imageRoot) {
        this.imageRepository = imageRepository;
        this.imageRoot = imageRoot;
    }

    @Transactional
    public RequirementImage saveImage(Requirement requirement, byte[] bytes, String contentType) {
        String imageId = UUID.randomUUID().toString();
        String extension = extensionFor(contentType);
        String fileName = imageId + extension;

        Path root = Paths.get(imageRoot);
        Path filePath = root.resolve(fileName);

        try {
            Files.createDirectories(root);
            Files.write(filePath, bytes);
        } catch (IOException e) {
            throw new IllegalStateException("이미지 파일 저장 실패: " + filePath, e);
        }

        RequirementImage image = new RequirementImage();
        image.setImageId(imageId);
        image.setFilePath(filePath.toString());
        image.setContentType(contentType == null ? "application/octet-stream" : contentType);
        image.setFileSize((long) bytes.length);
        image.setRequirement(requirement);
        return imageRepository.save(image);
    }

    @Transactional(readOnly = true)
    public RequirementImage getByImageId(String imageId) {
        return imageRepository.findByImageId(imageId)
            .orElseThrow(() -> new NotFoundException("Image not found: " + imageId));
    }

    @Transactional
    public RequirementImage attachToRequirement(String imageId, Requirement requirement) {
        RequirementImage image = getByImageId(imageId);
        image.setRequirement(requirement);
        return imageRepository.save(image);
    }

    private String extensionFor(String contentType) {
        if (contentType == null) {
            return ".bin";
        }
        if (contentType.contains("jpeg") || contentType.contains("jpg")) {
            return ".jpg";
        }
        if (contentType.contains("png")) {
            return ".png";
        }
        if (contentType.contains("gif")) {
            return ".gif";
        }
        if (contentType.contains("bmp")) {
            return ".bmp";
        }
        return ".bin";
    }
}
