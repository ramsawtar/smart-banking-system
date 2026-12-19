package com.smartbank.service;

import com.smartbank.dto.EmailChangeRequestResponse;
import com.smartbank.entity.EmailChangeRequest;
import com.smartbank.entity.User;
import com.smartbank.exception.ResourceNotFoundException;
import com.smartbank.repository.EmailChangeRequestRepository;
import com.smartbank.repository.UserRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Locale;

@Service
public class EmailChangeRequestService {

    private final EmailChangeRequestRepository requestRepository;
    private final UserRepository userRepository;
    private final UserService userService;

    public EmailChangeRequestService(EmailChangeRequestRepository requestRepository,
                                    UserRepository userRepository,
                                    UserService userService) {
        this.requestRepository = requestRepository;
        this.userRepository = userRepository;
        this.userService = userService;
    }

    @Transactional
    public EmailChangeRequestResponse createForCurrentCustomer(String proposedEmail) {
        User customer = userService.getCurrentUserEntity();
        if (!"CUSTOMER".equalsIgnoreCase(customer.getRole())) {
            throw new IllegalArgumentException("Only customers can request an email change");
        }

        String normalizedEmail = proposedEmail.trim().toLowerCase(Locale.ROOT);
        if (customer.getEmail().equalsIgnoreCase(normalizedEmail)) {
            throw new IllegalArgumentException("The requested email is already on your account");
        }
        if (userRepository.existsByEmailIgnoreCase(normalizedEmail)) {
            throw new IllegalArgumentException("That email address is already associated with an account");
        }
        if (requestRepository.findFirstByUserIdAndStatus(customer.getId(), "PENDING").isPresent()) {
            throw new IllegalArgumentException("You already have an email change request awaiting review");
        }

        EmailChangeRequest request = new EmailChangeRequest();
        request.setUser(customer);
        request.setRequestedEmail(normalizedEmail);
        return toResponse(requestRepository.save(request));
    }

    @Transactional(readOnly = true)
    public List<EmailChangeRequestResponse> getCurrentCustomerRequests() {
        User customer = userService.getCurrentUserEntity();
        return requestRepository.findByUserIdOrderByRequestedAtDesc(customer.getId())
                .stream()
                .map(this::toResponse)
                .toList();
    }

    @Transactional(readOnly = true)
    public List<EmailChangeRequestResponse> getPendingRequests() {
        return requestRepository.findByStatusOrderByRequestedAtAsc("PENDING")
                .stream()
                .map(this::toResponse)
                .toList();
    }

    @Transactional
    public EmailChangeRequestResponse approve(Long requestId) {
        EmailChangeRequest request = getPendingRequest(requestId);
        User customer = request.getUser();
        String requestedEmail = request.getRequestedEmail();
        if (customer.getEmail().equalsIgnoreCase(requestedEmail)) {
            throw new IllegalArgumentException("The customer already uses that email address");
        }
        if (userRepository.existsByEmailIgnoreCase(requestedEmail)) {
            throw new IllegalArgumentException("That email address is now associated with another account");
        }

        customer.setEmail(requestedEmail);
        userRepository.save(customer);
        request.setStatus("APPROVED");
        request.setReviewedAt(LocalDateTime.now());
        return toResponse(requestRepository.save(request));
    }

    @Transactional
    public EmailChangeRequestResponse deny(Long requestId, String reason) {
        EmailChangeRequest request = getPendingRequest(requestId);
        String trimmedReason = reason.trim();
        if (trimmedReason.isEmpty()) {
            throw new IllegalArgumentException("A reason is required when denying an email change request");
        }

        request.setStatus("DENIED");
        request.setDenialReason(trimmedReason);
        request.setReviewedAt(LocalDateTime.now());
        return toResponse(requestRepository.save(request));
    }

    private EmailChangeRequest getPendingRequest(Long requestId) {
        EmailChangeRequest request = requestRepository.findById(requestId)
                .orElseThrow(() -> new ResourceNotFoundException("Email change request not found: " + requestId));
        if (!"PENDING".equals(request.getStatus())) {
            throw new IllegalArgumentException("This email change request has already been reviewed");
        }
        return request;
    }

    private EmailChangeRequestResponse toResponse(EmailChangeRequest request) {
        User customer = request.getUser();
        return new EmailChangeRequestResponse(
                request.getId(),
                customer.getId(),
                customer.getName(),
                customer.getEmail(),
                request.getRequestedEmail(),
                request.getStatus(),
                request.getDenialReason(),
                request.getRequestedAt(),
                request.getReviewedAt()
        );
    }
}
