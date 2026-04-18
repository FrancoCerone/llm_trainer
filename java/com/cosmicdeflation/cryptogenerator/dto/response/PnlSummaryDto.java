package com.cosmicdeflation.cryptogenerator.dto.response;

import com.cosmicdeflation.cryptogenerator.dto.Decimal;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class PnlSummaryDto {
    
    private String pnlAsset;
    private Decimal initialPnlAssetAmount;
    private Decimal finalPnlAssetAmount;
    private Decimal finalPnlAssetFeeAmount;
    private Decimal calculatedPnl;
}