package com.membership.controller;

import com.membership.model.dto.ApiResponse;
import com.membership.model.dto.MembershipPlanResponse;
import com.membership.model.dto.TierBenefitResponse;
import com.membership.model.enums.MembershipTier;
import com.membership.model.enums.PlanType;
import com.membership.service.MembershipPlanService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/v1/plans")
@RequiredArgsConstructor
@Tag(name = "Membership Plans", description = "Browse available membership plans and tier benefits")
public class MembershipPlanController {

    private final MembershipPlanService membershipPlanService;

    @GetMapping("/fetch-all")
    @Operation(summary = "Get all active membership plans",
               description = "Returns all plan+tier combinations with pricing and benefits — shown to user before subscribe")
    public ResponseEntity<ApiResponse<List<MembershipPlanResponse>>> getAllPlans() {
        List<MembershipPlanResponse> plans = membershipPlanService.getAllActivePlans();
        return ResponseEntity.ok(ApiResponse.success(plans, "Plans fetched successfully"));
    }

    @GetMapping("/{planType}/{tier}")
    @Operation(summary = "Get a specific plan by type and tier")
    public ResponseEntity<ApiResponse<MembershipPlanResponse>> getPlan(
            @PathVariable PlanType planType,
            @PathVariable MembershipTier tier) {
        MembershipPlanResponse plan = membershipPlanService.getPlanByTypeAndTier(planType, tier);
        return ResponseEntity.ok(ApiResponse.success(plan, "Plan fetched"));
    }

    @GetMapping("/benefits/{tier}")
    @Operation(summary = "Get benefits for a specific tier")
    public ResponseEntity<ApiResponse<TierBenefitResponse>> getBenefits(@PathVariable MembershipTier tier) {
        TierBenefitResponse benefits = membershipPlanService.getBenefitsForTier(tier);
        return ResponseEntity.ok(ApiResponse.success(benefits, "Benefits fetched"));
    }
}
