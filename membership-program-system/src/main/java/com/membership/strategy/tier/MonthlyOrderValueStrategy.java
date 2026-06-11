package com.membership.strategy.tier;

import com.membership.model.entity.TierUpgradeConfig;
import com.membership.model.entity.User;
import org.springframework.stereotype.Component;

@Component
public class MonthlyOrderValueStrategy implements TierEvaluationStrategy {

    @Override
    public boolean qualifies(User user, TierUpgradeConfig config) {
        if (config.getMinMonthlyOrderValue() == null) return false;
        return user.getTotalOrderValueCurrentMonth()
                .compareTo(config.getMinMonthlyOrderValue()) >= 0;
    }

    @Override
    public String strategyName() {
        return "MONTHLY_ORDER_VALUE";
    }
}
