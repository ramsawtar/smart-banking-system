package com.smartbank.service;

import com.smartbank.dto.AccountResponse;
import com.smartbank.dto.AdminDashboardStats;
import com.smartbank.dto.TransactionResponse;
import com.smartbank.dto.UserResponse;
import com.smartbank.mapper.AccountMapper;
import com.smartbank.mapper.TransactionMapper;
import com.smartbank.mapper.UserMapper;
import com.smartbank.entity.User;
import com.smartbank.exception.ResourceNotFoundException;
import com.smartbank.repository.AccountRepository;
import com.smartbank.repository.TransactionRepository;
import com.smartbank.repository.UserRepository;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.List;
import java.util.Locale;

@Service
public class AdminService {

    private final UserRepository userRepository;
    private final AccountRepository accountRepository;
    private final TransactionRepository transactionRepository;
    private final AccountService accountService;
    private final PasswordEncoder passwordEncoder;

    public AdminService(UserRepository userRepository,
                        AccountRepository accountRepository,
                        TransactionRepository transactionRepository,
                        AccountService accountService,
                        PasswordEncoder passwordEncoder) {
        this.userRepository = userRepository;
        this.accountRepository = accountRepository;
        this.transactionRepository = transactionRepository;
        this.accountService = accountService;
        this.passwordEncoder = passwordEncoder;
    }

    public AdminDashboardStats getDashboardStats() {
        long totalCustomers = userRepository.findAll().stream()
                .filter(u -> "CUSTOMER".equalsIgnoreCase(u.getRole()))
                .count();

        long totalAccounts = accountRepository.count();
        long activeAccounts = accountRepository.countByStatus("ACTIVE");
        long blockedAccounts = accountRepository.countByStatus("BLOCKED");

        BigDecimal totalBankBalance = accountRepository.getTotalBankBalance();
        if (totalBankBalance == null) {
            totalBankBalance = BigDecimal.ZERO;
        }

        long totalTransactions = transactionRepository.count();
        long totalDeposits = transactionRepository.countByTransactionType("DEPOSIT");
        long totalWithdrawals = transactionRepository.countByTransactionType("WITHDRAW");
        long totalTransfers = transactionRepository.countByTransactionType("TRANSFER_OUT");

        List<TransactionResponse> recentTransactions = transactionRepository
                .findTop10ByOrderByTransactionDateDesc()
                .stream()
                .map(TransactionMapper::toResponse)
                .toList();

        return new AdminDashboardStats(
                totalCustomers,
                totalAccounts,
                activeAccounts,
                blockedAccounts,
                totalBankBalance,
                totalTransactions,
                totalDeposits,
                totalWithdrawals,
                totalTransfers,
                recentTransactions
        );
    }

    public List<UserResponse> getAllCustomers() {
        return userRepository.findAll().stream()
                .filter(u -> "CUSTOMER".equalsIgnoreCase(u.getRole()))
                .map(UserMapper::toResponse)
                .toList();
    }

    public void resetCustomerPassword(Long userId, String newPassword) {
        User user = getCustomer(userId);
        user.setPassword(passwordEncoder.encode(newPassword));
        userRepository.save(user);
    }

    public UserResponse updateCustomerStatus(Long userId, String status) {
        String normalizedStatus = status.toUpperCase(Locale.ROOT);
        if (!"ACTIVE".equals(normalizedStatus) && !"BLOCKED".equals(normalizedStatus)) {
            throw new IllegalArgumentException("Customer status must be ACTIVE or BLOCKED");
        }

        User user = getCustomer(userId);
        user.setStatus(normalizedStatus);
        return UserMapper.toResponse(userRepository.save(user));
    }

    private User getCustomer(Long userId) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("User not found with id: " + userId));
        if (!"CUSTOMER".equalsIgnoreCase(user.getRole())) {
            throw new IllegalArgumentException("Admin actions are only available for customer accounts");
        }
        return user;
    }

    public List<AccountResponse> getAllAccounts() {
        return accountService.getAllAccounts();
    }

    public AccountResponse updateAccountStatus(Long accountId, String status) {
        return accountService.updateAccountStatus(accountId, status);
    }

    public List<TransactionResponse> getAllTransactions() {
        return transactionRepository.findAllByOrderByTransactionDateDesc()
                .stream()
                .map(TransactionMapper::toResponse)
                .toList();
    }
}
