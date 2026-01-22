package com.traceability.service.docx;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.traceability.entity.Requirement;
import com.traceability.entity.RequirementHistoryChangeType;
import com.traceability.entity.RequirementRelationType;
import com.traceability.entity.RequirementType;
import com.traceability.entity.User;
import com.traceability.exception.NotFoundException;
import com.traceability.service.DocumentVersionService;
import com.traceability.service.RequirementImageService;
import com.traceability.service.RequirementRelationService;
import com.traceability.service.RequirementService;
import org.apache.poi.xwpf.usermodel.XWPFDocument;
import org.apache.poi.xwpf.usermodel.XWPFParagraph;
import org.apache.poi.xwpf.usermodel.XWPFRun;
import org.apache.poi.xwpf.usermodel.XWPFTable;
import org.apache.poi.xwpf.usermodel.XWPFTableCell;
import org.apache.poi.xwpf.usermodel.XWPFTableRow;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.io.IOException;
import java.io.InputStream;
import java.util.*;

@Service
public class DocxImportService {

    private static final int COLUMN_REQUIREMENT_UID = 0;
    private static final int COLUMN_TITLE = 1;
    private static final int COLUMN_DESCRIPTION = 2;
    private static final int COLUMN_LINKED = 3;

    private final DocumentVersionService documentVersionService;
    private final RequirementService requirementService;
    private final RequirementRelationService relationService;
    private final RequirementImageService imageService;
    private final ObjectMapper objectMapper;

    public DocxImportService(DocumentVersionService documentVersionService,
                             RequirementService requirementService,
                             RequirementRelationService relationService,
                             RequirementImageService imageService,
                             ObjectMapper objectMapper) {
        this.documentVersionService = documentVersionService;
        this.requirementService = requirementService;
        this.relationService = relationService;
        this.imageService = imageService;
        this.objectMapper = objectMapper;
    }

    @Transactional
    public List<Requirement> importRequirements(Long documentVersionId,
                                                InputStream inputStream,
                                                User changedBy) {
        documentVersionService.assertEditable(documentVersionService.getVersionOrThrow(documentVersionId));

        try (XWPFDocument document = new XWPFDocument(inputStream)) {
            List<XWPFTable> tables = document.getTables();
            if (tables == null || tables.isEmpty()) {
                throw new IllegalArgumentException("DOCX에 요구사항 테이블이 없습니다.");
            }

            Map<String, Requirement> requirementMap = new HashMap<>();
            List<PendingRelation> pendingRelations = new ArrayList<>();

            for (XWPFTable table : tables) {
                List<XWPFTableRow> rows = table.getRows();
                if (rows == null || rows.size() <= 1) {
                    continue;
                }
                for (int i = 1; i < rows.size(); i++) {
                    XWPFTableRow row = rows.get(i);
                    List<XWPFTableCell> cells = row.getTableCells();
                    if (cells == null || cells.size() < 3) {
                        throw new IllegalArgumentException("요구사항 테이블의 컬럼 수가 부족합니다. row=" + (i + 1));
                    }

                    String requirementUid = readCellText(cells.get(COLUMN_REQUIREMENT_UID));
                    if (requirementUid.isEmpty()) {
                        throw new IllegalArgumentException("Requirement ID가 비어 있습니다. row=" + (i + 1));
                    }

                    if (requirementMap.containsKey(requirementUid)) {
                        throw new IllegalArgumentException("중복 Requirement ID: " + requirementUid);
                    }

                    String title = readCellText(cells.get(COLUMN_TITLE));
                    RichContent description = readRichContent(cells.get(COLUMN_DESCRIPTION));

                    Requirement requirement = requirementService.createRequirement(
                        documentVersionId,
                        requirementUid,
                        title,
                        description.plainText,
                        description.richJson,
                        RequirementType.SOFTWARE,
                        changedBy,
                        RequirementHistoryChangeType.IMPORT
                    );
                    requirementMap.put(requirementUid, requirement);
                    for (String imageId : description.imageIds) {
                        imageService.attachToRequirement(imageId, requirement);
                    }

                    if (cells.size() > COLUMN_LINKED) {
                        String linkedRaw = readCellText(cells.get(COLUMN_LINKED));
                        parseLinked(requirementUid, linkedRaw, pendingRelations);
                    }
                }
            }

            for (PendingRelation relation : pendingRelations) {
                Requirement from = requirementMap.get(relation.fromRequirementUid);
                Requirement to = requirementMap.get(relation.toRequirementUid);
                if (from == null || to == null) {
                    throw new NotFoundException("Linked Requirement not found: "
                        + relation.fromRequirementUid + " -> " + relation.toRequirementUid);
                }
                relationService.createRelation(from.getId(), to.getId(), relation.relationType);
            }

            return new ArrayList<>(requirementMap.values());
        } catch (IOException e) {
            throw new IllegalStateException("DOCX 파싱 중 오류가 발생했습니다.", e);
        }
    }

