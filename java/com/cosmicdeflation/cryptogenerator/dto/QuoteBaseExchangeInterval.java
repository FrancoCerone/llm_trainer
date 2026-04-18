package com.cosmicdeflation.cryptogenerator.dto;

import com.binance.api.client.domain.market.CandlestickInterval;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.ToString;

@Getter
@Setter
@EqualsAndHashCode
@Builder
@NoArgsConstructor
@AllArgsConstructor
@ToString
public class QuoteBaseExchangeInterval {

	String quoteAsset;
	String baseAsset;
	Exchange exchange;
	CandlestickInterval interval;

	public String getSymbol() {
		return quoteAsset + baseAsset;
	}

}
