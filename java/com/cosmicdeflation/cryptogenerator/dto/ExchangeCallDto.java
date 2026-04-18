package com.cosmicdeflation.cryptogenerator.dto;

import com.cosmicdeflation.cryptogenerator.enums.IntervalType;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;

@EqualsAndHashCode
@Data
@AllArgsConstructor
@NoArgsConstructor
public class ExchangeCallDto {

	String baseAsset;
	String quoteAsset;
	private IntervalType interval;
	private Integer limit;
	private Long startTime;
	private Long endTime;

}
