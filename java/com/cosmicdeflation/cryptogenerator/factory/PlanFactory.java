package com.cosmicdeflation.cryptogenerator.factory;

import com.cosmicdeflation.cryptogenerator.dto.PlanDto;
import com.cosmicdeflation.cryptogenerator.entity.Plan;

public class PlanFactory {

    private PlanFactory() {}

    public static PlanDto create(Plan entity) {
        return PlanDto.builder()
                .id(entity.getId())
                .name(entity.getName())
                .description(entity.getDescription())
                .price(entity.getPrice())
                .durationDays(entity.getDurationDays())
                .limits(entity.getLimits())
                .rowDate(entity.getRowDate())
                .lastUpdate(entity.getLastUpdate())
                .build();
    }
}
