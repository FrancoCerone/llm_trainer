package com.cosmicdeflation.cryptogenerator.dto;

import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;
import lombok.experimental.SuperBuilder;

@EqualsAndHashCode
@Data
@NoArgsConstructor
@SuperBuilder
public class StartStopImportRequest {

	String baseAsset;
	String quoteAsset;
	Exchange exchange;
}
