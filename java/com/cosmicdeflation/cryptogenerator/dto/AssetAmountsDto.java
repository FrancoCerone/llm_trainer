package com.cosmicdeflation.cryptogenerator.dto;

import lombok.Builder;
import lombok.Data;

@Builder
@Data
public class AssetAmountsDto {

    private Decimal boughtBaseAmount;
    private Decimal boughtQuoteAmount;
    private Decimal soldBaseAmount;
    private Decimal soldQuoteAmount;

}
