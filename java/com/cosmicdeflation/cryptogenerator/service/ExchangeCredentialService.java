package com.cosmicdeflation.cryptogenerator.service;

import com.cosmicdeflation.cryptogenerator.dto.CreateExchangeUserParamRequest;
import com.cosmicdeflation.cryptogenerator.dto.ExchangeParamDto;

public interface ExchangeCredentialService {
    ExchangeParamDto createExchangeUserParam(Integer userId, CreateExchangeUserParamRequest request);
}
