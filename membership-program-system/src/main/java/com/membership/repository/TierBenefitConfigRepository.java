package com.membership.repository;

import com.membership.model.entity.TierBenefitConfig;
import com.membership.model.enums.MembershipTier;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface TierBenefitConfigRepository extends JpaRepository<TierBenefitConfig, Long> {
    Optional<TierBenefitConfig> findByTier(MembershipTier tier);
}
