package com.taskmanager.api.webhook;

import com.taskmanager.api.common.BaseDTO;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@EqualsAndHashCode(callSuper = true)
public class WebhookDTO extends BaseDTO {

    private Long webhookId;
    private Long projectId;
    private String name;
    private String url;
    private String secret;
    private String events;
    private String active;
}
