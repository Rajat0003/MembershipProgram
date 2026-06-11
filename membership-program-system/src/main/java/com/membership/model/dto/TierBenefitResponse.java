package com.membership.model.dto;

import com.membership.model.enums.MembershipTier;
import lombok.Builder;
import lombok.Data;

import java.math.BigDecimal;

@Data
@Builder
public class TierBenefitResponse {
    private MembershipTier tier;
    private boolean freeDelivery;
    private BigDecimal discountPercentage;
    private boolean exclusiveDealsAccess;
    private boolean earlyAccessToSales;
    private boolean prioritySupport;
    private int monthlyCouponCount;
    private BigDecimal maxCouponValue;
}
