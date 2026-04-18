package com.cosmicdeflation.cryptogenerator.factory;

import com.cosmicdeflation.cryptogenerator.dto.*;
import com.cosmicdeflation.cryptogenerator.dto.request.SymbolDto;
import com.cosmicdeflation.cryptogenerator.dto.response.ProfitAndLossDto;
import com.cosmicdeflation.cryptogenerator.entity.IterationProfitAndLoss;
import com.cosmicdeflation.cryptogenerator.entity.TradingStrategy;
import com.cosmicdeflation.cryptogenerator.exception.AssetConverterException;
import com.cosmicdeflation.cryptogenerator.utils.AssetConverterUtils;
import lombok.extern.log4j.Log4j2;

import java.util.Date;
import java.util.List;
import java.util.Optional;
import java.util.function.Predicate;

import static com.cosmicdeflation.cryptogenerator.dto.OrderDto.*;

@Log4j2
public class ProfitAndLossFactory {

    private ProfitAndLossFactory() {
    }

    public static IterationProfitAndLossDto create(
            IterationProfitAndLossDto previousIterationProfitAndLossDto,
            Date iterationDate,
            List<OrderDto> iterationOrders,
            List<TradeDto> tradesForClosingOrders,
            List<CandleStickDto> candleSticks,
            SymbolDto strategySymbol,
            String pnlAsset
    ) throws AssetConverterException {

        AssetAmountsDto usdtmAssetLongAmount = getUsdAssetAmountDtoForLong(iterationOrders, isUsdtM);
        AssetAmountsDto usdtmAssetShortAmount = getUsdAssetAMountDtoForShort(iterationOrders, isUsdtM, tradesForClosingOrders);

        AssetAmountsDto spotAssetAmount = getSpotAmountDto(iterationOrders);

        Decimal baseAssetAmount = previousIterationProfitAndLossDto.getBaseAssetAmount()
                .add(spotAssetAmount.getBoughtBaseAmount())
                .subtract(spotAssetAmount.getSoldBaseAmount())
                .subtract(usdtmAssetLongAmount.getSoldBaseAmount())
                .add(usdtmAssetLongAmount.getBoughtBaseAmount())
                .add(usdtmAssetShortAmount.getBoughtBaseAmount())// negativo
                .add(usdtmAssetShortAmount.getSoldBaseAmount());// positivo

        Decimal quoteAssetAmount = previousIterationProfitAndLossDto.getQuoteAssetAmount()
                .subtract(spotAssetAmount.getBoughtQuoteAmount())
                .add(spotAssetAmount.getSoldQuoteAmount())
                .subtract(usdtmAssetLongAmount.getBoughtQuoteAmount())
                .add(usdtmAssetLongAmount.getSoldQuoteAmount())
                .add(usdtmAssetShortAmount.getBoughtQuoteAmount()) // positivo
                .add(usdtmAssetShortAmount.getSoldQuoteAmount());  // negativo

        /*
        per calcolare le baseAssetFee si deve sommare le fee di tutti gli ordini BUY eseguiti
        per calcolare le quoteAssetFee si deve sommare le fee di tutti gli ordini SELL eseguiti
         */
        Decimal paidBaseFeeAmount = iterationOrders.stream()
                //.filter(isExecuted.and(isBuyOrder))
                .filter(isProfitAndLossReady)
                .filter(orderDto -> orderDto.getFeeAsset().equals(orderDto.getBaseAsset()))
                .map(OrderDto::getFeeQuantity)
                .reduce(Decimal.ZERO, Decimal::add);
        Decimal baseFeeAmount = previousIterationProfitAndLossDto.getBaseFeeAmount().add(paidBaseFeeAmount);

        Decimal paidQuoteFeeAmount = iterationOrders.stream()
                //.filter(isExecuted.and(isSellOrder))
                .filter(isProfitAndLossReady)
                .filter(orderDto -> orderDto.getFeeAsset().equals(orderDto.getQuoteAsset()))
                .map(OrderDto::getFeeQuantity)
                .reduce(Decimal.ZERO, Decimal::add);
        Decimal quoteFeeAmount = previousIterationProfitAndLossDto.getQuoteFeeAmount().add(paidQuoteFeeAmount);
        Decimal iterationBaseAssetAmountConvertedToPnlAsset = AssetConverterUtils.convert(iterationOrders, candleSticks, iterationDate, baseAssetAmount, strategySymbol.getBaseAsset(), pnlAsset);
        Decimal iterationQuoteAssetAmountConvertedToPnlAsset = AssetConverterUtils.convert(iterationOrders, candleSticks, iterationDate, quoteAssetAmount, strategySymbol.getQuoteAsset(), pnlAsset);
        Decimal pnlAssetAmount = iterationBaseAssetAmountConvertedToPnlAsset.add(iterationQuoteAssetAmountConvertedToPnlAsset);

        Decimal iterationBaseFeeAmountConvertedToPnlAsset = AssetConverterUtils.convert(iterationOrders, candleSticks, iterationDate, baseFeeAmount, strategySymbol.getBaseAsset(), pnlAsset);
        Decimal iterationQuoteFeeAmountConvertedToPnlAsset = AssetConverterUtils.convert(iterationOrders, candleSticks, iterationDate, quoteFeeAmount, strategySymbol.getQuoteAsset(), pnlAsset);
        Decimal pnlAssetFeeAmount = iterationBaseFeeAmountConvertedToPnlAsset.add(iterationQuoteFeeAmountConvertedToPnlAsset);

        return IterationProfitAndLossDto.builder()
                .baseAssetAmount(baseAssetAmount)
                .quoteAssetAmount(quoteAssetAmount)
                .baseFeeAmount(baseFeeAmount)
                .quoteFeeAmount(quoteFeeAmount)
                .pnlAssetAmount(pnlAssetAmount)
                .pnlAssetFeeAmount(pnlAssetFeeAmount)
                .iterationDate(iterationDate)
                .build();

    }

