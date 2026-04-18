package com.cosmicdeflation.cryptogenerator.repository;

import com.cosmicdeflation.cryptogenerator.entity.TradingStrategy;
import com.cosmicdeflation.cryptogenerator.entity.User;
import com.cosmicdeflation.cryptogenerator.specification.TradingStrategyFilterCriteria;
import com.cosmicdeflation.cryptogenerator.specification.TradingStrategySpecification;
import java.util.List;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.repository.CrudRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface TradingStrategyRepository extends CrudRepository<TradingStrategy, Integer>, JpaSpecificationExecutor<TradingStrategy> {

    Page<TradingStrategy> findAllByUser(User user, Pageable pageable);

}
