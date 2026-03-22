package com.taskmanager.api.webhook;

import com.taskmanager.api.common.ApiResponse;
import com.taskmanager.api.common.BaseController;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/projects/{projectId}/webhooks")
@RequiredArgsConstructor
public class WebhookController extends BaseController {

    private final WebhookService webhookService;

    @GetMapping
    public ResponseEntity<ApiResponse<List<WebhookDTO>>> getWebhooks(@PathVariable("projectId") Long projectId) {
        List<WebhookDTO> webhooks = webhookService.getWebhooksByProjectId(projectId);
        return success(webhooks);
    }

    @GetMapping("/{webhookId}")
    public ResponseEntity<ApiResponse<WebhookDTO>> getWebhook(@PathVariable("projectId") Long projectId,
                                                                @PathVariable("webhookId") Long webhookId) {
        WebhookDTO webhook = webhookService.getWebhookById(webhookId);
        return success(webhook);
    }

    @PostMapping
    public ResponseEntity<ApiResponse<WebhookDTO>> createWebhook(@PathVariable("projectId") Long projectId,
                                                                   @RequestBody WebhookDTO webhook) {
        webhookService.createWebhook(projectId, webhook);
        WebhookDTO created = webhookService.getWebhookById(webhook.getWebhookId());
        return success("Webhook created.", created);
    }

    @PutMapping("/{webhookId}")
    public ResponseEntity<ApiResponse<WebhookDTO>> updateWebhook(@PathVariable("projectId") Long projectId,
                                                                   @PathVariable("webhookId") Long webhookId,
                                                                   @RequestBody WebhookDTO webhook) {
        webhookService.updateWebhook(webhookId, webhook);
        WebhookDTO updated = webhookService.getWebhookById(webhookId);
        return success("Webhook updated.", updated);
    }

    @DeleteMapping("/{webhookId}")
    public ResponseEntity<ApiResponse<Void>> deleteWebhook(@PathVariable("projectId") Long projectId,
                                                             @PathVariable("webhookId") Long webhookId) {
        webhookService.deleteWebhook(webhookId);
        return success("Webhook deleted.", null);
    }
}
