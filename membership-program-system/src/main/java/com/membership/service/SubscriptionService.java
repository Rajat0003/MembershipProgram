package com.membership.service;

import com.membership.exception.MembershipException;
import com.membership.exception.ResourceNotFoundException;
import com.membership.model.dto.*;
import com.membership.model.entity.*;
import com.membership.model.enums.*;
import com.membership.repository.*;
import com.membership.model.dto.ChangeTierRequest;
import com.membership.model.dto.SubscribeRequest;
import com.membership.model.dto.SubscriptionResponse;
import com.membership.model.entity.MembershipPlan;
import com.membership.model.entity.Subscription;
import com.membership.model.entity.TierBenefitConfig;
import com.membership.model.entity.User;
import com.membership.model.enums.MembershipTier;
import com.membership.model.enums.SubscriptionStatus;
import com.membership.repository.SubscriptionRepository;
import com.membership.repository.TierBenefitConfigRepository;
import com.membership.strategy.tier.TierEvaluationEngine;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.locks.ReentrantLock;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Slf4j
public class SubscriptionService {

    private final SubscriptionRepository subscriptionRepository;
    private final UserService userService;
    private final MembershipPlanService membershipPlanService;
    private final TierBenefitConfigRepository tierBenefitConfigRepository;
    private final TierEvaluationEngine tierEvaluationEngine;

    /**
     * Per-user locks to prevent concurrent subscription mutations (e.g., double-subscribe race).
     * ConcurrentHashMap ensures the lock map itself is thread-safe.
     * Locks are lazily created and are lightweight (no DB row locking needed for this use-case).
     */
    private final Map<Long, ReentrantLock> userLocks = new ConcurrentHashMap<>();

    private ReentrantLock getLockForUser(Long userId) {
        return userLocks.computeIfAbsent(userId, id -> new ReentrantLock());
    }

    // ─────────────────────────────────── Subscribe ───────────────────────────────────

    @Transactional
    public SubscriptionResponse subscribe(SubscribeRequest request) {
        ReentrantLock lock = getLockForUser(request.getUserId());
        lock.lock();
        try {
            User user = userService.getUser(request.getUserId());

            if (subscriptionRepository.existsByUserIdAndStatus(request.getUserId(), SubscriptionStatus.ACTIVE)) {
                throw new MembershipException("User already has an active subscription. Cancel or upgrade it first.");
            }

            MembershipPlan plan = membershipPlanService.resolvePlan(request.getPlanType(), request.getTier());

            LocalDateTime now = LocalDateTime.now();
            LocalDateTime endDate = now.plusMonths(plan.getPlanType().getDurationMonths());

            // Auto-evaluate tier based on user's current metrics (may be higher than selected)
            MembershipTier evaluatedTier = tierEvaluationEngine.evaluateTier(user);
            MembershipTier effectiveTier = evaluatedTier.isHigherThan(request.getTier())
                    ? evaluatedTier : request.getTier();

            Subscription subscription = Subscription.builder()
                    .user(user)
                    .plan(plan)
                    .status(SubscriptionStatus.ACTIVE)
                    .currentTier(effectiveTier)
                    .startDate(now)
                    .endDate(endDate)
                    .build();

            subscription = subscriptionRepository.save(subscription);
            log.info("User {} subscribed to {}/{}, effective tier: {}", user.getId(),
                    plan.getPlanType(), plan.getTier(), effectiveTier);
            return toResponse(subscription);
        } finally {
            lock.unlock();
        }
    }

    // ──────────────────────────────────── Get ────────────────────────────────────────

    @Transactional(readOnly = true)
    public SubscriptionResponse getActiveSubscription(Long userId) {
        Subscription sub = subscriptionRepository.findByUserIdAndStatus(userId, SubscriptionStatus.ACTIVE)
                .orElseThrow(() -> new ResourceNotFoundException("No active subscription for user: " + userId));
        return toResponse(sub);
    }

    @Transactional(readOnly = true)
    public List<SubscriptionResponse> getSubscriptionHistory(Long userId) {
        userService.getUser(userId); // validate user exists
        return subscriptionRepository.findByUserId(userId).stream()
                .map(this::toResponse)
                .collect(Collectors.toList());
    }

    // ──────────────────────────────── Change Tier ────────────────────────────────────

