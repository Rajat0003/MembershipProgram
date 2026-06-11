package com.membership.model.dto;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PositiveOrZero;
import lombok.Data;

import java.math.BigDecimal;

@Data
public class UpdateOrderMetricsRequest {

    @NotNull
    @PositiveOrZero
    private Integer totalOrderCount;

    @NotNull
    @PositiveOrZero
    private BigDecimal totalOrderValueCurrentMonth;
}
