package com.example.smssender.controller;

import com.example.smssender.model.BlockUserRequest;
import org.apache.kafka.clients.admin.Admin;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import tools.jackson.databind.ObjectReader;

import java.util.HashMap;
import java.util.Map;

@RestController
@RequestMapping("/v1/admin")
public class AdminController {

    private final StringRedisTemplate redisTemplate;

    public AdminController(StringRedisTemplate redisTemplate) {
        this.redisTemplate = redisTemplate;
    }

    @PostMapping("/block-user")
    public ResponseEntity<Map<String, Object>> blockUser(@RequestBody BlockUserRequest request) {
        String key = "blocked:user:" + request.getUserId();
        redisTemplate.opsForValue().set(key, "1");

        Map<String, Object> resp = new HashMap<>();
        resp.put("userId", request.getUserId());
        resp.put("blocked", true);

        return ResponseEntity.ok(resp);
    }

    @DeleteMapping("/block-user/{userId}")
    public ResponseEntity<Map<String, Object>> unblockUser(@PathVariable String userId) {
        String key = "blocked:user:" + userId;
        Boolean existed = redisTemplate.delete(key);

        Map<String, Object> resp = new HashMap<>();
        resp.put("userId", userId);
        resp.put("blocked", false);
        resp.put("wasBlocked", Boolean.TRUE.equals(existed));

        return ResponseEntity.ok(resp);
    }

    @GetMapping("/block-user/{userId}")
    public ResponseEntity<Map<String, Object>> checkUser(@PathVariable String userId) {
        String key = "blocked:user:" + userId;
        Boolean blocked = redisTemplate.hasKey(key);

        Map<String, Object> resp = new HashMap<>();
        resp.put("userId", userId);
        resp.put("blocked", Boolean.TRUE.equals(blocked));

        return ResponseEntity.ok(resp);
    }
}
