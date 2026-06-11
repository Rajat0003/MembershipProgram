package com.membership.model.entity;

import com.membership.model.enums.MembershipTier;
import com.membership.model.enums.UserCohort;
import jakarta.persistence.*;
import lombok.*;

import java.math.BigDecimal;


@Entity
@Table(name = "tier_upgrade_configs")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class TierUpgradeConfig {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Enumerated(EnumType.STRING)
    @Column(unique = true, nullable = false)
    private MembershipTier tier;

    // Criterion 1: minimum total order count
    private Integer minOrderCount;

    // Criterion 2: minimum total order value in current month
    @Column(precision = 12, scale = 2)
    private BigDecimal minMonthlyOrderValue;

    // Criterion 3: user cohort that auto-qualifies
    @Enumerated(EnumType.STRING)
    private UserCohort qualifyingCohort;
}
