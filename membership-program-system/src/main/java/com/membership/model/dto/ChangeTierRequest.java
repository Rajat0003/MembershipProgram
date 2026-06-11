package com.membership.model.dto;

import com.membership.model.enums.MembershipTier;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
public class ChangeTierRequest {

    @NotNull(message = "New tier is required")
    private MembershipTier newTier;
}
