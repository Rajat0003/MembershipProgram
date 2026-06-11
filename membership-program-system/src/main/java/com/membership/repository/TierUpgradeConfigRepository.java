package com.membership.repository;

import com.membership.model.entity.TierUpgradeConfig;
import com.membership.model.enums.MembershipTier;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface TierUpgradeConfigRepository extends JpaRepository<TierUpgradeConfig, Long> {
    Optional<TierUpgradeConfig> findByTier(MembershipTier tier);
    List<TierUpgradeConfig> findAllByOrderByTierDesc();
}