    private static AssetAmountsDto getSpotAmountDto(List<OrderDto> iterationOrders) {

            /*
        per calcolare il baseAssetAmount devo prendere il valore iniziale di initialBaseAssetAmount
        e sommare il valore executed quantity di tutti gli ordini BUY eseguiti
        e sottrarre  il valore executed quantity di tutti gli ordini di SELL eseguiti

        per calcolare invece il quoteAssetAmount devo prendere il valore iniziale di initialQuoteAssetAmount
        e sottrarre il valore di (executed quantity * price) di tutti gli ordini BUY eseguiti
        e sommare il valore di (executed quantity * price) di tutti gli ordini SELL eseguiti
         */
        Decimal spotBoughtBaseAssetAmount = iterationOrders.stream()
                .filter(isProfitAndLossReady.and(isBuyOrder).and(isSpot).and(isPositionSideNull.or(isLong)))
                .map(OrderDto::getExecutedQuantity)
                .reduce(Decimal.ZERO, Decimal::add);

        Decimal spotSoldBaseAssetAmount = iterationOrders.stream()
                .filter(isProfitAndLossReady.and(isSellOrder).and(isSpot).and(isPositionSideNull.or(isLong)))
                .map(OrderDto::getExecutedQuantity)
                .reduce(Decimal.ZERO, Decimal::add);

        Decimal spotBoughtQuoteAssetAmount = iterationOrders.stream()
                .filter(isProfitAndLossReady.and(isBuyOrder).and(isSpot).and(isPositionSideNull.or(isLong)))
                .map(order -> order.getExecutedQuantity().multiply(order.getPrice()))
                .reduce(Decimal.ZERO, Decimal::add);

        Decimal spotSoldQuoteAssetAmount = iterationOrders.stream()
                .filter(isProfitAndLossReady.and(isSellOrder).and(isSpot).and(isPositionSideNull.or(isLong)))
                .map(order -> order.getExecutedQuantity().multiply(order.getPrice()))
                .reduce(Decimal.ZERO, Decimal::add);

        return AssetAmountsDto.builder()
                .boughtBaseAmount(spotBoughtBaseAssetAmount)
                .soldBaseAmount(spotSoldBaseAssetAmount)
                .boughtQuoteAmount(spotBoughtQuoteAssetAmount)
                .soldQuoteAmount(spotSoldQuoteAssetAmount)
                .build();
    }

