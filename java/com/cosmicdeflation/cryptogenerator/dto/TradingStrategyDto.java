package com.cosmicdeflation.cryptogenerator.dto;

import com.cosmicdeflation.cryptogenerator.enums.IntervalType;
import com.cosmicdeflation.cryptogenerator.rest.deserialized.DateDeserializer;
import com.cosmicdeflation.cryptogenerator.rest.deserialized.DateSerializer;
import com.fasterxml.jackson.databind.annotation.JsonDeserialize;
import com.fasterxml.jackson.databind.annotation.JsonSerialize;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.experimental.SuperBuilder;
import org.springframework.lang.Nullable;

import java.util.Date;
import java.util.Map;

@Data
@SuperBuilder
@NoArgsConstructor
@AllArgsConstructor
public class TradingStrategyDto {


    Integer id;
    String name;
    boolean simulation;
    boolean preserveIterationData;
    StrategyStatus status;
    StrategyType type;
    Integer userId;
    String baseAsset;
    Decimal baseAssetAmount;
    String quoteAsset;
    Decimal quoteAssetAmount;
    String profitAndLossCurrency;
    Exchange exchange;
    IntervalType intervalType;
    Decimal takeProfit;
    Decimal stopLoss;
    Market market;
    @JsonDeserialize(using = DateDeserializer.class)
    @JsonSerialize(using = DateSerializer.class)
    @Nullable
    Date startDate;
    @JsonDeserialize(using = DateDeserializer.class)
    @JsonSerialize(using = DateSerializer.class)
    @Nullable
    Date endDate;


    Map<String, Object> params;
    Date createDate;
    Date lastUpdate;

}
