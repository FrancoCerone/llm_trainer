package com.cosmicdeflation.cryptogenerator.factory;

import com.cosmicdeflation.cryptogenerator.dto.SubscriptionDto;
import com.cosmicdeflation.cryptogenerator.entity.Subscription;

public class SubscriptionFactory {

    private SubscriptionFactory() {}

    public static SubscriptionDto create(Subscription entity) {
        return SubscriptionDto.builder()
                .id(entity.getId())
                .userId(entity.getUser().getId())
                .planId(entity.getPlan().getId())
                .planName(entity.getPlan().getName())
                .startDate(entity.getStartDate())
                .endDate(entity.getEndDate())
                .status(entity.getStatus())
                .rowDate(entity.getRowDate())
                .lastUpdate(entity.getLastUpdate())
                .build();
    }
}