    private static AssetAmountsDto getUsdAssetAmountDtoForLong(List<OrderDto> iterationOrders,
                                                               Predicate<OrderDto> isRightMarket) {
        return getUsdAssetAmountDto(iterationOrders, isRightMarket, isLong);
    }

    private static Decimal getMultiplier(OrderDto order, List<TradeDto> tradesForClosingOrders) {

        Optional<TradeDto> tradeOpt = tradesForClosingOrders.stream().filter(t -> t.getCloseOrder().getId().equals(order.getId())).findFirst();

        if (tradeOpt.isPresent()) {
            TradeDto tradeDto = tradeOpt.get();
            OrderDto openOrder = tradeDto.getOpenOrder();
            OrderDto closeOrder = tradeDto.getCloseOrder();
            Decimal openPrice = openOrder.getPrice();
            Decimal closePrice = closeOrder.getPrice();
            if (openPrice.lessThan(closePrice)) {
                // stiamo perdendo allora vale cosi deve diventare
                return closePrice;
            } else {
                // stiamo vincendo
                return closePrice;
            }
        }
        throw new IllegalArgumentException("for closing Order: " + order.toString() + " Trade not found!");
    }

    private static AssetAmountsDto getUsdAssetAMountDtoForShort(List<OrderDto> iterationOrders,
                                                                Predicate<OrderDto> isRightMarket, List<TradeDto> tradesForClosingOrders) {
        Decimal usdtmBoughtBaseAmount = iterationOrders.stream()
                .filter(isProfitAndLossReady.and(isBuyOrder).and(isRightMarket).and(isShort))
                .map(OrderDto::getExecutedQuantity)
                .reduce(Decimal.ZERO, Decimal::subtract);

        Decimal usdtmBoughtQuoteAmount = iterationOrders.stream()
                .filter(isProfitAndLossReady.and(isBuyOrder).and(isRightMarket).and(isShort))
                .map(order -> order.getExecutedQuantity().multiply(order.getPrice()))
                .reduce(Decimal.ZERO, Decimal::add);

        Decimal usdtmSellBaseAmount = iterationOrders.stream()
                .filter(isProfitAndLossReady.and(isSellOrder).and(isRightMarket).and(isShort))
                .map(OrderDto::getExecutedQuantity)
                .reduce(Decimal.ZERO, Decimal::add);

        Decimal usdtmSellQuoteAmount = iterationOrders.stream()
                .filter(isProfitAndLossReady.and(isSellOrder).and(isRightMarket).and(isShort))
                .map(order -> order.getExecutedQuantity().multiply(getMultiplier(order, tradesForClosingOrders)))
                .reduce(Decimal.ZERO, Decimal::subtract);

        return AssetAmountsDto.builder()
                .boughtBaseAmount(usdtmBoughtBaseAmount)
                .boughtQuoteAmount(usdtmBoughtQuoteAmount)
                .soldBaseAmount(usdtmSellBaseAmount)
                .soldQuoteAmount(usdtmSellQuoteAmount)
                .build();
    }

