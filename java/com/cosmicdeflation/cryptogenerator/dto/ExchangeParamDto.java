package com.cosmicdeflation.cryptogenerator.dto;

import lombok.Builder;
import lombok.Data;

@Data
@Builder
public class ExchangeParamDto {
    Integer id;
    Integer userId;
    Exchange exchange;
    String description;
    String key;
    String value;
}
