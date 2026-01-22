package com.traceability.service.docx;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.traceability.entity.Requirement;
import com.traceability.entity.RequirementRelation;
import com.traceability.repository.RequirementRelationRepository;
import com.traceability.repository.RequirementRepository;
import com.traceability.service.DocumentVersionService;
import com.traceability.service.RequirementImageService;
import org.apache.poi.util.Units;
import org.apache.poi.xwpf.usermodel.XWPFDocument;
import org.apache.poi.xwpf.usermodel.XWPFRun;
import org.apache.poi.xwpf.usermodel.XWPFTable;
import org.apache.poi.xwpf.usermodel.XWPFTableCell;
import org.apache.poi.xwpf.usermodel.XWPFTableRow;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import javax.imageio.ImageIO;
import java.awt.image.BufferedImage;
import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.util.*;

@Service
public class DocxExportService {

    private static final String BLOCK_TYPE_TEXT = "text";
    private static final String BLOCK_TYPE_IMAGE = "image";

    private final RequirementRepository requirementRepository;
    private final RequirementRelationRepository relationRepository;
    private final DocumentVersionService documentVersionService;
    private final RequirementImageService imageService;
    private final ObjectMapper objectMapper;

    public DocxExportService(RequirementRepository requirementRepository,
                             RequirementRelationRepository relationRepository,
                             DocumentVersionService documentVersionService,
                             RequirementImageService imageService,
                             ObjectMapper objectMapper) {
        this.requirementRepository = requirementRepository;
        this.relationRepository = relationRepository;
        this.documentVersionService = documentVersionService;
        this.imageService = imageService;
        this.objectMapper = objectMapper;
    }

    @Transactional(readOnly = true)
    public byte[] exportDocx(Long documentVersionId) {
        documentVersionService.getVersionOrThrow(documentVersionId);

        List<Requirement> requirements =
            requirementRepository.findByDocumentVersionIdOrderByRequirementUid(documentVersionId);

        try (XWPFDocument document = new XWPFDocument();
             ByteArrayOutputStream outputStream = new ByteArrayOutputStream()) {

            XWPFTable table = document.createTable();
            XWPFTableRow header = table.getRow(0);
            header.getCell(0).setText("Requirement ID");
            header.addNewTableCell().setText("Title");
            header.addNewTableCell().setText("Description");
            header.addNewTableCell().setText("Linked Requirements");

            for (Requirement requirement : requirements) {
                XWPFTableRow row = table.createRow();
                row.getCell(0).setText(requirement.getRequirementUid());
                row.getCell(1).setText(nullSafe(requirement.getTitle()));

                XWPFTableCell descriptionCell = row.getCell(2);
                writeDescription(descriptionCell, requirement.getDescriptionRich(), requirement.getDescriptionPlain());

                String linked = buildLinked(requirement.getId());
                row.getCell(3).setText(linked);
            }

            document.write(outputStream);
            return outputStream.toByteArray();
        } catch (Exception e) {
            throw new IllegalStateException("DOCX 생성 중 오류가 발생했습니다.", e);
        }
    }

    private String buildLinked(Long requirementId) {
        List<RequirementRelation> relations =
            relationRepository.findByFromRequirementIdAndDeletedAtIsNull(requirementId);

        List<String> tokens = new ArrayList<>();
        for (RequirementRelation relation : relations) {
            String targetUid = relation.getToRequirement().getRequirementUid();
            tokens.add(relation.getRelationType().name() + ":" + targetUid);
        }
        return String.join(", ", tokens);
    }

    private void writeDescription(XWPFTableCell cell, String richJson, String plainText) throws Exception {
        if (!cell.getParagraphs().isEmpty()) {
            cell.removeParagraph(0);
        }
        if (richJson == null || richJson.trim().isEmpty()) {
            cell.setText(nullSafe(plainText));
            return;
        }
        List<Map<String, Object>> blocks = objectMapper.readValue(
            richJson, new TypeReference<List<Map<String, Object>>>() {});

        for (Map<String, Object> block : blocks) {
            String type = String.valueOf(block.get("type"));
            if (BLOCK_TYPE_TEXT.equals(type)) {
                String text = String.valueOf(block.getOrDefault("text", ""));
                if (!text.isEmpty()) {
                    XWPFRun run = cell.addParagraph().createRun();
                    run.setText(text);
                }
            } else if (BLOCK_TYPE_IMAGE.equals(type)) {
                writeImage(cell, block);
            }
        }
    }

    private void writeImage(XWPFTableCell cell, Map<String, Object> block) throws Exception {
        String imageId = String.valueOf(block.get("imageId"));
        String contentType = String.valueOf(block.get("contentType"));
        if (imageId == null || imageId.isEmpty()) {
            return;
        }
        String filePath = imageService.getByImageId(imageId).getFilePath();
        byte[] bytes = java.nio.file.Files.readAllBytes(java.nio.file.Paths.get(filePath));
        BufferedImage image = ImageIO.read(new ByteArrayInputStream(bytes));
        int width = 200;
        int height = 200;
        if (image != null) {
            width = image.getWidth();
            height = image.getHeight();
        }

        int pictureType = mapPictureType(contentType);
        XWPFRun run = cell.addParagraph().createRun();
        run.addPicture(new ByteArrayInputStream(bytes), pictureType, "image",
            Units.toEMU(width), Units.toEMU(height));
    }

    private int mapPictureType(String contentType) {
        if (contentType == null) {
            return XWPFDocument.PICTURE_TYPE_PNG;
        }
        if (contentType.contains("jpeg") || contentType.contains("jpg")) {
            return XWPFDocument.PICTURE_TYPE_JPEG;
        }
        if (contentType.contains("gif")) {
            return XWPFDocument.PICTURE_TYPE_GIF;
        }
        if (contentType.contains("bmp")) {
            return XWPFDocument.PICTURE_TYPE_BMP;
        }
        return XWPFDocument.PICTURE_TYPE_PNG;
    }

    private String nullSafe(String value) {
        return value == null ? "" : value;
    }
}
