package com.cosmicdeflation.cryptogenerator.entity;

import com.cosmicdeflation.cryptogenerator.dto.Decimal;
import com.cosmicdeflation.cryptogenerator.entity.converter.DecimalConverter;
import com.cosmicdeflation.cryptogenerator.entity.converter.JsonMapConverter;
import jakarta.persistence.Column;
import jakarta.persistence.Convert;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.hibernate.annotations.Immutable;

import java.util.Date;
import java.util.Map;

@Data
@Entity
@Immutable
@NoArgsConstructor
@AllArgsConstructor
@Table(name = "v_top_profitable_strategies")
public class TopProfitableStrategyViewEntity {

    @Id
    @Column(name = "strategy_id")
    private Integer strategyId;

    @Column(name = "strategy_name")
    private String strategyName;

    @Column(name = "strategy_type")
    private String strategyType;

    @Column(name = "base_asset")
    private String baseAsset;

    @Column(name = "base_asset_amount")
    @Convert(converter = DecimalConverter.class)
    private Decimal baseAssetAmount;

    @Column(name = "quote_asset")
    private String quoteAsset;

    @Column(name = "quote_asset_amount")
    @Convert(converter = DecimalConverter.class)
    private Decimal quoteAssetAmount;

    @Column(name = "profit_and_loss_currency")
    private String profitAndLossCurrency;

    @Column(name = "exchange")
    private String exchange;

    @Column(name = "market")
    private String market;

    @Column(name = "interval_type")
    private String intervalType;

    @Column(name = "start_date")
    private Date startDate;

    @Column(name = "end_date")
    private Date endDate;

    @Column(name = "take_profit")
    @Convert(converter = DecimalConverter.class)
    private Decimal takeProfit;

    @Column(name = "stop_loss")
    @Convert(converter = DecimalConverter.class)
    private Decimal stopLoss;

    @Column(name = "params")
    @Convert(converter = JsonMapConverter.class)
    private Map<String, Object> params;

    @Column(name = "simulation")
    private Boolean simulation;

    @Column(name = "initial_pnl_asset_amount")
    @Convert(converter = DecimalConverter.class)
    private Decimal initialPnlAssetAmount;

    @Column(name = "final_pnl_asset_amount")
    @Convert(converter = DecimalConverter.class)
    private Decimal finalPnlAssetAmount;

    @Column(name = "final_pnl_asset_fee_amount")
    @Convert(converter = DecimalConverter.class)
    private Decimal finalPnlAssetFeeAmount;

    @Column(name = "calculated_pnl")
    @Convert(converter = DecimalConverter.class)
    private Decimal calculatedPnl;

    @Column(name = "calculated_pnl_percentage")
    @Convert(converter = DecimalConverter.class)
    private Decimal calculatedPnlPercentage;
}
