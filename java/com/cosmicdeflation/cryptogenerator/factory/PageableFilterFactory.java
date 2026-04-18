package com.cosmicdeflation.cryptogenerator.factory;

import com.cosmicdeflation.cryptogenerator.dto.PageableFilterDto;
import com.cosmicdeflation.cryptogenerator.enums.IntervalType;
import com.cosmicdeflation.cryptogenerator.utils.DateUtils;
import com.cosmicdeflation.cryptogenerator.utils.IntervalUtils;
import org.springframework.data.domain.Pageable;

import java.util.Date;


public class PageableFilterFactory {
    public static PageableFilterDto buildPageable(Date fromDate, Date toDate, IntervalType intervalType, Pageable pageable) {

        int pageNumber = pageable.getPageNumber();
        if (pageNumber < 0) {
            throw new IllegalArgumentException("Input pageNumber: " + pageNumber + " is less than 1");
        }
        int pageSize = pageable.getPageSize();
        long multiplierByInterval = intervalType.milliseconds();


        long startMilliseconds = fromDate.getTime() + (((long) pageNumber * pageSize) * multiplierByInterval);
        long endMilliseconds = Math.min(startMilliseconds + (pageSize * multiplierByInterval), toDate.getTime());
        long total = IntervalUtils.calculateNumberOfElementByIntervalType(fromDate, toDate, intervalType);
        Date pageableStartTime = DateUtils.convertToUtcDate(startMilliseconds);
        Date pageableEndTime = DateUtils.convertToUtcDate(endMilliseconds);
        long numberOfValueExpected = IntervalUtils.calculateNumberOfElementByIntervalType(pageableStartTime, pageableEndTime, intervalType);


        return PageableFilterDto.builder()
                .startTime(pageableStartTime)
                .endTime(pageableEndTime)
                .numberOfElements(Long.valueOf(numberOfValueExpected).intValue())
                .totalElemnt(total)
                .build();

    }
}
