package com.smartbank.repository;

import com.smartbank.entity.EmailChangeRequest;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface EmailChangeRequestRepository extends JpaRepository<EmailChangeRequest, Long> {

    List<EmailChangeRequest> findByStatusOrderByRequestedAtAsc(String status);

    List<EmailChangeRequest> findByUserIdOrderByRequestedAtDesc(Long userId);

    Optional<EmailChangeRequest> findFirstByUserIdAndStatus(Long userId, String status);
}
