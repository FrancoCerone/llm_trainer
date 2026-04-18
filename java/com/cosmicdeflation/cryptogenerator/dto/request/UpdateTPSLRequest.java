package com.cosmicdeflation.cryptogenerator.dto.request;

import com.cosmicdeflation.cryptogenerator.dto.Decimal;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;


@Data
@Builder(toBuilder = true)
@AllArgsConstructor
@NoArgsConstructor
public class UpdateTPSLRequest {
    private Decimal takeProfitPrice;
    private Decimal stopLossPrice;

}
