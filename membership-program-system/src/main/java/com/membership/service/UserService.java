package com.membership.service;

import com.membership.exception.MembershipException;
import com.membership.exception.ResourceNotFoundException;
import com.membership.model.dto.CreateUserRequest;
import com.membership.model.dto.UpdateOrderMetricsRequest;
import com.membership.model.entity.User;
import com.membership.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
@Slf4j
public class UserService {

    private final UserRepository userRepository;

    @Transactional
    public User createUser(CreateUserRequest request) {
        if (userRepository.existsByEmail(request.getEmail())) {
            throw new MembershipException("Email already registered: " + request.getEmail());
        }
        User user = User.builder()
                .name(request.getName())
                .email(request.getEmail())
                .cohort(request.getCohort())
                .totalOrderCount(0)
                .totalOrderValueCurrentMonth(java.math.BigDecimal.ZERO)
                .build();
        return userRepository.save(user);
    }

    @Transactional(readOnly = true)
    public User getUser(Long userId) {
        return userRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("User not found: " + userId));
    }

    @Transactional(readOnly = true)
    public List<User> getAllUsers() {
        return userRepository.findAll();
    }

    /**
     * Update order metrics - typically called by order service after order placement.
     * Triggers tier re-evaluation for active subscriptions.
     */
    @Transactional
    public User updateOrderMetrics(Long userId, UpdateOrderMetricsRequest request) {
        User user = getUser(userId);
        user.setTotalOrderCount(request.getTotalOrderCount());
        user.setTotalOrderValueCurrentMonth(request.getTotalOrderValueCurrentMonth());
        log.info("Updated order metrics for user {}: orders={}, monthlyValue={}",
                userId, request.getTotalOrderCount(), request.getTotalOrderValueCurrentMonth());
        return userRepository.save(user);
    }
}
