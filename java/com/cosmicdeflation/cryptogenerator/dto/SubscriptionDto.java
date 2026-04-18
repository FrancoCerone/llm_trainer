package com.cosmicdeflation.cryptogenerator.dto;

import com.cosmicdeflation.cryptogenerator.enums.SubscriptionStatus;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Date;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class SubscriptionDto {
    private Integer id;
    private Integer userId;
    private Integer planId;
    private String planName;
    private Date startDate;
    private Date endDate;
    private SubscriptionStatus status;
    private Date rowDate;
    private Date lastUpdate;
}
