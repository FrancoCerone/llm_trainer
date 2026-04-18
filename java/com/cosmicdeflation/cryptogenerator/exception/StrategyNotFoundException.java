package com.cosmicdeflation.cryptogenerator.exception;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.ResponseStatus;

@ResponseStatus(value = HttpStatus.NOT_FOUND)
public class StrategyNotFoundException extends RuntimeException {
	public StrategyNotFoundException(Integer strategyID, String strategyType) {
		super(String.format(strategyType + " strategy id=%d not found", strategyID));
	}
}
