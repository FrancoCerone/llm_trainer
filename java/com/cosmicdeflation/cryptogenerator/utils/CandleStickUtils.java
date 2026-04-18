package com.cosmicdeflation.cryptogenerator.utils;

import com.cosmicdeflation.cryptogenerator.dto.CandleStickDto;
import com.cosmicdeflation.cryptogenerator.enums.IntervalType;
import org.springframework.stereotype.Component;

import java.util.Date;

@Component
public class CandleStickUtils {

    private CandleStickUtils() {
    }

    public Date getPreviousCandleStickDate(CandleStickDto candleStick) {
        Date openTime = candleStick.getOpenTime();
        String intervalTypeString = candleStick.getInterval();
        IntervalType interval = IntervalType.valueOf(intervalTypeString);
        return IntervalUtils.getBeforeTimeByInterval(openTime, interval);

    }


}
