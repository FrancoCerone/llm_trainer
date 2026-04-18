package com.cosmicdeflation.cryptogenerator.service;

import com.cosmicdeflation.cryptogenerator.entity.TradingStrategy;
import com.cosmicdeflation.cryptogenerator.strategy.param.ParameterExtractor;
import com.cosmicdeflation.cryptogenerator.strategy.param.ParameterExtractorException;
import com.cosmicdeflation.cryptogenerator.strategy.param.dca.DcaParams;
import com.cosmicdeflation.cryptogenerator.utils.CronUtil;
import com.cosmicdeflation.cryptogenerator.utils.IntervalUtils;
import lombok.extern.log4j.Log4j2;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Date;
import java.util.Optional;

@Log4j2
@Service
public class DcaIterationCountService {

    @Autowired
    private CronUtil cronUtil;

    @Autowired
    private ParameterExtractor parameterExtractor;


    /**
     * Calculates the total number of possible iterations for a DCA strategy
     * based on the strategy's start/end dates, interval type, and cron expression.
     * This method counts only unique cron windows, not individual matching times.
     *
     * @param tradingStrategy The trading strategy to analyze
     * @return The total number of possible iterations (unique cron windows)
     * @throws ParameterExtractorException if there's an error extracting parameters
     */
    public int calculateTotalIterations(TradingStrategy tradingStrategy) throws ParameterExtractorException {
        Date startDate = tradingStrategy.getStartDate();
        Date endDate = tradingStrategy.getEndDate();

        // Extract cron expression from strategy parameters
        Optional<String> cronExpressionOpt = parameterExtractor.extractParam(
                tradingStrategy.getParams(), DcaParams.CRON_EXPRESSION_PARAM_OR_NULL);

        int totalIterations = 0;
        Date currentTime = startDate;
        Date lastMatchingTime = null;

        log.debug("Calculating total iterations for strategy {} from {} to {}",
                tradingStrategy.getId(), startDate, endDate);

        // Iterate through all possible time slots from start to end
        while (currentTime.before(endDate) || currentTime.equals(endDate)) {
            // Check if this time matches the cron expression
            if (cronUtil.isDateMatchingCron(cronExpressionOpt, currentTime)) {
                // Check if this is a new cron window or part of the same window as the last match
                if (lastMatchingTime == null ||
                        !cronUtil.isTimeInSameCronWindow(currentTime, lastMatchingTime, tradingStrategy, cronExpressionOpt)) {
                    totalIterations++;
                    log.trace("Found new cron window at: {}", currentTime);
                } else {
                    log.trace("Time {} is in the same cron window as {}", currentTime, lastMatchingTime);
                }
                lastMatchingTime = currentTime;
            }

            // Move to the next interval
            currentTime = IntervalUtils.addTime(currentTime, tradingStrategy.getIntervalType());
        }

        log.debug("Total unique cron windows calculated: {} for strategy {}", totalIterations, tradingStrategy.getId());
        return totalIterations;
    }


}
