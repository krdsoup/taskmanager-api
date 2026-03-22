package com.taskmanager.api.config;

import org.apache.ibatis.annotations.Mapper;
import org.mybatis.spring.annotation.MapperScan;
import org.springframework.context.annotation.Configuration;

@Configuration
@MapperScan(basePackages = "com.taskmanager.api", annotationClass = Mapper.class)
public class MyBatisConfig {
}
