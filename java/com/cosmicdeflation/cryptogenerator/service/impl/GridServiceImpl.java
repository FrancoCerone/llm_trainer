package com.cosmicdeflation.cryptogenerator.service.impl;

import com.cosmicdeflation.cryptogenerator.configuration.CacheConfig;
import com.cosmicdeflation.cryptogenerator.dto.CreateStrategyRequest;
import com.cosmicdeflation.cryptogenerator.dto.Decimal;
import com.cosmicdeflation.cryptogenerator.dto.GridDto;
import com.cosmicdeflation.cryptogenerator.entity.Grid;
import com.cosmicdeflation.cryptogenerator.entity.TradingStrategy;
import com.cosmicdeflation.cryptogenerator.factory.ArithmeticGridFactory;
import com.cosmicdeflation.cryptogenerator.factory.GeometricGridFactory;
import com.cosmicdeflation.cryptogenerator.factory.GridFactory;
import com.cosmicdeflation.cryptogenerator.repository.GridRepository;
import com.cosmicdeflation.cryptogenerator.service.GridService;
import com.cosmicdeflation.cryptogenerator.strategy.param.ParameterExtractor;
import com.cosmicdeflation.cryptogenerator.strategy.param.ParameterExtractorException;
import com.cosmicdeflation.cryptogenerator.strategy.param.grid.GridType;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.stereotype.Service;

import java.util.*;

import static com.cosmicdeflation.cryptogenerator.strategy.param.grid.GridStrategyParams.*;

@Service
public class GridServiceImpl implements GridService {

    private final ParameterExtractor parameterExtractor;
    private final Map<GridType, GridFactory> gridFactoryMap;
    private final GridRepository gridRepository;

    public GridServiceImpl(
            ParameterExtractor parameterExtractor,
            ArithmeticGridFactory arithmeticGridFactory,
            GeometricGridFactory geometricGridFactory,
            GridRepository gridRepository
    ) {
        this.parameterExtractor = parameterExtractor;
        this.gridFactoryMap = new EnumMap<>(GridType.class);
        this.gridFactoryMap.put(GridType.ARITHMETIC, arithmeticGridFactory);
        this.gridFactoryMap.put(GridType.GEOMETRIC, geometricGridFactory);
        this.gridRepository = gridRepository;
    }

    /**
     * Encapsulates the extracted grid parameters.
     */
    private record GridParameters(GridType gridType, Decimal lowerPrice, Decimal upperPrice, Integer numberOfGrids) {}

    /**
     * Extracts and validates grid parameters from a params map.
     *
     * @param params the parameters map
     * @return GridParameters record with validated values
     * @throws ParameterExtractorException if required parameters are missing or invalid
     */
    private GridParameters extractGridParameters(Map<String, Object> params) throws ParameterExtractorException {
        GridType type = parameterExtractor.extractParam(params, GRID_TYPE)
                .orElseThrow(() -> new ParameterExtractorException("Parameter GRID_TYPE cannot be null"));

        Decimal lowerPrice = parameterExtractor.extractParam(params, LOWER_PRICE)
                .orElseThrow(() -> new ParameterExtractorException("Parameter LOWER_PRICE cannot be null"));

        Decimal upperPrice = parameterExtractor.extractParam(params, UPPER_PRICE)
                .orElseThrow(() -> new ParameterExtractorException("Parameter UPPER_PRICE cannot be null"));

        if (lowerPrice.greaterOrEqualTo(upperPrice)) {
            throw new ParameterExtractorException("LOWER_PRICE must be less than UPPER_PRICE");
        }

        Integer numberOfGrids = parameterExtractor.extractParam(params, GRIDS)
                .orElseThrow(() -> new ParameterExtractorException("Parameter GRIDS cannot be null"));

        return new GridParameters(type, lowerPrice, upperPrice, numberOfGrids);
    }

    /**
     * Creates grids using the appropriate factory based on grid type.
     *
     * @param gridParameters the validated grid parameters
     * @return list of GridDto objects
     * @throws ParameterExtractorException if grid type is not supported
     */
    private List<GridDto> createGridsFromFactory(GridParameters gridParameters) throws ParameterExtractorException {
        GridFactory gridFactory = Optional.ofNullable(gridFactoryMap.get(gridParameters.gridType()))
                .orElseThrow(() -> new ParameterExtractorException(
                        "Creation of grids with type " + gridParameters.gridType().name() + " is not yet supported"));

        List<Grid> grids = gridFactory.create(
                gridParameters.lowerPrice(),
                gridParameters.upperPrice(),
                gridParameters.numberOfGrids()
        );

        return grids.stream().map(GridFactory::create).toList();
    }

    @Override
    public List<GridDto> generateGrids(TradingStrategy tradingStrategy) throws ParameterExtractorException {
        GridParameters gridParameters = extractGridParameters(tradingStrategy.getParams());
        return createGridsFromFactory(gridParameters);
    }

    @Override
    public List<GridDto> generateGrids(CreateStrategyRequest request) throws ParameterExtractorException {
        GridParameters gridParameters = extractGridParameters(request.getParams());
        return createGridsFromFactory(gridParameters);
    }

    @Override
    public List<GridDto> saveGrids(TradingStrategy tradingStrategy, List<GridDto> grids) {
        List<Grid> gridEntities = grids.stream()
                .map(gridDto -> {
                    Grid grid = GridFactory.create(gridDto);
                    grid.setStrategy(tradingStrategy);
                    return grid;
                })
                .toList();

        Iterable<Grid> savedGridsIterable = gridRepository.saveAll(gridEntities);
        List<Grid> savedGrids = new ArrayList<>();
        savedGridsIterable.forEach(savedGrids::add);
        return savedGrids.stream().map(GridFactory::create).toList();
    }

    @Override
    @Cacheable(value = CacheConfig.GRID_CACHE_NAME, key = "#tradingStrategy.id")
    public List<GridDto> findByStrategy(TradingStrategy tradingStrategy) {
        return gridRepository.findByStrategy(tradingStrategy).stream()
                .map(GridFactory::create).toList();
    }

    @Override
    public Integer deleteByStrategy(TradingStrategy tradingStrategy) {
        return gridRepository.deleteAllByStrategy(tradingStrategy);
    }
}
