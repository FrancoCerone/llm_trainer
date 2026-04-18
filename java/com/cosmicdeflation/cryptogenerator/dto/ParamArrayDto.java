package com.cosmicdeflation.cryptogenerator.dto;

import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.experimental.SuperBuilder;

@Data
@NoArgsConstructor
@SuperBuilder
public class ParamArrayDto {

    String name;
    String elements[];
    boolean isGenericParam;

}
