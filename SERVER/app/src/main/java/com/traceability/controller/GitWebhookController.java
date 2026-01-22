package com.traceability.controller;

import com.traceability.controller.dto.GitWebhookRequest;
import com.traceability.controller.dto.GitWebhookResponse;
import com.traceability.service.GitWebhookService;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/webhooks/git")
public class GitWebhookController {

    private final GitWebhookService webhookService;

    public GitWebhookController(GitWebhookService webhookService) {
        this.webhookService = webhookService;
    }

    @PostMapping
    public ResponseEntity<GitWebhookResponse> receive(@Validated @RequestBody GitWebhookRequest request) {
        GitWebhookResponse response = webhookService.handleWebhook(
            request.getCommitId(),
            request.getCommitMessage(),
            request.getChangedFiles()
        );
        return ResponseEntity.ok(response);
    }
}
