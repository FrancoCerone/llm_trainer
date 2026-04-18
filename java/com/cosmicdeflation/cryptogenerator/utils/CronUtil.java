package com.cosmicdeflation.cryptogenerator.utils;

import com.cosmicdeflation.cryptogenerator.entity.TradingStrategy;
import com.cronutils.model.Cron;
import com.cronutils.model.CronType;
import com.cronutils.model.definition.CronDefinitionBuilder;
import com.cronutils.model.time.ExecutionTime;
import com.cronutils.parser.CronParser;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.time.ZoneId;
import java.time.ZonedDateTime;
import java.util.Date;
import java.util.Optional;

@Slf4j
@Component
public class CronUtil {


    public boolean isDateMatchingCron(Optional<String> cronExpressionOpt, Date date) {
        if (cronExpressionOpt.isPresent()) {
            CronParser parser = new CronParser(CronDefinitionBuilder.instanceDefinitionFor(CronType.SPRING));
            Cron cron = parser.parse(cronExpressionOpt.get());

            return checkDateWithCron(cron, date);
        } else {
            return true;
        }
    }

    /**
     * Checks if two times are in the same cron window.
     * This method can be used both for checking if an order already exists in a window
     * and for counting unique cron windows.
     *
     * @param windowInTime      The current time to check
     * @param timeToTest        The previous time to compare with
     * @param tradingStrategy   The trading strategy containing interval information
     * @param cronExpressionOpt Optional cron expression defining the window
     * @return true if both times are in the same cron window
     */
    public boolean isTimeInSameCronWindow(Date windowInTime, Date timeToTest, TradingStrategy tradingStrategy, Optional<String> cronExpressionOpt) {
        Date windowStartTime = findWindowStartTime(windowInTime, tradingStrategy, cronExpressionOpt);
        return timeToTest.compareTo(windowStartTime) >= 0;
    }

    private boolean checkDateWithCron(Cron cron, Date date) {
        ExecutionTime executionTime = ExecutionTime.forCron(cron);
        ZonedDateTime zonedDateTime = date.toInstant().atZone(ZoneId.of(DateUtils.UTC_ZONE));
        return executionTime.isMatch(zonedDateTime);
    }


    private Date findWindowStartTime(Date currentTime, TradingStrategy strategy, Optional<String> cronExpressionOpt) {
        // Partiamo dal tempo corrente
        Date candidateStartTime = currentTime;

        if (cronExpressionOpt.isPresent()) {
            // Finché siamo all'interno della finestra cron e dopo la data di inizio della strategia,
            // torniamo indietro di un intervallo
            while (isTimeInCronWindow(candidateStartTime, cronExpressionOpt)
                    && isAfterStrategyStart(candidateStartTime, strategy)) {
                candidateStartTime = IntervalUtils.removeTime(candidateStartTime, strategy.getIntervalType());
            }

            // Se abbiamo superato la data di inizio strategia o siamo usciti dalla finestra cron,
            // torniamo avanti di un intervallo per rientrare nella finestra corretta
            if (candidateStartTime.before(strategy.getStartDate())
                    || !isTimeInCronWindow(candidateStartTime, cronExpressionOpt)) {
                candidateStartTime = IntervalUtils.addTime(candidateStartTime, strategy.getIntervalType());
            }
        }

        return candidateStartTime;
    }


    /**
     * Checks if a given time is within the cron window.
     *
     * @param time              The time to check
     * @param cronExpressionOpt Optional cron expression defining the window
     * @return true if the time matches the cron expression
     */
    private boolean isTimeInCronWindow(Date time, Optional<String> cronExpressionOpt) {
        return isDateMatchingCron(cronExpressionOpt, time);
    }

    /**
     * Checks if a given time is after the strategy's start date.
     *
     * @param time            The time to check
     * @param tradingStrategy The trading strategy containing the start date
     * @return true if the time is after the strategy's start date
     */
    private boolean isAfterStrategyStart(Date time, TradingStrategy tradingStrategy) {
        return time.compareTo(tradingStrategy.getStartDate()) > 0;
    }


}
