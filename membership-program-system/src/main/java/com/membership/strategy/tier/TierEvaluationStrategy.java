package com.membership.strategy.tier;

import com.membership.model.entity.TierUpgradeConfig;
import com.membership.model.entity.User;

/**
 * Strategy interface for evaluating whether a user qualifies for a given tier.
 */
public interface TierEvaluationStrategy {
    boolean qualifies(User user, TierUpgradeConfig config);

    String strategyName();
}
