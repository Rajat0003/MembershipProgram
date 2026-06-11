package com.membership.model.entity;

import com.membership.model.enums.MembershipTier;
import jakarta.persistence.*;
import lombok.*;

import java.math.BigDecimal;


@Entity
@Table(name = "tier_benefit_configs")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class TierBenefitConfig {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Enumerated(EnumType.STRING)
    @Column(unique = true, nullable = false)
    private MembershipTier tier;

    // Delivery
    @Column(nullable = false)
    private boolean freeDelivery;

    @Column(nullable = false, precision = 5, scale = 2)
    private BigDecimal discountPercentage;   // extra % off eligible items

    @Column(nullable = false)
    private boolean exclusiveDealsAccess;

    @Column(nullable = false)
    private boolean earlyAccessToSales;

    @Column(nullable = false)
    private boolean prioritySupport;

    // Coupon
    @Column(nullable = false)
    private int monthlyCouponCount;

    @Column(nullable = false, precision = 5, scale = 2)
    private BigDecimal maxCouponValue;
}
