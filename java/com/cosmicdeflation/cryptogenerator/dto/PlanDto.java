package com.cosmicdeflation.cryptogenerator.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.util.Date;
import java.util.Map;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class PlanDto {
    private Integer id;
    private String name;
    private String description;
    private BigDecimal price;
    private Integer durationDays;
    private Map<String, Object> limits;
    private Date rowDate;
    private Date lastUpdate;
}
