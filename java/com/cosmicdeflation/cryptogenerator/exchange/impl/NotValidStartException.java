package com.cosmicdeflation.cryptogenerator.exchange.impl;

import com.cosmicdeflation.cryptogenerator.dto.Exchange;
import com.cosmicdeflation.cryptogenerator.dto.Market;
import com.cosmicdeflation.cryptogenerator.enums.IntervalType;
import com.cosmicdeflation.cryptogenerator.utils.DateUtils;
import lombok.Data;

import java.util.Date;

@Data
public class NotValidStartException extends Exception {

    private String baseAsset;
    private String quoteAsset;
    private IntervalType intervalType;
    private Exchange exchange;
    private Market market;
    private Date start;
    private String message;

    public NotValidStartException(Date start, String baseAsset, String quoteAsset, Exchange exchange, Market market, IntervalType intervalType, String message) {
        this.start = start;
        this.baseAsset = baseAsset;
        this.quoteAsset = quoteAsset;
        this.intervalType = intervalType;
        this.exchange = exchange;
        this.market = market;
        this.message = message;
    }

    @Override
    public String toString() {
        return "SymbolNotFoundException {" +
                "message='" + message + '\'' +
                "StartDatet='" + DateUtils.convertDateToString(start) + '\'' +
                "baseAsset='" + baseAsset + '\'' +
                ", quoteAsset='" + quoteAsset + '\'' +
                ", intervalType=" + intervalType +
                ", exchange=" + exchange +
                ", market=" + market +
                '}';
    }

}
