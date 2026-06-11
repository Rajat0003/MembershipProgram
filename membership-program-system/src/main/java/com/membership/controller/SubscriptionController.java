package com.membership.controller;

import com.membership.model.dto.ApiResponse;
import com.membership.model.dto.ChangeTierRequest;
import com.membership.model.dto.SubscribeRequest;
import com.membership.model.dto.SubscriptionResponse;
import com.membership.service.SubscriptionService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/v1/subscriptions")
@RequiredArgsConstructor
@Tag(name = "Subscriptions", description = "Subscribe, upgrade, downgrade, cancel and track memberships")
public class SubscriptionController {

    private final SubscriptionService subscriptionService;

    @PostMapping("/subscribe")
    @Operation(summary = "Subscribe to a membership plan",
               description = "Creates an active subscription for a user. Tier may be auto-upgraded based on order history.")
    public ResponseEntity<ApiResponse<SubscriptionResponse>> subscribe(
            @Valid @RequestBody SubscribeRequest request) {
        SubscriptionResponse response = subscriptionService.subscribe(request);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.success(response, "Subscription created successfully"));
    }

    @GetMapping("/user/{userId}/active")
    @Operation(summary = "Get active subscription for a user")
    public ResponseEntity<ApiResponse<SubscriptionResponse>> getActiveSubscription(
            @PathVariable Long userId) {
        SubscriptionResponse response = subscriptionService.getActiveSubscription(userId);
        return ResponseEntity.ok(ApiResponse.success(response, "Active subscription fetched"));
    }

    @GetMapping("/user/{userId}/history")
    @Operation(summary = "Get full subscription history for a user")
    public ResponseEntity<ApiResponse<List<SubscriptionResponse>>> getHistory(
            @PathVariable Long userId) {
        List<SubscriptionResponse> history = subscriptionService.getSubscriptionHistory(userId);
        return ResponseEntity.ok(ApiResponse.success(history, "Subscription history fetched"));
    }

    @PatchMapping("/{subscriptionId}/tier")
    @Operation(summary = "Upgrade or downgrade membership tier",
               description = "Changes the tier of an existing active subscription. Works for both upgrade and downgrade.")
    public ResponseEntity<ApiResponse<SubscriptionResponse>> changeTier(
            @PathVariable Long subscriptionId,
            @Valid @RequestBody ChangeTierRequest request) {
        SubscriptionResponse response = subscriptionService.changeTier(subscriptionId, request);
        String action = request.getNewTier().name();
        return ResponseEntity.ok(ApiResponse.success(response, "Tier changed to " + action));
    }

    @DeleteMapping("/{subscriptionId}")
    @Operation(summary = "Cancel an active subscription")
    public ResponseEntity<ApiResponse<SubscriptionResponse>> cancel(
            @PathVariable Long subscriptionId) {
        SubscriptionResponse response = subscriptionService.cancel(subscriptionId);
        return ResponseEntity.ok(ApiResponse.success(response, "Subscription cancelled"));
    }

    @PostMapping("/user/{userId}/re-evaluate-tier")
    @Operation(summary = "Manually trigger tier re-evaluation",
               description = "Re-evaluates the user's tier based on current order metrics and updates subscription if needed.")
    public ResponseEntity<ApiResponse<SubscriptionResponse>> reEvaluateTier(
            @PathVariable Long userId) {
        SubscriptionResponse response = subscriptionService.reEvaluateTier(userId);
        return ResponseEntity.ok(ApiResponse.success(response, "Tier re-evaluated"));
    }
}
