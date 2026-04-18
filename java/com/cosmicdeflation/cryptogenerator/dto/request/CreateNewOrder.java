package com.cosmicdeflation.cryptogenerator.dto.request;

import com.cosmicdeflation.cryptogenerator.dto.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder(toBuilder = true)
@AllArgsConstructor
@NoArgsConstructor
public class CreateNewOrder {

    /*
     * Binance: https://github.com/binance/binance-spot-api-docs/blob/master/rest-api.md#new-order--trade
     * @TODO chiaramente quando andremo a implementare altri exchange dovremmo fare in modo che questo
     * dto vada bene per tutti. Mi immagino che per alcuni exchange andrà integrato con altri valori
     */
    Exchange exchange;
    String baseAsset;
    String quoteAsset;
    OrderSide orderSide;
    PositionSide positionSide;
    OrderType type;
    @Builder.Default
    int leverRate = 1;
    Decimal quantity;
    Decimal quoteOrderQuantity;
    Decimal price;
    boolean simulation;
    Market market;
}
