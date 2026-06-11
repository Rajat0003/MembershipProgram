package com.membership.config;

import com.membership.model.entity.MembershipPlan;
import com.membership.model.entity.TierBenefitConfig;
import com.membership.model.entity.TierUpgradeConfig;
import com.membership.model.entity.User;
import com.membership.model.enums.MembershipTier;
import com.membership.model.enums.PlanType;
import com.membership.model.enums.UserCohort;
import com.membership.repository.MembershipPlanRepository;
import com.membership.repository.TierBenefitConfigRepository;
import com.membership.repository.TierUpgradeConfigRepository;
import com.membership.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;

@Component
@RequiredArgsConstructor
@Slf4j
public class DataSeeder implements CommandLineRunner {

    private final MembershipPlanRepository planRepository;
    private final TierBenefitConfigRepository benefitConfigRepository;
    private final TierUpgradeConfigRepository upgradeConfigRepository;
    private final UserRepository userRepository;

    @Override
    @Transactional
    public void run(String... args) {
        seedTierBenefits();
        seedTierUpgradeConfigs();
        seedMembershipPlans();
        seedDemoUsers();
        log.info("✅ Data seeding complete.");
    }

    private void seedTierBenefits() {
        // SILVER
        benefitConfigRepository.save(TierBenefitConfig.builder()
                .tier(MembershipTier.SILVER)
                .freeDelivery(false)
                .discountPercentage(new BigDecimal("5.00"))
                .exclusiveDealsAccess(false)
                .earlyAccessToSales(false)
                .prioritySupport(false)
                .monthlyCouponCount(1)
                .maxCouponValue(new BigDecimal("50.00"))
                .build());

        // GOLD
        benefitConfigRepository.save(TierBenefitConfig.builder()
                .tier(MembershipTier.GOLD)
                .freeDelivery(true)
                .discountPercentage(new BigDecimal("10.00"))
                .exclusiveDealsAccess(true)
                .earlyAccessToSales(false)
                .prioritySupport(false)
                .monthlyCouponCount(3)
                .maxCouponValue(new BigDecimal("150.00"))
                .build());

        // PLATINUM
        benefitConfigRepository.save(TierBenefitConfig.builder()
                .tier(MembershipTier.PLATINUM)
                .freeDelivery(true)
                .discountPercentage(new BigDecimal("20.00"))
                .exclusiveDealsAccess(true)
                .earlyAccessToSales(true)
                .prioritySupport(true)
                .monthlyCouponCount(5)
                .maxCouponValue(new BigDecimal("500.00"))
                .build());

        log.info("Seeded tier benefit configs.");
    }

    private void seedTierUpgradeConfigs() {
        // SILVER — base tier, no criteria needed (everyone starts here)
        upgradeConfigRepository.save(TierUpgradeConfig.builder()
                .tier(MembershipTier.SILVER)
                .minOrderCount(0)
                .minMonthlyOrderValue(BigDecimal.ZERO)
                .qualifyingCohort(null)
                .build());

        // GOLD — 10+ orders OR ₹5000 monthly spend
        upgradeConfigRepository.save(TierUpgradeConfig.builder()
                .tier(MembershipTier.GOLD)
                .minOrderCount(10)
                .minMonthlyOrderValue(new BigDecimal("5000.00"))
                .qualifyingCohort(null)
                .build());

        // PLATINUM — 25+ orders OR ₹15000 monthly spend OR VIP/INFLUENCER cohort
        upgradeConfigRepository.save(TierUpgradeConfig.builder()
                .tier(MembershipTier.PLATINUM)
                .minOrderCount(25)
                .minMonthlyOrderValue(new BigDecimal("15000.00"))
                .qualifyingCohort(UserCohort.VIP)
                .build());

        log.info("Seeded tier upgrade configs.");
    }

    private void seedMembershipPlans() {
        // SILVER plans
        createPlan(PlanType.MONTHLY,    MembershipTier.SILVER,  "99.00",  "Silver Monthly — 5% off, 1 coupon/month");
        createPlan(PlanType.QUARTERLY,  MembershipTier.SILVER,  "249.00", "Silver Quarterly — save 16% vs monthly");
        createPlan(PlanType.YEARLY,     MembershipTier.SILVER,  "899.00", "Silver Yearly — save 24% vs monthly");

        // GOLD plans
        createPlan(PlanType.MONTHLY,    MembershipTier.GOLD,    "199.00", "Gold Monthly — free delivery + 10% off");
        createPlan(PlanType.QUARTERLY,  MembershipTier.GOLD,    "499.00", "Gold Quarterly — save 16% vs monthly");
        createPlan(PlanType.YEARLY,     MembershipTier.GOLD,    "1799.00","Gold Yearly — best value for regular shoppers");

        // PLATINUM plans
        createPlan(PlanType.MONTHLY,    MembershipTier.PLATINUM,"399.00", "Platinum Monthly — 20% off + priority support");
        createPlan(PlanType.QUARTERLY,  MembershipTier.PLATINUM,"999.00", "Platinum Quarterly — premium at scale");
        createPlan(PlanType.YEARLY,     MembershipTier.PLATINUM,"3499.00","Platinum Yearly — ultimate membership-program experience");

        log.info("Seeded {} membership plans.", planRepository.count());
    }

    private void createPlan(PlanType type, MembershipTier tier, String price, String description) {
        planRepository.save(MembershipPlan.builder()
                .planType(type)
                .tier(tier)
                .price(new BigDecimal(price))
                .active(true)
                .description(description)
                .build());
    }

    private void seedDemoUsers() {
        userRepository.save(User.builder()
                .name("Alice (Regular)")
                .email("alice@example.com")
                .cohort(UserCohort.REGULAR)
                .totalOrderCount(3)
                .totalOrderValueCurrentMonth(new BigDecimal("1200.00"))
                .build());

        userRepository.save(User.builder()
                .name("Bob (Power Buyer)")
                .email("bob@example.com")
                .cohort(UserCohort.REGULAR)
                .totalOrderCount(15)
                .totalOrderValueCurrentMonth(new BigDecimal("8000.00"))
                .build());

        userRepository.save(User.builder()
                .name("Rajat (VIP)")
                .email("rajat@example.com")
                .cohort(UserCohort.VIP)
                .totalOrderCount(5)
                .totalOrderValueCurrentMonth(new BigDecimal("2000.00"))
                .build());

        userRepository.save(User.builder()
                .name("Raj (Influencer)")
                .email("raj@example.com")
                .cohort(UserCohort.INFLUENCER)
                .totalOrderCount(30)
                .totalOrderValueCurrentMonth(new BigDecimal("20000.00"))
                .build());

        log.info("Seeded demo users.");
    }
}
