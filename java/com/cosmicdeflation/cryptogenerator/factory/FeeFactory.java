package com.cosmicdeflation.cryptogenerator.factory;

import com.binance.api.client.domain.account.Trade;
import com.cosmicdeflation.cryptogenerator.dto.Decimal;
import com.cosmicdeflation.cryptogenerator.dto.FeeDto;
import com.cosmicdeflation.cryptogenerator.entity.Order;
import com.huobi.api.response.trade.SwapOrderInfoResponse;

import java.util.List;

import static java.util.Objects.nonNull;

public class FeeFactory {

    private FeeFactory() {
    }

    public static FeeDto create(List<Trade> trades) {

        FeeDto fee = FeeDto.builder()
                .quantity(null)
                .asset(null)
                .build();
        if (nonNull(trades) && !trades.isEmpty()) {
            List<Decimal> feeQuantities = trades.stream().map(Trade::getCommission)
                    .map(Decimal::valueOf)
                    .toList();
            Decimal feeQuantity = feeQuantities.stream().reduce(Decimal.ZERO, Decimal::add);
            String feeAsset = trades.stream().distinct().findFirst().get().getCommissionAsset();

            fee.setQuantity(feeQuantity);
            fee.setAsset(feeAsset);
        }
        return fee;
    }

    public static FeeDto create(SwapOrderInfoResponse swapOrderInfoResponse) {
        FeeDto fee = FeeDto.builder()
                .quantity(null)
                .asset(null)
                .build();
        if (nonNull(swapOrderInfoResponse)
                && nonNull(swapOrderInfoResponse.getData())
                && !swapOrderInfoResponse.getData().isEmpty()
        ) {
            SwapOrderInfoResponse.DataBean dataBean = swapOrderInfoResponse.getData().get(0);
            Decimal feeValue = Decimal.valueOf(dataBean.getFee());
            fee.setQuantity(feeValue.compareTo(Decimal.ZERO) < 0
                    ? feeValue.negate()
                    : feeValue);
            fee.setAsset(dataBean.getFeeAsset());
        }
        return fee;
    }

    public static FeeDto create(Order entity) {
        Decimal quantity = entity.getFee();
        return FeeDto.builder()
                .quantity(quantity)
                .asset(entity.getFeeAsset())
                .build();
    }
}
