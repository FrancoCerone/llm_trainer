package com.cosmicdeflation.cryptogenerator.dto.response;

import com.cosmicdeflation.cryptogenerator.dto.Decimal;
import com.cosmicdeflation.cryptogenerator.dto.IterationProfitAndLossDto;
import lombok.Builder;
import lombok.Data;

import java.util.List;

@Builder
@Data
public class ProfitAndLossDto {
    Decimal initialBaseAssetAmount;
    String baseAsset;
    Decimal initialQuoteAssetAmount;
    String quoteAsset;
    Decimal initialPnlAssetAmount;
    String pnlAsset;
    List<IterationProfitAndLossDto> iterations;
}
