package com.cosmicdeflation.cryptogenerator.strategy.ema;

import com.cosmicdeflation.cryptogenerator.entity.StrategyIteration;
import com.cosmicdeflation.cryptogenerator.entity.StrategyIterationLog;
import com.cosmicdeflation.cryptogenerator.exception.IterationException;
import lombok.extern.log4j.Log4j2;
import org.springframework.stereotype.Service;

import java.util.Arrays;

@Service
@Log4j2
public class EmaLoggingService {

    /**
     * Aggiunge log in caso di candlestick non trovata.
     */
    public void addLogForCandleStickNotFound(StrategyIteration iteration) {
        iteration.getStrategyIterationLogList().get(0)
                .setOperationDone(StrategyIterationLog.OperationDone.NOTHING);
        appendLogMessage(iteration,
                "Candlestick NOT_FOUND for date: " + iteration.getTimeOfIteration());
    }

    /**
     * Aggiunge log di errore sulla strategia.
     */
    public void addStrategyErrorLog(StrategyIteration iteration, IterationException e) {
        StrategyIterationLog strategyIterationLog = new StrategyIterationLog();
        String logMessage = e.getMessage() + "," + Arrays.toString(e.getStackTrace());
        strategyIterationLog.setLogMessage(logMessage);

        log.error(e.getMessage(), e);

        if (iteration.getStrategyIterationLogList() == null
                || iteration.getStrategyIterationLogList().isEmpty()) {
            iteration.getStrategyIterationLogList().add(strategyIterationLog);
        } else {
            iteration.getStrategyIterationLogList().get(0).setLogMessage(logMessage);
        }
        iteration.setStatus(StrategyIteration.IterationStatus.IN_ERROR);
    }

    /**
     * Appende un messaggio di log al primo StrategyIterationLog disponibile.
     */
    public void appendLogMessage(StrategyIteration iteration, String message) {
        if (iteration.getStrategyIterationLogList() == null
                || iteration.getStrategyIterationLogList().isEmpty()) {
            // Se manca la lista, la creiamo
            StrategyIterationLog logEntry = new StrategyIterationLog();
            logEntry.setLogMessage(message);
            iteration.getStrategyIterationLogList().add(logEntry);
        } else {
            StrategyIterationLog currentLog = iteration.getStrategyIterationLogList().get(0);
            String existingMessage = currentLog.getLogMessage();
            if (existingMessage == null || existingMessage.isEmpty()) {
                currentLog.setLogMessage(message);
            } else {
                currentLog.setLogMessage(existingMessage + ", " + message);
            }
        }
    }
}


