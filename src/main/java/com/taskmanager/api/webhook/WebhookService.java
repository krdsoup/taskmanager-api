package com.taskmanager.api.webhook;

import com.taskmanager.api.common.BaseService;
import com.taskmanager.api.common.TaskManagerException;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;

import java.util.List;

@Slf4j
@Service
@RequiredArgsConstructor
public class WebhookService extends BaseService {

    private final WebhookMapper webhookMapper;

    public List<WebhookDTO> getWebhooksByProjectId(Long projectId) {
        return webhookMapper.findByProjectId(projectId);
    }

    public WebhookDTO getWebhookById(Long webhookId) {
        WebhookDTO webhook = webhookMapper.findById(webhookId);
        if (webhook == null) {
            throw new TaskManagerException(HttpStatus.NOT_FOUND, "Webhook not found.");
        }
        return webhook;
    }

    public void createWebhook(Long projectId, WebhookDTO webhook) {
        if (webhook.getName() == null || webhook.getName().trim().isEmpty()) {
            throw new TaskManagerException(HttpStatus.BAD_REQUEST, "Webhook name is required.");
        }
        if (webhook.getUrl() == null || webhook.getUrl().trim().isEmpty()) {
            throw new TaskManagerException(HttpStatus.BAD_REQUEST, "Webhook URL is required.");
        }
        if (webhook.getEvents() == null || webhook.getEvents().trim().isEmpty()) {
            throw new TaskManagerException(HttpStatus.BAD_REQUEST, "At least one event must be selected.");
        }
        webhook.setProjectId(projectId);
        if (webhook.getActive() == null) {
            webhook.setActive("Y");
        }
        webhookMapper.insert(webhook);
        log.info("Webhook created: {} for project {}", webhook.getName(), projectId);
    }

    public void updateWebhook(Long webhookId, WebhookDTO webhook) {
        WebhookDTO existing = webhookMapper.findById(webhookId);
        if (existing == null) {
            throw new TaskManagerException(HttpStatus.NOT_FOUND, "Webhook not found.");
        }
        webhook.setWebhookId(webhookId);
        webhook.setProjectId(existing.getProjectId());
        webhookMapper.update(webhook);
        log.info("Webhook updated: {}", webhookId);
    }

    public void deleteWebhook(Long webhookId) {
        WebhookDTO existing = webhookMapper.findById(webhookId);
        if (existing == null) {
            throw new TaskManagerException(HttpStatus.NOT_FOUND, "Webhook not found.");
        }
        webhookMapper.delete(webhookId);
        log.info("Webhook deleted: {}", webhookId);
    }

    public List<WebhookDTO> findActiveWebhooks(Long projectId, String event) {
        return webhookMapper.findActiveByProjectIdAndEvent(projectId, event);
    }
}
