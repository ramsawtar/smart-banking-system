package com.smartbank.controller;

import com.smartbank.dto.AccountResponse;
import com.smartbank.dto.EmailChangeDenialRequest;
import com.smartbank.dto.EmailChangeRequestResponse;
import com.smartbank.dto.AdminPasswordResetRequest;
import com.smartbank.dto.AdminDashboardStats;
import com.smartbank.dto.StatusUpdateRequest;
import com.smartbank.dto.TransactionResponse;
import com.smartbank.dto.UserResponse;
import com.smartbank.service.AdminService;
import com.smartbank.service.EmailChangeRequestService;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/admin")
public class AdminController {

    private final AdminService adminService;
    private final EmailChangeRequestService emailChangeRequestService;

    public AdminController(AdminService adminService, EmailChangeRequestService emailChangeRequestService) {
        this.adminService = adminService;
        this.emailChangeRequestService = emailChangeRequestService;
    }

    @GetMapping("/dashboard")
    public ResponseEntity<AdminDashboardStats> getDashboard() {
        return ResponseEntity.ok(adminService.getDashboardStats());
    }

    @GetMapping("/customers")
    public ResponseEntity<List<UserResponse>> getAllCustomers() {
        return ResponseEntity.ok(adminService.getAllCustomers());
    }

    @GetMapping("/email-change-requests")
    public ResponseEntity<List<EmailChangeRequestResponse>> getPendingEmailChangeRequests() {
        return ResponseEntity.ok(emailChangeRequestService.getPendingRequests());
    }

    @PutMapping("/email-change-requests/{id}/approve")
    public ResponseEntity<EmailChangeRequestResponse> approveEmailChangeRequest(@PathVariable Long id) {
        return ResponseEntity.ok(emailChangeRequestService.approve(id));
    }

    @PutMapping("/email-change-requests/{id}/deny")
    public ResponseEntity<EmailChangeRequestResponse> denyEmailChangeRequest(
            @PathVariable Long id,
            @Valid @RequestBody EmailChangeDenialRequest request) {
        return ResponseEntity.ok(emailChangeRequestService.deny(id, request.getReason()));
    }

    @PutMapping("/customers/{id}/password")
    public ResponseEntity<Void> resetCustomerPassword(
            @PathVariable Long id,
            @Valid @RequestBody AdminPasswordResetRequest request) {
        adminService.resetCustomerPassword(id, request.getNewPassword());
        return ResponseEntity.noContent().build();
    }

    @PutMapping("/customers/{id}/status")
    public ResponseEntity<UserResponse> updateCustomerStatus(
            @PathVariable Long id,
            @Valid @RequestBody StatusUpdateRequest request) {
        return ResponseEntity.ok(adminService.updateCustomerStatus(id, request.getStatus()));
    }

    @GetMapping("/users")
    public ResponseEntity<List<UserResponse>> getAllUsers() {
        return ResponseEntity.ok(adminService.getAllCustomers());
    }

    @GetMapping("/accounts")
    public ResponseEntity<List<AccountResponse>> getAllAccounts() {
        return ResponseEntity.ok(adminService.getAllAccounts());
    }

    @PutMapping("/accounts/{id}/status")
    public ResponseEntity<AccountResponse> updateAccountStatus(
            @PathVariable Long id,
            @Valid @RequestBody StatusUpdateRequest request) {
        return ResponseEntity.ok(adminService.updateAccountStatus(id, request.getStatus()));
    }

    @PutMapping("/accounts/{id}/block")
    public ResponseEntity<AccountResponse> blockAccount(@PathVariable Long id) {
        return ResponseEntity.ok(adminService.updateAccountStatus(id, "BLOCKED"));
    }

    @PutMapping("/accounts/{id}/unblock")
    public ResponseEntity<AccountResponse> unblockAccount(@PathVariable Long id) {
        return ResponseEntity.ok(adminService.updateAccountStatus(id, "ACTIVE"));
    }

    @GetMapping("/transactions")
    public ResponseEntity<List<TransactionResponse>> getAllTransactions() {
        return ResponseEntity.ok(adminService.getAllTransactions());
    }
}