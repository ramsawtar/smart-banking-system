package com.smartbank.service;

import com.smartbank.entity.EmailChangeRequest;
import com.smartbank.entity.User;
import com.smartbank.repository.EmailChangeRequestRepository;
import com.smartbank.repository.UserRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

class EmailChangeRequestServiceTest {

    private EmailChangeRequestRepository requestRepository;
    private UserRepository userRepository;
    private UserService userService;
    private EmailChangeRequestService service;
    private User customer;

    @BeforeEach
    void setUp() {
        requestRepository = mock(EmailChangeRequestRepository.class);
        userRepository = mock(UserRepository.class);
        userService = mock(UserService.class);
        service = new EmailChangeRequestService(requestRepository, userRepository, userService);

        customer = new User();
        customer.setId(42L);
        customer.setName("Customer");
        customer.setEmail("customer@example.com");
        customer.setRole("CUSTOMER");
        when(userService.getCurrentUserEntity()).thenReturn(customer);
        when(requestRepository.save(any(EmailChangeRequest.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));
    }

    @Test
    void createsNormalizedRequestWhenAddressIsAvailable() {
        when(userRepository.existsByEmailIgnoreCase("new@example.com")).thenReturn(false);
        when(requestRepository.findFirstByUserIdAndStatus(42L, "PENDING")).thenReturn(Optional.empty());

        var response = service.createForCurrentCustomer("  New@Example.com ");

        assertEquals("new@example.com", response.getRequestedEmail());
        assertEquals("PENDING", response.getStatus());
        verify(requestRepository).save(any(EmailChangeRequest.class));
    }

    @Test
    void rejectsAddressAlreadyInUse() {
        when(userRepository.existsByEmailIgnoreCase("taken@example.com")).thenReturn(true);

        assertThrows(IllegalArgumentException.class,
                () -> service.createForCurrentCustomer("taken@example.com"));
        verify(requestRepository, never()).save(any(EmailChangeRequest.class));
    }

    @Test
    void approvalUpdatesEmailOnlyWhenAddressIsStillAvailable() {
        EmailChangeRequest request = request("new@example.com");
        when(requestRepository.findById(7L)).thenReturn(Optional.of(request));
        when(userRepository.existsByEmailIgnoreCase("new@example.com")).thenReturn(false);

        var response = service.approve(7L);

        assertEquals("new@example.com", customer.getEmail());
        assertEquals("APPROVED", response.getStatus());
    }

    @Test
    void approvalDoesNotChangeEmailIfAddressWasTakenAfterSubmission() {
        EmailChangeRequest request = request("new@example.com");
        when(requestRepository.findById(7L)).thenReturn(Optional.of(request));
        when(userRepository.existsByEmailIgnoreCase("new@example.com")).thenReturn(true);

        assertThrows(IllegalArgumentException.class, () -> service.approve(7L));

        assertEquals("customer@example.com", customer.getEmail());
        assertEquals("PENDING", request.getStatus());
    }

    @Test
    void denialStoresReasonForCustomer() {
        EmailChangeRequest request = request("new@example.com");
        when(requestRepository.findById(7L)).thenReturn(Optional.of(request));

        var response = service.deny(7L, "  Please provide matching documentation.  ");

        assertEquals("DENIED", response.getStatus());
        assertEquals("Please provide matching documentation.", response.getDenialReason());
    }

    private EmailChangeRequest request(String requestedEmail) {
        EmailChangeRequest request = new EmailChangeRequest();
        request.setUser(customer);
        request.setRequestedEmail(requestedEmail);
        return request;
    }
}
