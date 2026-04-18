package com.cosmicdeflation.cryptogenerator.specification;

import com.cosmicdeflation.cryptogenerator.entity.Order;
import com.cosmicdeflation.cryptogenerator.entity.TradingStrategy;
import com.cosmicdeflation.cryptogenerator.entity.User;
import lombok.Builder;
import lombok.Data;

import java.util.Date;
import java.util.List;

@Data
@Builder
public class OrderFilterCriteria {

    private Integer id;
    private User user;
    private TradingStrategy tradingStrategy;
    private Order.Type type;
    private Order.Side side;
    private String baseAsset;
    private String quoteAsset;
    private Order.Exchange exchange;
    private Order.Status status;
    private List<Order.Status> statusIn;
    private String exchangeOrderId;

    private Double price;
    private Double priceGreaterThan;
    private Double priceGreaterThanOrEqualTo;
    private Double priceLessThan;
    private Double priceLessThanOrEqualTo;

    private Double originalQuantity;
    private Double executedQuantity;
    private Date rowDate;
    private Date rowDateGreaterThan;
    private Date rowDateGreaterThanOrEqualTo;
    private Date rowDateLessThan;
    private Date rowDateLessThanOrEqualTo;
    private Date timeOfLastUpdateGreaterThanOrEqualTo;
    private Date timeOfLastUpdateGreaterThan;
    private Date timeOfLastUpdateLessThanOrEqualTo;
    private Date timeOfLastUpdateLessThan;

    private Date timeOfCreationLessThanOrEqualTo;
}
