package com.cosmicdeflation.cryptogenerator.service;

import com.cosmicdeflation.cryptogenerator.dto.Exchange;
import com.cosmicdeflation.cryptogenerator.service.impl.util.StartStopResult;

public interface StartStopService {
	
	StartStopResult start(String quoteAsset, String baseAsset, Exchange exchange);
	StartStopResult stop(String quoteAsset, String baseAsset, Exchange exchange);
}
