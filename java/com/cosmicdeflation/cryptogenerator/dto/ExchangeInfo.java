package com.cosmicdeflation.cryptogenerator.dto;

import lombok.Builder;
import lombok.Data;

@Data
@Builder
public class ExchangeInfo {

    Decimal minPrice;
    Decimal maxPrice;
    Decimal priceTickSize;

    Decimal minLotSize;
    Decimal maxLotSize;
    Decimal lotStepSize;

    Decimal minNotional;
    Decimal maxNotional;
}
