package com.example.smssender.service;

import com.example.smssender.model.SmsSendRequest;
import com.example.smssender.model.SmsSendResponse;
import org.springframework.dao.DataAccessResourceFailureException;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Service;

import java.time.Instant;
import java.util.UUID;

@Service
public class SmsService {

    private final StringRedisTemplate redisTemplate;
    private final KafkaTemplate<String, String> kafkaTemplate;

    public SmsService(StringRedisTemplate redisTemplate,
                      KafkaTemplate<String, String> kafkaTemplate) {
        this.redisTemplate = redisTemplate;
        this.kafkaTemplate = kafkaTemplate;
    }

    public SmsSendResponse sendSms(SmsSendRequest request) {
        // 1. Check blocklist in Redis
        try {
            String blockKey = "blocked:user:" + request.getUserId();
            Boolean blocked = redisTemplate.hasKey(blockKey);

            if (Boolean.TRUE.equals(blocked)) {
                // User is blocked: publish BLOCKED event and return BLOCKED
                publishEvent(request, "BLOCKED", "BLOCKED", null);
                return new SmsSendResponse(
                        "BLOCKED",
                        "BLOCKED",
                        null,
                        "USER_BLOCKED",
                        "User is blocked from receiving SMS"
                );
            }
        } catch (DataAccessResourceFailureException e) {
            // Redis unavailable
            return new SmsSendResponse(
                    "ERROR",
                    "UNKNOWN",
                    null,
                    "REDIS_UNAVAILABLE",
                    "Unable to check user blocklist at the moment"
            );
        }

        // 2. Mock vendor call
        boolean vendorSuccess = mockVendorCall(request);

        String status = vendorSuccess ? "SUCCESS" : "FAILED";
        String vendorStatus = status;
        String vendorMessageId = vendorSuccess ? UUID.randomUUID().toString() : null;
        String errorCode = vendorSuccess ? null : "VENDOR_FAILED";
        String error = vendorSuccess ? null : "Third-party SMS vendor failed to send message";

        // 3. Publish event (fire-and-forget for now)
        publishEvent(request, status, vendorStatus, vendorMessageId);

        // 4. Build response
        return new SmsSendResponse(
                status,
                vendorStatus,
                vendorMessageId,
                errorCode,
                error
        );
    }

    // Simple vendor mock: fail if message contains "fail"
    private boolean mockVendorCall(SmsSendRequest request) {
        return !request.getMessage().toLowerCase().contains("fail");
    }

    // Build JSON manually and send to Kafka
    private void publishEvent(SmsSendRequest request,
                              String status,
                              String vendorStatus,
                              String vendorMessageId) {

        String createdAt = Instant.now().toString();

        String json =
                "{"
                        + "\"userId\":\"" + request.getUserId() + "\","
                        + "\"phoneNumber\":\"" + request.getPhoneNumber() + "\","
                        + "\"message\":\"" + request.getMessage() + "\","
                        + "\"status\":\"" + status + "\","
                        + "\"vendorStatus\":\"" + vendorStatus + "\","
                        + "\"vendorMessageId\":" + (vendorMessageId == null ? "null" : "\"" + vendorMessageId + "\"") + ","
                        + "\"createdAt\":\"" + createdAt + "\""
                        + "}";

        kafkaTemplate.send("sms_events", request.getUserId(), json);
    }
}