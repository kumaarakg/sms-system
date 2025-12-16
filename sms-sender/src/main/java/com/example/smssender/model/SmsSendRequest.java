package com.example.smssender.model;

import jakarta.validation.constraints.NotBlank;

public class SmsSendRequest {

    @NotBlank
    private String userId;

    @NotBlank
    private String phoneNumber;

    @NotBlank
    private String message;

    public SmsSendRequest() {

    }

    public SmsSendRequest(String userId, String phoneNumber, String message) {
        this.userId = userId;
        this.phoneNumber = phoneNumber;
        this.message = message;
    }

    public String getUserId() {
        return userId;
    }

    public void setUserId(String userId) {
        this.userId = userId;
    }

    public String getPhoneNumber() {
        return phoneNumber;
    }

    public void setPhoneNumber(String phoneNumber){
        this.phoneNumber = phoneNumber;
    }

    public String getMessage() {
        return message;
    }

    public void setMessage(String message) {
        this.message = message;
    }
}