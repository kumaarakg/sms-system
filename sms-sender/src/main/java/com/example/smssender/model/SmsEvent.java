package com.example.smssender.model;

public class SmsEvent {

    private String userId;
    private String phoneNumber;
    private String message;
    private String status;
    private String vendorStatus;
    private String vendorMessageId;
    private String createdAt;

    public SmsEvent(){
    }

    public SmsEvent(String userId, String phoneNumber, String message,
                    String status, String vendorStatus,
                    String vendorMessageId, String createdAt){
        this.userId = userId;
        this.phoneNumber = phoneNumber;
        this.message = message;
        this.status = status;
        this.vendorStatus = vendorStatus;
        this.vendorMessageId = vendorMessageId;
        this.createdAt = createdAt;
    }

    public String getUserId() {
        return userId;
    }

    public String getPhoneNumber() {
        return phoneNumber;
    }

    public String getMessage() {
        return message;
    }

    public String getStatus() {
        return status;
    }

    public String getVendorStatus() {
        return vendorStatus;
    }

    public String getVendorMessageId() {
        return vendorMessageId;
    }

    public String getCreatedAt() {
        return createdAt;
    }

    public void setUserId(String userId) {
        this.userId = userId;
    }

    public void setPhoneNumber(String phoneNumber) {
        this.phoneNumber = phoneNumber;
    }

    public void setMessage(String message) {
        this.message = message;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public void setVendorStatus(String vendorStatus) {
        this.vendorStatus = vendorStatus;
    }

    public void setVendorMessageId(String vendorMessageId) {
        this.vendorMessageId = vendorMessageId;
    }

    public void setCreatedAt(String createdAt) {
        this.createdAt = createdAt;
    }
}