    private String readCellText(XWPFTableCell cell) {
        if (cell == null) {
            return "";
        }
        return cell.getText() == null ? "" : cell.getText().trim();
    }

    private void parseLinked(String fromRequirementUid,
                             String raw,
                             List<PendingRelation> pendingRelations) {
        if (raw == null || raw.trim().isEmpty()) {
            return;
        }
        String[] tokens = raw.split("[,;\\n]");
        for (String token : tokens) {
            String value = token.trim();
            if (value.isEmpty()) {
                continue;
            }
            RequirementRelationType type = RequirementRelationType.RELATED;
            String targetUid = value;
            if (value.contains(":")) {
                String[] parts = value.split(":", 2);
                try {
                    String rawType = parts[0].trim().toUpperCase();
                    if ("IMPLEMENTED".equals(rawType)) {
                        rawType = "IMPLEMENTS";
                    }
                    type = RequirementRelationType.valueOf(rawType);
                } catch (IllegalArgumentException e) {
                    throw new IllegalArgumentException("지원하지 않는 Relation Type: " + parts[0], e);
                }
                targetUid = parts[1].trim();
            }
            pendingRelations.add(new PendingRelation(fromRequirementUid, targetUid, type));
        }
    }

    private RichContent readRichContent(XWPFTableCell cell) {
        List<Map<String, Object>> blocks = new ArrayList<>();
        List<String> imageIds = new ArrayList<>();
        StringBuilder plainText = new StringBuilder();

        for (XWPFParagraph paragraph : cell.getParagraphs()) {
            for (XWPFRun run : paragraph.getRuns()) {
                String text = getRunText(run);
                if (!text.isEmpty()) {
                    blocks.add(block("text", text));
                    plainText.append(text);
                }
                run.getEmbeddedPictures().forEach(picture -> {
                    byte[] data = picture.getPictureData().getData();
                    String contentType = picture.getPictureData().getMimeType();
                    String imageId = imageService.saveImage(null, data, contentType).getImageId();
                    Map<String, Object> image = new HashMap<>();
                    image.put("type", "image");
                    image.put("imageId", imageId);
                    image.put("contentType", contentType);
                    blocks.add(image);
                    imageIds.add(imageId);
                    plainText.append("[IMAGE]");
                });
            }
            if (!paragraph.getRuns().isEmpty()) {
                blocks.add(block("text", "\n"));
                plainText.append("\n");
            }
        }

        return new RichContent(plainText.toString().trim(), toJson(blocks), imageIds);
    }

    private String getRunText(XWPFRun run) {
        StringBuilder text = new StringBuilder();
        for (int i = 0; ; i++) {
            String part = run.getText(i);
            if (part == null) {
                break;
            }
            text.append(part);
        }
        return text.toString();
    }

    private Map<String, Object> block(String type, String text) {
        Map<String, Object> block = new HashMap<>();
        block.put("type", type);
        block.put("text", text);
        return block;
    }

    private String toJson(List<Map<String, Object>> blocks) {
        try {
            return objectMapper.writeValueAsString(blocks);
        } catch (JsonProcessingException e) {
            throw new IllegalStateException("RichContent 직렬화 실패", e);
        }
    }

    private static class PendingRelation {
        private final String fromRequirementUid;
        private final String toRequirementUid;
        private final RequirementRelationType relationType;

        private PendingRelation(String fromRequirementUid,
                                String toRequirementUid,
                                RequirementRelationType relationType) {
            this.fromRequirementUid = fromRequirementUid;
            this.toRequirementUid = toRequirementUid;
            this.relationType = relationType;
        }
    }

    private static class RichContent {
        private final String plainText;
        private final String richJson;
        private final List<String> imageIds;

        private RichContent(String plainText, String richJson, List<String> imageIds) {
            this.plainText = plainText;
            this.richJson = richJson;
            this.imageIds = imageIds;
        }
    }
}
