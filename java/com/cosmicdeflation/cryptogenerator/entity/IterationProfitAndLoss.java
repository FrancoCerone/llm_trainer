package com.cosmicdeflation.cryptogenerator.entity;

import com.cosmicdeflation.cryptogenerator.dto.Decimal;
import com.cosmicdeflation.cryptogenerator.entity.converter.DecimalConverter;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Date;

@Data
@Builder(toBuilder = true)
@NoArgsConstructor
@AllArgsConstructor
@Entity
@Table(name = "ITERATION_PROFIT_AND_LOSS")
public class IterationProfitAndLoss {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "ID", unique = true)
    private Integer id;

    @Column(name = "BASE_ASSET_AMOUNT", nullable = false)
    @Convert(converter = DecimalConverter.class)
    private Decimal baseAssetAmount;

    @Column(name = "BASE_FEE_AMOUNT", nullable = false)
    @Convert(converter = DecimalConverter.class)
    private Decimal baseFeeAmount;

    @Column(name = "QUOTE_ASSET_AMOUNT", nullable = false)
    @Convert(converter = DecimalConverter.class)
    private Decimal quoteAssetAmount;

    @Column(name = "QUOTE_FEE_AMOUNT", nullable = false)
    @Convert(converter = DecimalConverter.class)
    private Decimal quoteFeeAmount;

    @Column(name = "PNL_ASSET_AMOUNT", nullable = false)
    @Convert(converter = DecimalConverter.class)
    private Decimal pnlAssetAmount;

    @Column(name = "PNL_ASSET_FEE_AMOUNT", nullable = false)
    @Convert(converter = DecimalConverter.class)
    private Decimal pnlAssetFeeAmount;

    @Column(name = "ITERATION_DATE", nullable = false)
    private Date iterationDate;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "STRATEGY_ID", nullable = false)
    private TradingStrategy tradingStrategy;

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
