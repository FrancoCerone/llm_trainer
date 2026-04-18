package com.cosmicdeflation.cryptogenerator.specification;

import com.cosmicdeflation.cryptogenerator.entity.TradingStrategy;
import com.cosmicdeflation.cryptogenerator.entity.User;
import com.cosmicdeflation.cryptogenerator.enums.IntervalType;
import lombok.Builder;
import lombok.Data;

import java.util.Date;

@Data
@Builder
public class TradingStrategyFilterCriteria {

    private User user;
    private String baseAsset;
    private String quoteAsset;
    private TradingStrategy.Status status;
    private Date startDateGreaterOrThanOrEqualTo;
    private Date endDateLessThanOrEqualTo;
    private String exchange;
    private String market;
    private IntervalType intervalType;
    private Boolean simulation;
}
