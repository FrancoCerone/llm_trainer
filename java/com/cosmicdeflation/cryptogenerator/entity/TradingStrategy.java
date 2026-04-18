package com.cosmicdeflation.cryptogenerator.entity;

import com.cosmicdeflation.cryptogenerator.dto.Decimal;
import com.cosmicdeflation.cryptogenerator.entity.converter.DecimalConverter;
import com.cosmicdeflation.cryptogenerator.entity.converter.JsonMapConverter;
import com.cosmicdeflation.cryptogenerator.enums.IntervalType;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Date;
import java.util.Map;

@Data
@Builder(toBuilder = true)
@NoArgsConstructor
@AllArgsConstructor
@Entity
@Table(name = "TRADING_STRATEGY")
public class TradingStrategy {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "ID", unique = true)
    private Integer id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "USER_ID")
    private User user;

    @Column(name = "BASE_ASSET", nullable = false)
    private String baseAsset;

    @Column(name = "BASE_ASSET_AMOUNT", nullable = false)
    @Convert(converter = DecimalConverter.class)
    private Decimal baseAssetAmount;

    @Column(name = "QUOTE_ASSET", nullable = false)
    private String quoteAsset;

    @Column(name = "QUOTE_ASSET_AMOUNT", nullable = false)
    @Convert(converter = DecimalConverter.class)
    private Decimal quoteAssetAmount;

    @Column(name = "PROFIT_AND_LOSS_CURRENCY", nullable = false)
    private String profitAndLossCurrency;

    @Column(name = "NAME", nullable = false)
    private String name;

    @Enumerated(EnumType.STRING)
    @Column(name = "TYPE", nullable = false)
    private Type type;

    @Enumerated(EnumType.STRING)
    @Column(name = "STATUS", nullable = false)
    private Status status;

    @Column(name = "ROW_DATE", nullable = false)
    private Date rowDate;

    @Column(name = "LAST_UPDATE", nullable = false)
    private Date lastUpdate;

    @Column(name = "START_DATE", nullable = false)
    private Date startDate;

    @Column(name = "END_DATE", nullable = false)
    private Date endDate;

    @Column(name = "EXCHANGE", nullable = false)
    private String exchange;

    @Column(name = "MARKET", nullable = false)
    private String market;

    @Column(name = "SIMULATION", nullable = false)
    private boolean simulation;

    @Column(name = "PRESERVE_ITERATION_DATA", nullable = false)
    private boolean preserveIterationData;

    @Column(name = "TAKE_PROFIT")
    @Convert(converter = DecimalConverter.class)
    private Decimal takeProfit;

    @Column(name = "STOP_LOSS")
    @Convert(converter = DecimalConverter.class)
    private Decimal stopLoss;

    @Enumerated(EnumType.STRING)
    @Column(name = "INTERVAL_TYPE", nullable = false)
    private IntervalType intervalType;

    @Column(name = "PARAMS", columnDefinition = "json")
    @Convert(converter = JsonMapConverter.class)
    private Map<String, Object> params;


    @PrePersist
    public void prePersist() {
        this.rowDate = this.lastUpdate = new Date();
    }

    @PreUpdate
    public void preUpdate() {
        this.lastUpdate = new Date();
    }

    public enum Status {
        TO_RUN,
        ACTIVE,
        IN_ERROR,
        COMPLETED,
        PAUSED,
        INTERRUPTED
    }

    public enum Type {

        GRID,
        EMA_FAST_SLOW,
        DCA,
        MOMENTUM_CANDLESTICK,
        LLM_BUILT
    }
}
