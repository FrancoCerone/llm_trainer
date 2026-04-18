package com.cosmicdeflation.cryptogenerator.repository;

import com.cosmicdeflation.cryptogenerator.dto.Exchange;
import com.cosmicdeflation.cryptogenerator.entity.ExchangeParam;
import com.cosmicdeflation.cryptogenerator.entity.User;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.repository.CrudRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface ExchangeParamRepository extends CrudRepository<ExchangeParam, Integer> {

    Optional<ExchangeParam> findByUserAndExchangeAndKey(User user, Exchange exchange, String key);
    
    List<ExchangeParam> findByUser(User user);
    
    Page<ExchangeParam> findByUser(User user, Pageable pageable);
    
    List<ExchangeParam> findByUserAndExchange(User user, Exchange exchange);
    
    Optional<ExchangeParam> findByIdAndUser(Integer id, User user);
    
    void deleteByIdAndUser(Integer id, User user);
}
