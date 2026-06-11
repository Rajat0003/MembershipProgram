package com.membership.service;

import com.membership.exception.ResourceNotFoundException;
import com.membership.model.dto.MembershipPlanResponse;
import com.membership.model.dto.TierBenefitResponse;
import com.membership.model.entity.MembershipPlan;
import com.membership.model.entity.TierBenefitConfig;
import com.membership.model.enums.MembershipTier;
import com.membership.model.enums.PlanType;
import com.membership.repository.MembershipPlanRepository;
import com.membership.repository.TierBenefitConfigRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class MembershipPlanService {

    private final MembershipPlanRepository planRepository;
    private final TierBenefitConfigRepository benefitConfigRepository;

    public List<MembershipPlanResponse> getAllActivePlans() {
        return planRepository.findByActiveTrue().stream()
                .map(this::toResponse)
                .collect(Collectors.toList());
    }

    public MembershipPlanResponse getPlanByTypeAndTier(PlanType planType, MembershipTier tier) {
        MembershipPlan plan = planRepository.findByPlanTypeAndTierAndActiveTrue(planType, tier)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "No active plan found for type=" + planType + " tier=" + tier));
        return toResponse(plan);
    }

    public TierBenefitResponse getBenefitsForTier(MembershipTier tier) {
        TierBenefitConfig config = benefitConfigRepository.findByTier(tier)
                .orElseThrow(() -> new ResourceNotFoundException("No benefit config for tier: " + tier));
        return toTierBenefitResponse(config);
    }

    public MembershipPlan resolvePlan(PlanType planType, MembershipTier tier) {
        return planRepository.findByPlanTypeAndTierAndActiveTrue(planType, tier)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "No active plan found for type=" + planType + " tier=" + tier));
    }

    private MembershipPlanResponse toResponse(MembershipPlan plan) {
        TierBenefitResponse benefits = getBenefitsForTier(plan.getTier());
        return MembershipPlanResponse.builder()
                .planId(plan.getId())
                .planType(plan.getPlanType())
                .tier(plan.getTier())
                .price(plan.getPrice())
                .description(plan.getDescription())
                .durationMonths(plan.getPlanType().getDurationMonths())
                .benefits(benefits)
                .build();
    }

    TierBenefitResponse toTierBenefitResponse(TierBenefitConfig config) {
        return TierBenefitResponse.builder()
                .tier(config.getTier())
                .freeDelivery(config.isFreeDelivery())
                .discountPercentage(config.getDiscountPercentage())
                .exclusiveDealsAccess(config.isExclusiveDealsAccess())
                .earlyAccessToSales(config.isEarlyAccessToSales())
                .prioritySupport(config.isPrioritySupport())
                .monthlyCouponCount(config.getMonthlyCouponCount())
                .maxCouponValue(config.getMaxCouponValue())
                .build();
    }
}
