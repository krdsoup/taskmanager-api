package com.taskmanager.api.common;

import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.redis.core.RedisTemplate;

@Slf4j
public abstract class BaseService {

    @Autowired
    protected RedisTemplate<String, Object> redisTemplate;
}
