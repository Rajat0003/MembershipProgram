package com.membership.model.dto;

import com.membership.model.enums.MembershipTier;
import com.membership.model.enums.PlanType;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
public class SubscribeRequest {

    @NotNull(message = "User ID is required")
    private Long userId;

    @NotNull(message = "Plan type is required")
    private PlanType planType;

    @NotNull(message = "Membership tier is required")
    private MembershipTier tier;
}
