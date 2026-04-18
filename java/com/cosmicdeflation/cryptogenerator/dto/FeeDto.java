package com.cosmicdeflation.cryptogenerator.dto;

import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.experimental.SuperBuilder;

@Data
@SuperBuilder
@NoArgsConstructor
public class FeeDto {
    Decimal quantity;
    String asset;
}


