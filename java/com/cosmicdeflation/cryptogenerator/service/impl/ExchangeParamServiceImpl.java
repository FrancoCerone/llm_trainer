package com.cosmicdeflation.cryptogenerator.service.impl;

import com.cosmicdeflation.cryptogenerator.dto.CreateExchangeUserParamRequest;
import com.cosmicdeflation.cryptogenerator.dto.Exchange;
import com.cosmicdeflation.cryptogenerator.dto.ExchangeParamDto;
import com.cosmicdeflation.cryptogenerator.dto.request.UpdateExchangeParamRequest;
import com.cosmicdeflation.cryptogenerator.entity.ExchangeParam;
import com.cosmicdeflation.cryptogenerator.entity.User;
import com.cosmicdeflation.cryptogenerator.exception.ExchangeParamNotFoundException;
import com.cosmicdeflation.cryptogenerator.factory.ExchangeParamFactory;
import com.cosmicdeflation.cryptogenerator.repository.ExchangeParamRepository;
import com.cosmicdeflation.cryptogenerator.service.AuthenticationService;
import com.cosmicdeflation.cryptogenerator.service.ExchangeParamService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Slf4j
@Transactional
public class ExchangeParamServiceImpl implements ExchangeParamService {

    private final ExchangeParamRepository exchangeParamRepository;
    private final AuthenticationService authenticationService;

    @Override
    public ExchangeParamDto createExchangeParam(CreateExchangeUserParamRequest request) {
        User user = authenticationService.getAuthenticatedUser();
        log.info("Creating exchange param for user: {}", user.getId());
        
        // Check if param already exists for this user, exchange and key
        if (existsByUserAndExchangeAndKey(request.getExchange().name(), request.getKey())) {
            throw new IllegalArgumentException("Exchange parameter already exists for this user, exchange and key");
        }
        
        ExchangeParam exchangeParam = ExchangeParamFactory.create(request);
        exchangeParam.setUser(user);
        
        ExchangeParam savedExchangeParam = exchangeParamRepository.save(exchangeParam);
        log.info("Created exchange param with id: {}", savedExchangeParam.getId());
        
        return ExchangeParamFactory.create(savedExchangeParam);
    }

    @Override
    public ExchangeParamDto getExchangeParam(Integer paramId) {
        User user = authenticationService.getAuthenticatedUser();
        log.info("Getting exchange param with id: {} for user: {}", paramId, user.getId());
        
        ExchangeParam exchangeParam = exchangeParamRepository.findByIdAndUser(paramId, user)
                .orElseThrow(() -> new ExchangeParamNotFoundException("id", user.getId()));
        
        return ExchangeParamFactory.create(exchangeParam);
    }

    @Override
    public List<ExchangeParamDto> getAllExchangeParams() {
        User user = authenticationService.getAuthenticatedUser();
        log.info("Getting all exchange params for user: {}", user.getId());
        
        List<ExchangeParam> exchangeParams = exchangeParamRepository.findByUser(user);
        
        return exchangeParams.stream()
                .map(ExchangeParamFactory::create)
                .collect(Collectors.toList());
    }

    @Override
    public Page<ExchangeParamDto> getExchangeParamsPageable(Pageable pageable) {
        User user = authenticationService.getAuthenticatedUser();
        log.info("Getting exchange params pageable for user: {}", user.getId());
        
        Page<ExchangeParam> exchangeParamsPage = exchangeParamRepository.findByUser(user, pageable);
        
        return exchangeParamsPage.map(ExchangeParamFactory::create);
    }

    @Override
    public List<ExchangeParamDto> getExchangeParamsByExchange(String exchange) {
        User user = authenticationService.getAuthenticatedUser();
        log.info("Getting exchange params for user: {} and exchange: {}", user.getId(), exchange);
        
        try {
            Exchange exchangeEnum = Exchange.valueOf(exchange.toUpperCase());
            List<ExchangeParam> exchangeParams = exchangeParamRepository.findByUserAndExchange(user, exchangeEnum);
            
            return exchangeParams.stream()
                    .map(ExchangeParamFactory::create)
                    .collect(Collectors.toList());
        } catch (IllegalArgumentException e) {
            throw new IllegalArgumentException("Invalid exchange: " + exchange);
        }
    }

    @Override
    public ExchangeParamDto updateExchangeParam(Integer paramId, UpdateExchangeParamRequest request) {
        User user = authenticationService.getAuthenticatedUser();
        log.info("Updating exchange param with id: {} for user: {}", paramId, user.getId());
        
        ExchangeParam existingParam = exchangeParamRepository.findByIdAndUser(paramId, user)
                .orElseThrow(() -> new ExchangeParamNotFoundException("id", user.getId()));
        
        // Update fields if provided
        if (request.getExchange() != null) {
            existingParam.setExchange(request.getExchange());
        }
        if (request.getDescription() != null) {
            existingParam.setDescription(request.getDescription());
        }
        if (request.getKey() != null) {
            existingParam.setKey(request.getKey());
        }
        if (request.getValue() != null) {
            existingParam.setValue(request.getValue());
        }
        
        ExchangeParam updatedParam = exchangeParamRepository.save(existingParam);
        log.info("Updated exchange param with id: {}", updatedParam.getId());
        
        return ExchangeParamFactory.create(updatedParam);
    }

    @Override
    public void deleteExchangeParam(Integer paramId) {
        User user = authenticationService.getAuthenticatedUser();
        log.info("Deleting exchange param with id: {} for user: {}", paramId, user.getId());
        
        if (!exchangeParamRepository.findByIdAndUser(paramId, user).isPresent()) {
            throw new ExchangeParamNotFoundException("id", user.getId());
        }
        
        exchangeParamRepository.deleteByIdAndUser(paramId, user);
        log.info("Deleted exchange param with id: {}", paramId);
    }

    @Override
    public boolean existsByUserAndExchangeAndKey(String exchange, String key) {
        User user = authenticationService.getAuthenticatedUser();
        
        try {
            Exchange exchangeEnum = Exchange.valueOf(exchange.toUpperCase());
            return exchangeParamRepository.findByUserAndExchangeAndKey(user, exchangeEnum, key).isPresent();
        } catch (IllegalArgumentException e) {
            return false;
        }
    }
}
