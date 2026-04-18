package com.cosmicdeflation.cryptogenerator.dto;

import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;
import lombok.ToString;
import lombok.experimental.SuperBuilder;

import java.util.Date;

@EqualsAndHashCode
@Data
@NoArgsConstructor
@SuperBuilder
@ToString
public class RequestImportedDto {

    private Date startDate;

    private Date endDate;

    private String baseAsset;

    private String quoteAsset;
    private String interval;

    private String exchange;

    private String market;

}

