package com.smartbank.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;

public class EmailChangeRequestCreate {

    @NotBlank(message = "New email is required")
    @Email(message = "Enter a valid email address")
    private String requestedEmail;

    public String getRequestedEmail() {
        return requestedEmail;
    }

    public void setRequestedEmail(String requestedEmail) {
        this.requestedEmail = requestedEmail;
    }
}
