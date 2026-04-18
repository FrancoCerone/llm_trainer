package com.cosmicdeflation.cryptogenerator.entity;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Date;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Entity
@Table(name = "STRATEGY_ITERATION_LOG")
public class StrategyIterationLog {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "ID", unique = true)
    private Integer id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "ITERATION_ID")
    private StrategyIteration strategyIteration;

    @Column(name = "ADDITIONAL_DATA")
    private String additionalData;

    @Enumerated(EnumType.STRING)
    @Column(name = "OPERATION_DONE", nullable = false)
    private OperationDone operationDone;

    @Column(name = "LOG_MESSAGE")
    private String logMessage;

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

    public enum OperationDone {
        OPENED_ORDERS,
        CLOSED_ORDERS,
        NOTHING,
        IN_ERROR,
        OPENED_TRADE,
        CLOSED_TRADE
    }
}
