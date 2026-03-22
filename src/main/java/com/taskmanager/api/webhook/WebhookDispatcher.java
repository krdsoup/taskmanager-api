package com.taskmanager.api.webhook;

import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Component;

import javax.crypto.Mac;
import javax.crypto.spec.SecretKeySpec;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;
import java.time.Duration;
import java.util.HexFormat;
import java.util.List;
import java.util.Map;

@Slf4j
@Component
@RequiredArgsConstructor
public class WebhookDispatcher {

    private final WebhookService webhookService;
    private final ObjectMapper objectMapper;

    private static final HttpClient HTTP_CLIENT = HttpClient.newBuilder()
            .connectTimeout(Duration.ofSeconds(5))
            .build();

    /**
     * 이벤트 발생 시 해당 프로젝트의 활성 웹훅에 비동기로 페이로드 전송
     */
    @Async
    public void dispatch(Long projectId, String event, Map<String, Object> payload) {
        List<WebhookDTO> webhooks = webhookService.findActiveWebhooks(projectId, event);
        if (webhooks.isEmpty()) {
            return;
        }

        Map<String, Object> body = Map.of(
                "event", event,
                "projectId", projectId,
                "timestamp", System.currentTimeMillis(),
                "data", payload
        );

        for (WebhookDTO webhook : webhooks) {
            try {
                sendWebhook(webhook, body);
            } catch (Exception e) {
                log.warn("Webhook delivery failed: webhookId={}, url={}, error={}",
                        webhook.getWebhookId(), webhook.getUrl(), e.getMessage());
            }
        }
    }

    private void sendWebhook(WebhookDTO webhook, Map<String, Object> body) throws Exception {
        String json = objectMapper.writeValueAsString(body);

        HttpRequest.Builder builder = HttpRequest.newBuilder()
                .uri(URI.create(webhook.getUrl()))
                .timeout(Duration.ofSeconds(10))
                .header("Content-Type", "application/json")
                .header("X-Webhook-Event", (String) body.get("event"))
                .POST(HttpRequest.BodyPublishers.ofString(json, StandardCharsets.UTF_8));

        if (webhook.getSecret() != null && !webhook.getSecret().isBlank()) {
            String signature = computeHmacSha256(json, webhook.getSecret());
            builder.header("X-Webhook-Signature", signature);
        }

        HttpResponse<String> response = HTTP_CLIENT.send(builder.build(), HttpResponse.BodyHandlers.ofString());
        log.info("Webhook delivered: webhookId={}, url={}, status={}",
                webhook.getWebhookId(), webhook.getUrl(), response.statusCode());
    }

    private String computeHmacSha256(String data, String secret) throws Exception {
        Mac mac = Mac.getInstance("HmacSHA256");
        mac.init(new SecretKeySpec(secret.getBytes(StandardCharsets.UTF_8), "HmacSHA256"));
        byte[] hash = mac.doFinal(data.getBytes(StandardCharsets.UTF_8));
        return "sha256=" + HexFormat.of().formatHex(hash);
    }
}
