package com.cosmicdeflation.cryptogenerator.service;

import com.cosmicdeflation.cryptogenerator.dto.CreateExchangeUserParamRequest;
import com.cosmicdeflation.cryptogenerator.dto.ExchangeParamDto;
import com.cosmicdeflation.cryptogenerator.dto.request.UpdateExchangeParamRequest;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.util.List;

public interface ExchangeParamService {
    
    ExchangeParamDto createExchangeParam(CreateExchangeUserParamRequest request);
    
    ExchangeParamDto getExchangeParam(Integer paramId);
    
    List<ExchangeParamDto> getAllExchangeParams();
    
    Page<ExchangeParamDto> getExchangeParamsPageable(Pageable pageable);
    
    List<ExchangeParamDto> getExchangeParamsByExchange(String exchange);
    
    ExchangeParamDto updateExchangeParam(Integer paramId, UpdateExchangeParamRequest request);
    
    void deleteExchangeParam(Integer paramId);
    
    boolean existsByUserAndExchangeAndKey(String exchange, String key);
}
