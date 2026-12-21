package com.gradconnect.config;

import org.springframework.context.annotation.Configuration;
import org.springframework.scheduling.annotation.EnableAsync;

@Configuration
@EnableAsync   // turns on @Async: annotated methods run on a background thread pool
public class AsyncConfig {
}