package com.cosmicdeflation.cryptogenerator.dto;

import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.experimental.SuperBuilder;

import java.util.Date;


@Data
@NoArgsConstructor
@SuperBuilder
public class PageableFilterDto {

    Date startTime;
    Date endTime;
    int numberOfElements;
    long totalElemnt;
}
