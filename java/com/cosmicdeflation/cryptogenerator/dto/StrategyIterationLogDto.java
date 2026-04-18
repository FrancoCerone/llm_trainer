package com.cosmicdeflation.cryptogenerator.dto;

import com.cosmicdeflation.cryptogenerator.entity.StrategyIterationLog;
import com.cosmicdeflation.cryptogenerator.rest.deserialized.DateDeserializer;
import com.cosmicdeflation.cryptogenerator.rest.deserialized.DateSerializer;
import com.fasterxml.jackson.databind.annotation.JsonDeserialize;
import com.fasterxml.jackson.databind.annotation.JsonSerialize;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Date;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class StrategyIterationLogDto {

    private Integer id;
    private String additionalData;
    private StrategyIterationLog.OperationDone operationDone;
    private String logMessage;
    
    @JsonDeserialize(using = DateDeserializer.class)
    @JsonSerialize(using = DateSerializer.class)
    private Date rowDate;
    
    @JsonDeserialize(using = DateDeserializer.class)
    @JsonSerialize(using = DateSerializer.class)
    private Date lastUpdate;
}