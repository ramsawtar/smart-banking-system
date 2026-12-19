package com.smartbank.controller;

import com.smartbank.dto.UserRequest;
import com.smartbank.dto.UserResponse;
import com.smartbank.dto.EmailChangeRequestCreate;
import com.smartbank.dto.EmailChangeRequestResponse;
import com.smartbank.service.EmailChangeRequestService;
import com.smartbank.service.UserService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import jakarta.validation.Valid;

import java.util.List;

@RestController
@RequestMapping("/api/users")
public class UserController {

    private final UserService userService;
    private final EmailChangeRequestService emailChangeRequestService;

    public UserController(UserService userService, EmailChangeRequestService emailChangeRequestService) {
        this.userService = userService;
        this.emailChangeRequestService = emailChangeRequestService;
    }

//    @PostMapping
//    public UserResponse createUser(
//            @Valid @RequestBody UserRequest request) {
//
//        return userService.createUser(request);
//    }

    @GetMapping
    public List<UserResponse> getAllUsers() {

        return userService.getAllUsers();
    }

    @GetMapping("/{id}")
    public UserResponse getUserById(
            @PathVariable Long id) {

        return userService.getUserById(id);
    }



    @GetMapping("/me")
    public ResponseEntity<UserResponse> getCurrentUser() {
        return ResponseEntity.ok(userService.getCurrentUserProfile());
    }

    @PutMapping("/me")
    public ResponseEntity<UserResponse> updateCurrentUser(
            @Valid @RequestBody com.smartbank.dto.UserUpdateRequest request) {
        return ResponseEntity.ok(userService.updateCurrentProfile(request));
    }

    @PostMapping("/me/email-change-requests")
    public ResponseEntity<EmailChangeRequestResponse> createEmailChangeRequest(
            @Valid @RequestBody EmailChangeRequestCreate request) {
        return ResponseEntity.ok(emailChangeRequestService.createForCurrentCustomer(request.getRequestedEmail()));
    }

    @GetMapping("/me/email-change-requests")
    public ResponseEntity<List<EmailChangeRequestResponse>> getMyEmailChangeRequests() {
        return ResponseEntity.ok(emailChangeRequestService.getCurrentCustomerRequests());
    }

    @PutMapping("/change-password")
    public ResponseEntity<String> changePassword(
            @Valid @RequestBody com.smartbank.dto.ChangePasswordRequest request) {
        userService.changeCurrentPassword(request);
        return ResponseEntity.ok("Password changed successfully");
    }

    @PutMapping("/{id}")
    public ResponseEntity<UserResponse> updateUser(
            @PathVariable Long id,
            @Valid @RequestBody com.smartbank.dto.UserUpdateRequest request) {
        return ResponseEntity.ok(userService.updateUser(id, request));
    }

    @PutMapping("/{id}/password")
    public ResponseEntity<String> changeUserPassword(
            @PathVariable Long id,
            @Valid @RequestBody com.smartbank.dto.ChangePasswordRequest request) {
        userService.changePassword(id, request);
        return ResponseEntity.ok("Password changed successfully");
    }

    @DeleteMapping("/{id}")
    public String deleteUser(@PathVariable Long id) {
        userService.deleteUser(id);
        return "User deleted successfully";
    }

    @PostMapping("/register")
    public ResponseEntity<UserResponse> createUser(
            @Valid @RequestBody UserRequest request) {

        return ResponseEntity.ok(userService.createUser(request));
    }
}