package com.cosmicdeflation.cryptogenerator.entity;

import com.cosmicdeflation.cryptogenerator.enums.SubscriptionStatus;
import jakarta.persistence.*;
import lombok.*;

import java.util.Date;

@Getter
@Setter
@EqualsAndHashCode
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Entity
@Table(name = "SUBSCRIPTION")
public class Subscription {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "ID", unique = true, nullable = false)
    private Integer id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "USER_ID", nullable = false)
    private User user;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "PLAN_ID", nullable = false)
    private Plan plan;

    @Column(name = "START_DATE", nullable = false)
    private Date startDate;

    @Column(name = "END_DATE")
    private Date endDate;

    @Enumerated(EnumType.STRING)
    @Column(name = "STATUS", nullable = false)
    private SubscriptionStatus status;

    @Column(name = "ROW_DATE", nullable = false)
    private Date rowDate;

    @Column(name = "LAST_UPDATE", nullable = false)
    private Date lastUpdate;

    @PrePersist
    public void prePersist() {
        this.rowDate = this.lastUpdate = new Date();
    }

    @PreUpdate
    public void preUpdate() {
        this.lastUpdate = new Date();
    }
}
