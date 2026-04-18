package com.cosmicdeflation.cryptogenerator.dto;

import java.util.Date;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class TradeDto {

    Integer id;
    OrderDto openOrder;
    OrderDto closeOrder;
    Date rowDate;
    Date lastUpdate;
}
