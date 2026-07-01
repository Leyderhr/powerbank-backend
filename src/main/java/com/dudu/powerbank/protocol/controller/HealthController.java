package com.dudu.powerbank.protocol.controller;

import com.dudu.powerbank.protocol.common.R;
//import com.dudu.powerbank.protocol.service.RedisHealthService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.AllArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.HashMap;
import java.util.Map;

@RestController
@RequestMapping("/health")
@Tag(name = "Health Check")
@AllArgsConstructor
@Slf4j
public class HealthController {

    //private final RedisHealthService redisHealthService;

//    @GetMapping("/redis")
//    @Operation(summary = "Verificar estado de Redis")
//    public R<Map<String, Object>> checkRedis() {
//        Map<String, Object> health = new HashMap<>();
//
//        //boolean isAvailable = redisHealthService.isRedisAvailable();
//        health.put("status", isAvailable ? "UP" : "DOWN");
//        health.put("timestamp", System.currentTimeMillis());
//
//        if (isAvailable) {
//            log.info("Redis health check: UP");
//            return R.ok(health);
//        } else {
//            log.error("Redis health check: DOWN");
//            return R.restResult(health, 503, 1, "Redis is not available");
//        }
//    }
}
