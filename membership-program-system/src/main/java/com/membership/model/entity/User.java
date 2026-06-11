package com.membership.model.entity;

import com.membership.model.enums.UserCohort;
import jakarta.persistence.*;
import lombok.*;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Entity
@Table(name = "users")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class User {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true)
    private String email;

    @Column(nullable = false)
    private String name;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private UserCohort cohort;

    // Metrics for tier evaluation
    @Column(nullable = false)
    private Integer totalOrderCount;

    @Column(nullable = false, precision = 12, scale = 2)
    private BigDecimal totalOrderValueCurrentMonth;

    @Column(nullable = false)
    private LocalDateTime createdAt;

    @Column(nullable = false)
    private LocalDateTime updatedAt;

    @PrePersist
    protected void onCreate() {
        createdAt = LocalDateTime.now();
        updatedAt = LocalDateTime.now();
        if (totalOrderCount == null) totalOrderCount = 0;
        if (totalOrderValueCurrentMonth == null) totalOrderValueCurrentMonth = BigDecimal.ZERO;
        if (cohort == null) cohort = UserCohort.REGULAR;
    }

    @PreUpdate
    protected void onUpdate() {
        updatedAt = LocalDateTime.now();
    }
}
