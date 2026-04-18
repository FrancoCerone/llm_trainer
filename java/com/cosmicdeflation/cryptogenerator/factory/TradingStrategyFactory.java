package com.cosmicdeflation.cryptogenerator.factory;

import com.cosmicdeflation.cryptogenerator.dto.*;
import com.cosmicdeflation.cryptogenerator.dto.request.UpdateStrategyRequest;
import com.cosmicdeflation.cryptogenerator.entity.TradingStrategy;
import com.cosmicdeflation.cryptogenerator.entity.TradingStrategy.Status;
import com.cosmicdeflation.cryptogenerator.entity.TradingStrategy.Type;
import com.cosmicdeflation.cryptogenerator.entity.User;
import com.cosmicdeflation.cryptogenerator.enums.IntervalType;
import com.cosmicdeflation.cryptogenerator.utils.DateUtils;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.BeanWrapperImpl;
import org.springframework.util.StringUtils;

import static java.util.Objects.nonNull;


public class TradingStrategyFactory {

    private TradingStrategyFactory() {
    }

    public static TradingStrategy create(TradingStrategy tradingStrategy, UpdateStrategyRequest request) {

        TradingStrategy.Status newStatus = nonNull(request.getStatus()) ?
                TradingStrategy.Status.valueOf(request.getStatus().name()) :
                tradingStrategy.getStatus();

        String newName = StringUtils.hasText(request.getName()) ?
                request.getName() :
                tradingStrategy.getName();

        return tradingStrategy.toBuilder()
                .status(newStatus)
                .name(newName)
                .build();
    }


    public static CreateStrategyRequest convert(TradingStrategy source) {
        CreateStrategyRequest target = new CreateStrategyRequest();
        BeanWrapperImpl wrapper = new BeanWrapperImpl(target);
        try {
            BeanUtils.copyProperties(source, wrapper.getWrappedInstance());
            target.setExchange(Exchange.valueOf(source.getExchange()));
            target.setMarket(Market.valueOf(source.getMarket()));
            target.setType(StrategyType.getType(source.getType()));
        } catch (Exception e) {
            throw new RuntimeException("Check the models, can't convert TradingStrategy to CreateStrategyRequest", e);
        }

        return target;
    }

    public static TradingStrategy create(CreateStrategyRequest request) {
        return TradingStrategy.builder()
                .name(request.getName())
                .type(TradingStrategy.Type.valueOf(request.getType().name()))
                .status(Status.TO_RUN)
                .baseAsset(request.getBaseAsset())
                .baseAssetAmount(request.getBaseAssetAmount())
                .quoteAsset(request.getQuoteAsset())
                .quoteAssetAmount(request.getQuoteAssetAmount())
                .startDate(request.getStartDate() != null ? request.getStartDate() : DateUtils.getUtcNow())
                .endDate(request.getEndDate() != null ? request.getEndDate() : DateUtils.addYears(DateUtils.getUtcNow(), 100))
                .exchange(request.getExchange().name())
                .market(request.getMarket().name())
                .simulation(request.isSimulation())
                .preserveIterationData(request.isPreserveIterationData())
                .takeProfit(request.getTakeProfit())
                .profitAndLossCurrency(request.getProfitAndLossCurrency() != null ? request.getProfitAndLossCurrency() : request.getQuoteAsset())
                .stopLoss(request.getStopLoss())
                .intervalType(request.getIntervalType())
                .params(request.getParams())
                .build();
    }

    public static TradingStrategyDto create(TradingStrategy entity) {
        if (entity == null) return null;

        return TradingStrategyDto.builder()
                .id(entity.getId())
                .userId(entity.getUser().getId())
                .baseAsset(entity.getBaseAsset())
                .baseAssetAmount(entity.getBaseAssetAmount())
                .quoteAsset(entity.getQuoteAsset())
                .profitAndLossCurrency(entity.getProfitAndLossCurrency())
                .quoteAssetAmount(entity.getQuoteAssetAmount())
                .name(entity.getName())
                .type(StrategyType.valueOf(entity.getType().name()))
                .exchange(Exchange.valueOf(entity.getExchange()))
                .intervalType(entity.getIntervalType())
                .simulation(entity.isSimulation())
                .preserveIterationData(entity.isPreserveIterationData())
                .takeProfit(entity.getTakeProfit())
                .stopLoss(entity.getStopLoss())
                .market(Market.valueOf(entity.getMarket()))
                .startDate(entity.getStartDate())
                .endDate(entity.getEndDate())
                .params(entity.getParams())
                .status(StrategyStatus.valueOf(entity.getStatus().name()))
                .createDate(entity.getRowDate())
                .lastUpdate(entity.getLastUpdate())
                .build();
    }

    public static TradingStrategy create(TradingStrategyDto strategyDto) {

        if (strategyDto == null) return null;

        return TradingStrategy.builder()
                .id(strategyDto.getId())
                .user(User.builder().id(strategyDto.getUserId()).build())
                .baseAsset(strategyDto.getBaseAsset())
                .quoteAsset(strategyDto.getQuoteAsset())
                .profitAndLossCurrency(strategyDto.getProfitAndLossCurrency())
                .baseAssetAmount(strategyDto.getBaseAssetAmount())
                .quoteAssetAmount(strategyDto.getQuoteAssetAmount())
                .name(strategyDto.getName())
                .type(Type.valueOf(strategyDto.getType().name()))
                .exchange(strategyDto.getExchange().name())
                .intervalType(IntervalType.valueOf(strategyDto.getIntervalType().name()))
                .simulation(strategyDto.isSimulation())
                .preserveIterationData(strategyDto.isPreserveIterationData())
                .takeProfit(strategyDto.getTakeProfit())
                .stopLoss(strategyDto.getStopLoss())
                .market(strategyDto.getMarket().name())
                .startDate(strategyDto.getStartDate())
                .endDate(strategyDto.getEndDate())
                .params(strategyDto.getParams())
                .status(Status.valueOf(strategyDto.getStatus().name()))
                .build();
    }
}