    private static AssetAmountsDto getUsdAssetAmountDto(List<OrderDto> iterationOrders,
                                                        Predicate<OrderDto> isRightMarket, Predicate<OrderDto> isRightPositionSide) {

        Decimal usdtmLongBoughtBaseAmount = iterationOrders.stream()
                .filter(isProfitAndLossReady.and(isBuyOrder).and(isRightMarket).and(isRightPositionSide))
                .map(OrderDto::getExecutedQuantity)
                .reduce(Decimal.ZERO, Decimal::add);

        Decimal usdtmLongBoughtQuoteAmount = iterationOrders.stream()
                .filter(isProfitAndLossReady.and(isBuyOrder).and(isRightMarket).and(isRightPositionSide))
                .map(order -> order.getExecutedQuantity().multiply(order.getPrice()))
                .reduce(Decimal.ZERO, Decimal::add);

        Decimal usdtmLongSellBaseAmount = iterationOrders.stream()
                .filter(isProfitAndLossReady.and(isSellOrder).and(isRightMarket).and(isRightPositionSide))
                .map(OrderDto::getExecutedQuantity)
                .reduce(Decimal.ZERO, Decimal::add);

        Decimal usdtmLongSellQuoteAmount = iterationOrders.stream()
                .filter(isProfitAndLossReady.and(isSellOrder).and(isRightMarket).and(isRightPositionSide))
                .map(order -> order.getExecutedQuantity().multiply(order.getPrice()))
                .reduce(Decimal.ZERO, Decimal::add);

        return AssetAmountsDto.builder()
                .boughtBaseAmount(usdtmLongBoughtBaseAmount)
                .boughtQuoteAmount(usdtmLongBoughtQuoteAmount)
                .soldBaseAmount(usdtmLongSellBaseAmount)
                .soldQuoteAmount(usdtmLongSellQuoteAmount)
                .build();
    }

    public static IterationProfitAndLoss convert(IterationProfitAndLossDto pnl, TradingStrategy tradingStrategy) {
        return IterationProfitAndLoss.builder()
                .tradingStrategy(tradingStrategy)
                .baseAssetAmount(pnl.getBaseAssetAmount())
                .iterationDate(pnl.getIterationDate())
                .baseFeeAmount(pnl.getBaseFeeAmount())
                .pnlAssetAmount(pnl.getPnlAssetAmount())
                .quoteFeeAmount(pnl.getQuoteFeeAmount())
                .pnlAssetFeeAmount(pnl.getPnlAssetFeeAmount())
                .quoteAssetAmount(pnl.getQuoteAssetAmount())
                .baseAssetAmount(pnl.getBaseAssetAmount())
                .build();

    }

    public static ProfitAndLossDto create(List<IterationProfitAndLoss> iterationProfitAndLossList, TradingStrategy tradingStrategy) {
        return ProfitAndLossDto.builder()
                .initialBaseAssetAmount(tradingStrategy.getBaseAssetAmount())
                .baseAsset(tradingStrategy.getBaseAsset())

                .initialQuoteAssetAmount(tradingStrategy.getQuoteAssetAmount())
                .quoteAsset(tradingStrategy.getQuoteAsset())

                .initialPnlAssetAmount(Decimal.ZERO)
                .pnlAsset(tradingStrategy.getProfitAndLossCurrency())

                .iterations(ProfitAndLossFactory.create(iterationProfitAndLossList))
                .build();
    }

    public static List<IterationProfitAndLossDto> create(List<IterationProfitAndLoss> iterationProfitAndLossList) {
        return iterationProfitAndLossList.stream()
                .map(pnl -> ProfitAndLossFactory.create(pnl))
                .toList();
    }

    public static IterationProfitAndLossDto create(IterationProfitAndLoss pnl) {
        return IterationProfitAndLossDto.builder()
                .baseAssetAmount(pnl.getBaseAssetAmount())
                .baseFeeAmount(pnl.getBaseFeeAmount())
                .quoteAssetAmount(pnl.getQuoteAssetAmount())
                .quoteFeeAmount(pnl.getQuoteFeeAmount())
                .pnlAssetAmount(pnl.getPnlAssetAmount())
                .pnlAssetFeeAmount(pnl.getPnlAssetFeeAmount())
                .iterationDate(pnl.getIterationDate())
                .build();
    }


}
