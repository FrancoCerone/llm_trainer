package com.cosmicdeflation.cryptogenerator.dto.request;

import com.cosmicdeflation.cryptogenerator.dto.Exchange;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class UpdateExchangeParamRequest {
    private Exchange exchange;
    private String description;
    private String key;
    private String value;
}
