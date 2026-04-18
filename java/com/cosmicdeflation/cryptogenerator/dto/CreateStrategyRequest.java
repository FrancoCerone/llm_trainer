package com.cosmicdeflation.cryptogenerator.dto;

import com.cosmicdeflation.cryptogenerator.enums.IntervalType;
import com.cosmicdeflation.cryptogenerator.rest.deserialized.DateDeserializer;
import com.cosmicdeflation.cryptogenerator.rest.deserialized.DateSerializer;
import com.fasterxml.jackson.databind.annotation.JsonDeserialize;
import com.fasterxml.jackson.databind.annotation.JsonSerialize;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.experimental.SuperBuilder;

import java.util.Date;
import java.util.Map;

@Data
@NoArgsConstructor
@SuperBuilder
public class CreateStrategyRequest {

    String name;
    StrategyType type;
    String baseAsset;
    Decimal baseAssetAmount;
    String quoteAsset;
    Decimal quoteAssetAmount;
    Exchange exchange;

    Market market;

    boolean simulation;
    boolean preserveIterationData;

    Map<String, Object> params;

    Decimal takeProfit;
    Decimal stopLoss;
    IntervalType intervalType;

    @JsonDeserialize(using = DateDeserializer.class)
    @JsonSerialize(using = DateSerializer.class)
    Date startDate;
    @JsonDeserialize(using = DateDeserializer.class)
    @JsonSerialize(using = DateSerializer.class)
    Date endDate;
    String profitAndLossCurrency;
}
