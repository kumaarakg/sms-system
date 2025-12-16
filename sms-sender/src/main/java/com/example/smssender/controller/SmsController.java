package com.example.smssender.controller;

import com.example.smssender.model.SmsSendRequest;
import com.example.smssender.model.SmsSendResponse;
import com.example.smssender.service.SmsService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/v1/sms")
public class SmsController {

    private final SmsService smsService;

    public SmsController(SmsService smsService) {
        this.smsService = smsService;
    }

    @PostMapping("/send")
    public ResponseEntity<SmsSendResponse> send(@RequestBody SmsSendRequest request) {
        SmsSendResponse response = smsService.sendSms(request);
        return ResponseEntity.ok(response);
    }
}
