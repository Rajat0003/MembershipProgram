package com.membership.strategy.tier;

import com.membership.model.entity.TierUpgradeConfig;
import com.membership.model.entity.User;
import com.membership.model.enums.MembershipTier;
import com.membership.repository.TierUpgradeConfigRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.util.List;

/**
 * Evaluates the highest tier a user qualifies for, using a list of strategies (OR logic).
 */
@Component
@RequiredArgsConstructor
@Slf4j
public class TierEvaluationEngine {

    private final List<TierEvaluationStrategy> strategies;
    private final TierUpgradeConfigRepository tierUpgradeConfigRepository;

    /**
     * Returns the highest tier the user qualifies for.
     * Tiers are checked from highest (PLATINUM) to lowest (SILVER).
     * Defaults to SILVER if no higher tier is qualified.
     */
    public MembershipTier evaluateTier(User user) {
        // configs ordered from highest to lowest tier
        List<TierUpgradeConfig> configs = tierUpgradeConfigRepository.findAllByOrderByTierDesc();

        for (TierUpgradeConfig config : configs) {
            boolean qualifies = strategies.stream().anyMatch(strategy -> {
                boolean result = strategy.qualifies(user, config);
                if (result) {
                    log.debug("User {} qualifies for tier {} via strategy {}",
                            user.getId(), config.getTier(), strategy.strategyName());
                }
                return result;
            });

            if (qualifies) {
                return config.getTier();
            }
        }

        return MembershipTier.SILVER;
    }
}
