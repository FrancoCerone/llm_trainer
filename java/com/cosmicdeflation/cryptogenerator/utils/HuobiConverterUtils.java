package com.cosmicdeflation.cryptogenerator.utils;

import com.cosmicdeflation.cryptogenerator.dto.*;
import com.cosmicdeflation.cryptogenerator.dto.request.CreateNewOrder;
import com.cosmicdeflation.cryptogenerator.enums.IntervalType;
import com.huobi.api.enums.DirectionEnum;
import com.huobi.api.enums.OffsetEnum;
import com.huobi.api.response.trade.SwapOrderInfoResponse;
import org.springframework.stereotype.Component;

import java.util.EnumMap;
import java.util.HashMap;
import java.util.Map;

@Component
public class HuobiConverterUtils {


    public static final Decimal USDTM_CONTRACT_FACE_VALUE = Decimal.valueOf(0.001);

    public static Decimal convertUsdtAmountToBaseAmoutnQuantity(Decimal amount, Decimal closePrice) {
        Decimal[] numberOfContractsAndRemainder = amount.divideAndRemainder((closePrice.multiply(USDTM_CONTRACT_FACE_VALUE)));
        Decimal numberOfContracts = numberOfContractsAndRemainder[0];

        Decimal baseAmountQuantity = numberOfContracts.multiply(USDTM_CONTRACT_FACE_VALUE);
        return baseAmountQuantity;
    }


    public static String getBaseAsset(SwapOrderInfoResponse swapOrderInfoResponse) {
        return swapOrderInfoResponse.getData().get(0).getContractCode().split("-")[0];
    }

    public static String getQuoteAsset(SwapOrderInfoResponse swapOrderInfoResponse) {
        return swapOrderInfoResponse.getData().get(0).getContractCode().split("-")[1];
    }

    public static PositionSide getPositionSide(SwapOrderInfoResponse swapOrderInfoResponse) {
        // Position
        /**
         * Tabella delle operazioni disponibili:
         *
         * Operazione         | Direction   | Offset
         * ------------------------------------------
         * Open Long          | buy         | open
         * Close Long         | sell        | close
         * Open Short         | sell        | open
         * Close Short        | buy         | close
         */
        String direction = swapOrderInfoResponse.getData().get(0).getDirection();
        String offset = swapOrderInfoResponse.getData().get(0).getOffset();
        if (direction.equals("buy") && offset.equals("open")) {
            return PositionSide.LONG;
        }
        if (direction.equals("sell") && offset.equals("close")) {
            return PositionSide.LONG;
        }
        if (direction.equals("sell") && offset.equals("open")) {
            return PositionSide.SHORT;
        }
        if (direction.equals("buy") && offset.equals("close")) {
            return PositionSide.SHORT;
        }
        throw new IllegalArgumentException("For direction: " + direction + " and offset:" + offset + " can't understand direction!");
    }

    public static OrderSide getSide(SwapOrderInfoResponse swapOrderInfoResponse) {
        // Position
        /**
         * Tabella delle operazioni disponibili:
         *
         * Operazione         | Direction   | Offset
         * ------------------------------------------
         * Open Long    [Buy] | buy         | open
         * Close Long   [Sell]| sell        | close
         * Open Short   [Buy] | sell        | open
         * Close Short [Sell] | buy         | close
         */
        String direction = swapOrderInfoResponse.getData().get(0).getDirection();
        String offset = swapOrderInfoResponse.getData().get(0).getOffset();
        if (direction.equals("buy") && offset.equals("open")) {
            return OrderSide.BUY;
        }
        if (direction.equals("sell") && offset.equals("close")) {
            return OrderSide.SELL;
        }
        if (direction.equals("sell") && offset.equals("open")) {
            return OrderSide.BUY;
        }
        if (direction.equals("buy") && offset.equals("close")) {
            return OrderSide.SELL;
        }
        throw new IllegalArgumentException("For direction: " + direction + " and offset:" + offset + " can't understand OrderSide!");
    }


    public static OffsetEnum getOffset(CreateNewOrder request) {
        OrderSide orderSide = request.getOrderSide();
        if (OrderSide.BUY.equals(orderSide)) {
            return OffsetEnum.OPEN;
        } else if (OrderSide.SELL.equals(orderSide)) {
            return OffsetEnum.CLOSE;
        } else {
            throw new IllegalArgumentException("Invalid order orderSide: " + orderSide);
        }
    }

