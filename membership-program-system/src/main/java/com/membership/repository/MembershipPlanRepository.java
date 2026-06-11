package com.membership.repository;

import com.membership.model.entity.MembershipPlan;
import com.membership.model.enums.MembershipTier;
import com.membership.model.enums.PlanType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface MembershipPlanRepository extends JpaRepository<MembershipPlan, Long> {
    List<MembershipPlan> findByActiveTrue();
    Optional<MembershipPlan> findByPlanTypeAndTierAndActiveTrue(PlanType planType, MembershipTier tier);
    List<MembershipPlan> findByTierAndActiveTrue(MembershipTier tier);
}
