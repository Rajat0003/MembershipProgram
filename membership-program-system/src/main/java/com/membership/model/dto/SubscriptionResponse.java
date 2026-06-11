package com.membership.model.dto;

import com.membership.model.enums.MembershipTier;
import com.membership.model.enums.PlanType;
import com.membership.model.enums.SubscriptionStatus;
import lombok.Builder;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
@Builder
public class SubscriptionResponse {
    private Long subscriptionId;
    private Long userId;
    private String userName;
    private PlanType planType;
    private MembershipTier subscribedTier;
    private MembershipTier currentTier;        // may differ if auto-upgraded
    private SubscriptionStatus status;
    private BigDecimal planPrice;
    private LocalDateTime startDate;
    private LocalDateTime endDate;
    private long daysRemaining;
    private boolean active;
    private TierBenefitResponse currentBenefits;
}
