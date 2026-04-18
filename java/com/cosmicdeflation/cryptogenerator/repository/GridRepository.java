package com.cosmicdeflation.cryptogenerator.repository;

import com.cosmicdeflation.cryptogenerator.entity.Grid;
import com.cosmicdeflation.cryptogenerator.entity.TradingStrategy;
import org.springframework.data.repository.CrudRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface GridRepository extends CrudRepository<Grid, Integer> {

    List<Grid> findByStrategy(TradingStrategy tradingStrategy);

    Integer deleteAllByStrategy(TradingStrategy tradingStrategy);
}
