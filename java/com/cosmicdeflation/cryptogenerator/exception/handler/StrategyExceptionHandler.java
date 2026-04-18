package com.cosmicdeflation.cryptogenerator.exception.handler;

import com.cosmicdeflation.cryptogenerator.dto.StrategyDeletionBlockDTO;
import com.cosmicdeflation.cryptogenerator.exception.StrategyLinkedToSimulationsException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

@RestControllerAdvice
public class StrategyExceptionHandler {

    @ExceptionHandler(StrategyLinkedToSimulationsException.class)
    public ResponseEntity<StrategyDeletionBlockDTO> handleStrategyLinkedToSimulationsException(
            StrategyLinkedToSimulationsException ex) {
        return ResponseEntity.status(HttpStatus.CONFLICT).body(ex.getDeletionBlockDTO());
    }
}
