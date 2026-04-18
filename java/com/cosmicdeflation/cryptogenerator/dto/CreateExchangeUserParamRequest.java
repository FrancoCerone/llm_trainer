package com.cosmicdeflation.cryptogenerator.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class CreateExchangeUserParamRequest {
    Exchange exchange;
    String description;
    String key;
    String value;
}
