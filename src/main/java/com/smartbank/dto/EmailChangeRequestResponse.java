package com.smartbank.dto;

import java.time.LocalDateTime;

public class EmailChangeRequestResponse {

    private final Long id;
    private final Long customerId;
    private final String customerName;
    private final String currentEmail;
    private final String requestedEmail;
    private final String status;
    private final String denialReason;
    private final LocalDateTime requestedAt;
    private final LocalDateTime reviewedAt;

    public EmailChangeRequestResponse(Long id, Long customerId, String customerName,
                                      String currentEmail, String requestedEmail,
                                      String status, String denialReason,
                                      LocalDateTime requestedAt, LocalDateTime reviewedAt) {
        this.id = id;
        this.customerId = customerId;
        this.customerName = customerName;
        this.currentEmail = currentEmail;
        this.requestedEmail = requestedEmail;
        this.status = status;
        this.denialReason = denialReason;
        this.requestedAt = requestedAt;
        this.reviewedAt = reviewedAt;
    }

    public Long getId() {
        return id;
    }

    public Long getCustomerId() {
        return customerId;
    }

    public String getCustomerName() {
        return customerName;
    }

    public String getCurrentEmail() {
        return currentEmail;
    }

    public String getRequestedEmail() {
        return requestedEmail;
    }

    public String getStatus() {
        return status;
    }

    public String getDenialReason() {
        return denialReason;
    }

    public LocalDateTime getRequestedAt() {
        return requestedAt;
    }

    public LocalDateTime getReviewedAt() {
        return reviewedAt;
    }
}
