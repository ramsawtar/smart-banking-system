package com.smartbank.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public class EmailChangeDenialRequest {

    @NotBlank(message = "A reason is required when denying an email change request")
    @Size(max = 500, message = "Denial reason must be 500 characters or fewer")
    private String reason;

    public String getReason() {
        return reason;
    }

    public void setReason(String reason) {
        this.reason = reason;
    }
}
