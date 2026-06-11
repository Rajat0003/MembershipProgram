package com.membership.strategy.tier;

import com.membership.model.entity.TierUpgradeConfig;
import com.membership.model.entity.User;
import org.springframework.stereotype.Component;

@Component
public class OrderCountStrategy implements TierEvaluationStrategy {

    @Override
    public boolean qualifies(User user, TierUpgradeConfig config) {
        if (config.getMinOrderCount() == null) return false;
        return user.getTotalOrderCount() >= config.getMinOrderCount();
    }

    @Override
    public String strategyName() {
        return "ORDER_COUNT";
    }
}
