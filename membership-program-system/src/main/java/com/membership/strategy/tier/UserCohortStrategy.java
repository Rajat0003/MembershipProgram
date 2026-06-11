package com.membership.strategy.tier;

import com.membership.model.entity.TierUpgradeConfig;
import com.membership.model.entity.User;
import org.springframework.stereotype.Component;

@Component
public class UserCohortStrategy implements TierEvaluationStrategy {

    @Override
    public boolean qualifies(User user, TierUpgradeConfig config) {
        if (config.getQualifyingCohort() == null) return false;
        return user.getCohort() == config.getQualifyingCohort();
    }

    @Override
    public String strategyName() {
        return "USER_COHORT";
    }
}