    public static OrderStatus getFromHuobiStatusCode(SwapOrderInfoResponse swapOrderInfoResponse) {
        SwapOrderInfoResponse.DataBean dataBean = swapOrderInfoResponse.getData().get(0);

        // prima controlliamo se è stato liquidato
        String liquidationType = dataBean.getLiquidationType();
        // 0: Non-liquidated
        // 1: Long and short netting
        // 2: Partial liquidated,
        // 3: Full liquidated
        Map<Integer, OrderStatus> orderLiquidationMap = new HashMap<>();
        orderLiquidationMap.put(3, OrderStatus.LIQUIDATED);
        orderLiquidationMap.put(4, OrderStatus.PARTIALLY_LIQUIDATED);

        if (orderLiquidationMap.get(liquidationType) != null) {
            orderLiquidationMap.get(liquidationType);
        }

        Integer status = dataBean.getStatus();
        // 1. Ready to submit the orders;
        // 2. Ready to submit the orders;
        // 3. Have sumbmitted the orders;
        // 4. Orders partially matched;
        // 5. Orders cancelled with partially matched;
        // 6. Orders fully matched;
        // 7. Orders cancelled;
        // 11. Orders cancelling.
        Map<Integer, OrderStatus> orderStatusMap = new HashMap<>();
        orderStatusMap.put(3, OrderStatus.NEW);
        orderStatusMap.put(4, OrderStatus.PARTIALLY_FILLED);
        orderStatusMap.put(5, OrderStatus.PARTIALLY_CANCELED);
        orderStatusMap.put(6, OrderStatus.FILLED);
        orderStatusMap.put(7, OrderStatus.CANCELED);
        orderStatusMap.put(11, OrderStatus.PENDING_CANCEL);


        if (status.equals(1) || status.equals(2)) {
            throw new IllegalArgumentException("non so quando capita questa cosa!, quindi ci metto un eccezione!!! Invalid order status: " + status);
        }

        if (!orderStatusMap.containsKey(status)) {
            throw new IllegalArgumentException("Invalid order status: " + status);
        }

        return orderStatusMap.get(status);
    }

    public static String getContractCode(CreateNewOrder request) {
        return getContractCode(request.getBaseAsset(), request.getQuoteAsset());
    }


    public static String getContractCode(String baseAsset, String quoteAsset) {
        return baseAsset + "-" + quoteAsset;
    }

    public static DirectionEnum getDirection(CreateNewOrder request) {
//        /aggiungi anche la condizione della Position Side
        if (OrderSide.BUY == request.getOrderSide() && PositionSide.LONG == request.getPositionSide()) {
            return DirectionEnum.BUY;
        } else if (OrderSide.SELL.equals(request.getOrderSide()) && PositionSide.LONG.equals(request.getPositionSide())) {
            return DirectionEnum.SELL;
        }
        if (OrderSide.BUY.equals(request.getOrderSide()) && PositionSide.SHORT.equals(request.getPositionSide())) {
            return DirectionEnum.SELL;
        }
        if (OrderSide.SELL.equals(request.getOrderSide()) && PositionSide.SHORT.equals(request.getPositionSide())) {
            return DirectionEnum.BUY;
        }
        throw new IllegalArgumentException("We accept only LONG or SHORT position side!");
    }


    public static Long getVolume(CreateNewOrder request) {
        return (request.getQuantity().multiply(Decimal.valueOf(request.getLeverRate())))
                .divide(USDTM_CONTRACT_FACE_VALUE).longValue();
    }

    public static String convertFromIntervalType(IntervalType interval) {
        // possibles values for Huobi Exchange:
        // 1min, 5min, 15min, 30min, 60min,4hour,1day,1week,1mon

        Map<IntervalType, String> huobiIntervalTypes = new EnumMap<>(IntervalType.class);
        huobiIntervalTypes.put(IntervalType.ONE_MINUTE, "1min");
        //IntervalType.THREE_MINUTES --> eccezione
        huobiIntervalTypes.put(IntervalType.FIVE_MINUTES, "5min");
        huobiIntervalTypes.put(IntervalType.FIFTEEN_MINUTES, "15min");
        huobiIntervalTypes.put(IntervalType.HALF_HOURLY, "30min");
        huobiIntervalTypes.put(IntervalType.HOURLY, "60min");
        //IntervalType.TWO_HOURLY --> eccezione
        huobiIntervalTypes.put(IntervalType.FOUR_HOURLY, "4hour");
        //IntervalType.SIX_HOURLY --> eccezione
        //IntervalType.EIGHT_HOURLY --> eccezione
        huobiIntervalTypes.put(IntervalType.DAILY, "1day");
        //IntervalType.THREE_DAILY --> eccezione
        huobiIntervalTypes.put(IntervalType.WEEKLY, "1week");
        huobiIntervalTypes.put(IntervalType.MONTHLY, "1mon");

        if (!huobiIntervalTypes.containsKey(interval)) {
            throw new RuntimeException(String.format("Interval type for %s is not implemented for %s", interval, Exchange.HUOBI));
        }

        return huobiIntervalTypes.get(interval);
    }

    public static String mapDirectionForTPSL(PositionSide positionSide) {
        switch (positionSide) {
            case LONG:
                return "sell";
            case SHORT:
                return "buy";
            default:
                throw new IllegalArgumentException("Unsupported position side");
        }
    }


}
