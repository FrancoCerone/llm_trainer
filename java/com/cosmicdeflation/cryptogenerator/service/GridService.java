package com.cosmicdeflation.cryptogenerator.service;

import com.cosmicdeflation.cryptogenerator.dto.CreateStrategyRequest;
import com.cosmicdeflation.cryptogenerator.dto.Decimal;
import com.cosmicdeflation.cryptogenerator.dto.GridDto;
import com.cosmicdeflation.cryptogenerator.entity.TradingStrategy;
import com.cosmicdeflation.cryptogenerator.strategy.param.ParameterExtractorException;

import java.util.List;

public interface GridService {

    /**
     * Generates grids based on the trading strategy parameters without persisting them.
     * Pure computation - no database interaction.
     *
     * @param tradingStrategy the trading strategy containing grid parameters
     * @return list of generated GridDto objects
     * @throws ParameterExtractorException if required parameters are missing or invalid
     */
    List<GridDto> generateGrids(TradingStrategy tradingStrategy) throws ParameterExtractorException;

    /**
     * Generates grids based on the strategy request parameters without persisting them.
     * Overload for validation use cases where TradingStrategy entity is not yet created.
     * Pure computation - no database interaction.
     *
     * @param request the strategy creation request containing grid parameters
     * @return list of generated GridDto objects
     * @throws ParameterExtractorException if required parameters are missing or invalid
     */
    List<GridDto> generateGrids(CreateStrategyRequest request) throws ParameterExtractorException;

    /**
     * Persists the provided grids associating them with the given trading strategy.
     * Does not use @Transactional - relies on caller's transaction context.
     *
     * @param tradingStrategy the trading strategy to associate grids with
     * @param grids the list of grids to persist
     * @return list of persisted GridDto objects with IDs
     */
    List<GridDto> saveGrids(TradingStrategy tradingStrategy, List<GridDto> grids);

    List<GridDto> findByStrategy(TradingStrategy tradingStrategy);

    Integer deleteByStrategy(TradingStrategy tradingStrategy);
}
