package com.cosmicdeflation.cryptogenerator.entity;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Date;
import java.util.List;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Entity
@Table(name = "STRATEGY_ITERATION")
public class StrategyIteration {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "ID", unique = true)
    private Integer id;

    @Column(name = "ITERATION_INDEX", nullable = false)
    private Integer iterationIndex;

    @OneToMany(mappedBy = "strategyIteration")
    private List<StrategyIterationLog> strategyIterationLogList;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "STRATEGY_ID", nullable = false)
    private TradingStrategy tradingStrategy;

    @Enumerated(EnumType.STRING)
    @Column(name = "STATUS", nullable = false)
    private IterationStatus status;

    @Column(name = "time_of_iteration", nullable = false)
    private Date timeOfIteration;

    @Column(name = "execution_time", nullable = false)
    private Integer executionTime;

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

    public enum IterationStatus {
        DONE,
        IN_ERROR,

        CANDLESTICK_MISSING,

        IN_PROGRESS,
        INTERRUPTED,
        SKIPPED
    }

}
