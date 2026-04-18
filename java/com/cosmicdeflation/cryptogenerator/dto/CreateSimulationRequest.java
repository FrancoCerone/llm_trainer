package com.cosmicdeflation.cryptogenerator.dto;

import com.cosmicdeflation.cryptogenerator.enums.CombinationMode;
import com.cosmicdeflation.cryptogenerator.enums.IntervalType;
import com.cosmicdeflation.cryptogenerator.rest.deserialized.DateDeserializer;
import com.cosmicdeflation.cryptogenerator.rest.deserialized.DateSerializer;
import com.fasterxml.jackson.databind.annotation.JsonDeserialize;
import com.fasterxml.jackson.databind.annotation.JsonSerialize;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.experimental.SuperBuilder;

import java.util.Date;
import java.util.List;

@Data
@NoArgsConstructor
@SuperBuilder
public class CreateSimulationRequest {


    String name;
    CombinationMode combinationMode;
    StrategyType type;
    boolean preserveIterationData;
    List<IntervalType> intervalTypeList;
    @JsonDeserialize(contentUsing = DateDeserializer.class)
    @JsonSerialize(contentUsing = DateSerializer.class)
    List<Date> startDateList;
    @JsonDeserialize(contentUsing = DateDeserializer.class)
    @JsonSerialize(contentUsing = DateSerializer.class)
    List<Date> endDateList;
    List<String> baseAssetList;
    List<String> quoteAssetList;
    List<String> profitAndLossCurrencyList;
    List<Exchange> exchangeList;
    List<Market> marketList;
    List<Decimal> baseAssetAmountList;
    List<Decimal> quoteAssetAmountList;
    List<Decimal> takeProfitList;
    List<Decimal> stopLossList;

    private List<SimulationParamDto> params;

}
