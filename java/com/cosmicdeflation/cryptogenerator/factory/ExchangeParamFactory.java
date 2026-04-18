package com.cosmicdeflation.cryptogenerator.factory;

import com.cosmicdeflation.cryptogenerator.dto.CreateExchangeUserParamRequest;
import com.cosmicdeflation.cryptogenerator.dto.ExchangeParamDto;
import com.cosmicdeflation.cryptogenerator.entity.ExchangeParam;

public class ExchangeParamFactory {

    private ExchangeParamFactory() {}

    public static ExchangeParam create(CreateExchangeUserParamRequest request) {

        return ExchangeParam.builder()
                .exchange(request.getExchange())
                .description(request.getDescription())
                .key(request.getKey())
                .value(request.getValue())
                .build();
    }

    public static ExchangeParamDto create(ExchangeParam entity) {
        return ExchangeParamDto.builder()
                .id(entity.getId())
                .userId(entity.getUser().getId())
                .exchange(entity.getExchange())
                .description(entity.getDescription())
                .key(entity.getKey())
                //@todo il valore andrebbe offuscato in uscita
                .value(entity.getValue())
                .build();
    }
}