    @Transactional
    public SubscriptionResponse changeTier(Long subscriptionId, ChangeTierRequest request) {
        Subscription subscription = getActiveSubscriptionById(subscriptionId);
        ReentrantLock lock = getLockForUser(subscription.getUser().getId());
        lock.lock();
        try {
            MembershipTier currentTier = subscription.getCurrentTier();
            MembershipTier newTier = request.getNewTier();

            if (currentTier == newTier) {
                throw new MembershipException("Already on tier: " + newTier);
            }

            String changeType = newTier.isHigherThan(currentTier) ? "Upgrade" : "Downgrade";
            log.info("{} subscription {} from {} to {}", changeType, subscriptionId, currentTier, newTier);

            subscription.setCurrentTier(newTier);
            subscription = subscriptionRepository.save(subscription);
            return toResponse(subscription);
        } finally {
            lock.unlock();
        }
    }

    // ──────────────────────────────────── Cancel ─────────────────────────────────────

    @Transactional
    public SubscriptionResponse cancel(Long subscriptionId) {
        Subscription subscription = getActiveSubscriptionById(subscriptionId);
        ReentrantLock lock = getLockForUser(subscription.getUser().getId());
        lock.lock();
        try {
            subscription.setStatus(SubscriptionStatus.CANCELLED);
            subscription = subscriptionRepository.save(subscription);
            log.info("Cancelled subscription {} for user {}", subscriptionId, subscription.getUser().getId());
            return toResponse(subscription);
        } finally {
            lock.unlock();
        }
    }

    // ──────────────────── Re-evaluate tier based on latest metrics ───────────────────

    @Transactional
    public SubscriptionResponse reEvaluateTier(Long userId) {
        Subscription subscription = subscriptionRepository.findByUserIdAndStatus(userId, SubscriptionStatus.ACTIVE)
                .orElseThrow(() -> new ResourceNotFoundException("No active subscription for user: " + userId));
        ReentrantLock lock = getLockForUser(userId);
        lock.lock();
        try {
            User user = userService.getUser(userId);
            MembershipTier newTier = tierEvaluationEngine.evaluateTier(user);
            MembershipTier currentTier = subscription.getCurrentTier();

            if (newTier != currentTier) {
                log.info("Auto tier change for user {}: {} -> {}", userId, currentTier, newTier);
                subscription.setCurrentTier(newTier);
                subscription = subscriptionRepository.save(subscription);
            }
            return toResponse(subscription);
        } finally {
            lock.unlock();
        }
    }

    // ─────────────────── Scheduled job: expire stale subscriptions ───────────────────

    @Scheduled(fixedDelay = 60_000) // every minute
    @Transactional
    public void expireSubscriptions() {
        List<Subscription> expired = subscriptionRepository.findExpiredSubscriptions(LocalDateTime.now());
        if (!expired.isEmpty()) {
            log.info("Expiring {} subscriptions", expired.size());
            expired.forEach(s -> s.setStatus(SubscriptionStatus.EXPIRED));
            subscriptionRepository.saveAll(expired);
        }
    }

    // ─────────────────────────────────── Helpers ─────────────────────────────────────

    private Subscription getActiveSubscriptionById(Long subscriptionId) {
        Subscription sub = subscriptionRepository.findById(subscriptionId)
                .orElseThrow(() -> new ResourceNotFoundException("Subscription not found: " + subscriptionId));
        if (sub.getStatus() != SubscriptionStatus.ACTIVE) {
            throw new MembershipException("Subscription is not active. Status: " + sub.getStatus());
        }
        return sub;
    }

    private SubscriptionResponse toResponse(Subscription sub) {
        TierBenefitConfig benefitConfig = tierBenefitConfigRepository
                .findByTier(sub.getCurrentTier())
                .orElseThrow(() -> new ResourceNotFoundException("Benefits not found for tier: " + sub.getCurrentTier()));

        long daysRemaining = ChronoUnit.DAYS.between(LocalDateTime.now(), sub.getEndDate());

        return SubscriptionResponse.builder()
                .subscriptionId(sub.getId())
                .userId(sub.getUser().getId())
                .userName(sub.getUser().getName())
                .planType(sub.getPlan().getPlanType())
                .subscribedTier(sub.getPlan().getTier())
                .currentTier(sub.getCurrentTier())
                .status(sub.getStatus())
                .planPrice(sub.getPlan().getPrice())
                .startDate(sub.getStartDate())
                .endDate(sub.getEndDate())
                .daysRemaining(Math.max(0, daysRemaining))
                .active(sub.isActive())
                .currentBenefits(membershipPlanService.toTierBenefitResponse(benefitConfig))
                .build();
    }
}
