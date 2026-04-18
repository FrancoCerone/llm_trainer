package com.cosmicdeflation.cryptogenerator.exception;

import com.cosmicdeflation.cryptogenerator.dto.StrategyDeletionBlockDTO;
import lombok.Getter;

public class StrategyLinkedToSimulationsException extends RuntimeException {

    @Getter
    private final StrategyDeletionBlockDTO deletionBlockDTO;

    public StrategyLinkedToSimulationsException(StrategyDeletionBlockDTO dto) {
        super("Cannot delete strategy with linked simulations.");
        this.deletionBlockDTO = dto;
    }


}
