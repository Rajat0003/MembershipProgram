package com.membership.controller;

import com.membership.model.dto.ApiResponse;
import com.membership.model.dto.CreateUserRequest;
import com.membership.model.dto.UpdateOrderMetricsRequest;
import com.membership.model.entity.User;
import com.membership.service.SubscriptionService;
import com.membership.service.UserService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/v1/users")
@RequiredArgsConstructor
@Tag(name = "Users", description = "User management APIs")
public class UserController {

    private final UserService userService;
    private final SubscriptionService subscriptionService;

    @PostMapping("/create-user")
    @Operation(summary = "Create a new user")
    public ResponseEntity<ApiResponse<User>> createUser(@Valid @RequestBody CreateUserRequest request) {
        User user = userService.createUser(request);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.success(user, "User created successfully"));
    }

    @GetMapping("/{userId}")
    @Operation(summary = "Get user by ID")
    public ResponseEntity<ApiResponse<User>> getUser(@PathVariable Long userId) {
        return ResponseEntity.ok(ApiResponse.success(userService.getUser(userId), "User fetched"));
    }

    @GetMapping("/fetch-all")
    @Operation(summary = "List all users")
    public ResponseEntity<ApiResponse<List<User>>> getAllUsers() {
        return ResponseEntity.ok(ApiResponse.success(userService.getAllUsers(), "Users fetched"));
    }

    @PutMapping("/{userId}/order-metrics")
    @Operation(summary = "Update user order metrics (called by order service)",
               description = "Updates totalOrderCount and monthly order value; triggers tier re-evaluation")
    public ResponseEntity<ApiResponse<Object>> updateOrderMetrics(
            @PathVariable Long userId,
            @Valid @RequestBody UpdateOrderMetricsRequest request) {

        User user = userService.updateOrderMetrics(userId, request);
        try {
            var subscription = subscriptionService.reEvaluateTier(userId);
            return ResponseEntity.ok(ApiResponse.success(
                    java.util.Map.of("user", user, "subscription", subscription),
                    "Metrics updated and tier re-evaluated"));
        } catch (Exception e) {
            return ResponseEntity.ok(ApiResponse.success(user, "Metrics updated (no active subscription to re-evaluate)"));
        }
    }
}
