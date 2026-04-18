package com.cosmicdeflation.cryptogenerator.service.impl;

import com.cosmicdeflation.cryptogenerator.dto.CreateExchangeUserParamRequest;
import com.cosmicdeflation.cryptogenerator.dto.ExchangeParamDto;
import com.cosmicdeflation.cryptogenerator.entity.ExchangeParam;
import com.cosmicdeflation.cryptogenerator.entity.User;
import com.cosmicdeflation.cryptogenerator.factory.ExchangeParamFactory;
import com.cosmicdeflation.cryptogenerator.repository.ExchangeParamRepository;
import com.cosmicdeflation.cryptogenerator.service.ExchangeCredentialService;
import com.cosmicdeflation.cryptogenerator.service.ResourceAccessService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

@Component
public class ExchangeCredentialServiceImpl implements ExchangeCredentialService {

    @Autowired
    ResourceAccessService resourceAccessService;

    @Autowired
    ExchangeParamRepository exchangeParamRepository;

    public ExchangeParamDto createExchangeUserParam(Integer userId, CreateExchangeUserParamRequest request) {
        User user = resourceAccessService.getUser(userId);
        ExchangeParam exchangeParam = ExchangeParamFactory.create(request);
        exchangeParam.setUser(user);
        ExchangeParam savedExchangeParam = exchangeParamRepository.save(exchangeParam);
        return ExchangeParamFactory.create(savedExchangeParam);
    }
}
