package com.cosmicdeflation.cryptogenerator.dto.request;


import com.cosmicdeflation.cryptogenerator.dto.StrategyStatus;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class UpdateStrategyRequest {
    StrategyStatus status;
    String name;
}
