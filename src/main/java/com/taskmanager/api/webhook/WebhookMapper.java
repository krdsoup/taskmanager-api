package com.taskmanager.api.webhook;

import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

@Mapper
public interface WebhookMapper {

    List<WebhookDTO> findByProjectId(@Param("projectId") Long projectId);

    WebhookDTO findById(@Param("webhookId") Long webhookId);

    List<WebhookDTO> findActiveByProjectIdAndEvent(@Param("projectId") Long projectId, @Param("event") String event);

    void insert(WebhookDTO webhook);

    void update(WebhookDTO webhook);

    void delete(@Param("webhookId") Long webhookId);
}
