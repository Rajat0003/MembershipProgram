package com.membership.model.dto;

import com.membership.model.enums.MembershipTier;
import com.membership.model.enums.PlanType;
import lombok.Builder;
import lombok.Data;

import java.math.BigDecimal;

@Data
@Builder
public class MembershipPlanResponse {
    private Long planId;
    private PlanType planType;
    private MembershipTier tier;
    private BigDecimal price;
    private String description;
    private int durationMonths;
    private TierBenefitResponse benefits;
}
