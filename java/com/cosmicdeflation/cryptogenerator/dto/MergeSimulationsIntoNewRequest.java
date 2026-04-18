package com.cosmicdeflation.cryptogenerator.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder(toBuilder = true)
public class MergeSimulationsIntoNewRequest {
    private String simulationName;
    private List<Integer> sourceSimulationIds;
    // Getter e Setter
}
