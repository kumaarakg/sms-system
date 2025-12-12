package com.example.smssender.model;

public class SmsSenderResponse {

    private String status;
    private String vendorStatus;
    private String vendorMessageId;
    private String errorCode;
    private String error;

    public SmsSendResponse() {
    }

    public SmsSendResponse(String status, String vendorStatus,
                           String vendorMessageId, String errorCode, String error) {
        this.status = status;
        this.vendorStatus = vendorStatus;
        this.vendorMessageId = vendorMessageId;
        this.errorCode = errorCode;
        this.error = error;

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

    public String getErrorCode() {
        return errorCode;
    }

    public String getError() {
        return error;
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

    public void setErrorCode(String errorCode) {
        this.errorCode = errorCode;
    }

    public void setError(String error) {
        this.error = error;
    }


}