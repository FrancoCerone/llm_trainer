package com.cosmicdeflation.cryptogenerator.specification;

import com.cosmicdeflation.cryptogenerator.entity.Order;
import com.cosmicdeflation.cryptogenerator.entity.TradingStrategy;
import com.cosmicdeflation.cryptogenerator.entity.User;
import com.cosmicdeflation.cryptogenerator.exception.BadRequestException;
import org.springframework.data.jpa.domain.Specification;

import java.util.ArrayList;
import java.util.Date;
import java.util.List;

public class OrderSpecification {

    private OrderSpecification() {
    }

    public static Specification<Order> idIs(Integer id) {
        return (root, criteria, builder) -> builder.equal(root.get("id"), id);
    }

    public static Specification<Order> userIs(User user) {
        return (root, criteria, builder) -> builder.equal(root.get("user"), user);
    }

    public static Specification<Order> tradingStrategyIs(TradingStrategy tradingStrategy) {
        return (root, criteria, builder) -> builder.equal(root.get("tradingStrategy"), tradingStrategy);
    }

    public static Specification<Order> typeIs(Order.Type type) {
        return (root, criteria, builder) -> builder.equal(root.get("type"), type);
    }

    public static Specification<Order> sideIs(Order.Side side) {
        return (root, criteria, builder) -> builder.equal(root.get("side"), side);
    }

    public static Specification<Order> baseAssetIs(String baseAsset) {
        return (root, criteria, builder) -> builder.equal(root.get("baseAsset"), baseAsset);
    }

    public static Specification<Order> quoteAssetIs(String quoteAsset) {
        return (root, criteria, builder) -> builder.equal(root.get("quoteAsset"), quoteAsset);
    }

    public static Specification<Order> exchangeIs(Order.Exchange exchange) {
        return (root, criteria, builder) -> builder.notEqual(root.get("exchange"), exchange);
    }

    public static Specification<Order> statusIs(Order.Status status) {
        return (root, criteria, builder) -> builder.equal(root.get("status"), status);
    }

    public static Specification<Order> statusIsNot(Order.Status status) {
        return (root, criteria, builder) -> builder.notEqual(root.get("status"), status);
    }

    public static Specification<Order> statusIn(List<Order.Status> statusList) {
        return (root, criteria, builder) -> root.get("status").in(statusList);
    }

    public static Specification<Order> statusNotIn(List<Order.Status> statusList) {
        return (root, criteria, builder) -> builder.not(root.get("status").in(statusList));
    }

    public static Specification<Order> exchangeOrderIdIs(String exchangeOrderId) {
        return (root, criteria, builder) -> builder.equal(root.get("exchangeOrderId"), exchangeOrderId);
    }

    public static Specification<Order> priceIs(Double price) {
        return (root, criteria, builder) -> builder.equal(root.get("price"), price);
    }

    public static Specification<Order> priceGreaterThan(Double price) {
        return (root, criteria, builder) -> builder.greaterThan(root.get("price"), price);
    }

    public static Specification<Order> priceGreaterThanOrEqualTo(Double price) {
        return (root, criteria, builder) -> builder.greaterThanOrEqualTo(root.get("price"), price);
    }

    public static Specification<Order> priceLessThan(Double price) {
        return (root, criteria, builder) -> builder.lessThan(root.get("price"), price);
    }

    public static Specification<Order> priceLessThanOrEqualTo(Double price) {
        return (root, criteria, builder) -> builder.lessThanOrEqualTo(root.get("price"), price);
    }

    public static Specification<Order> originalQuantityIs(Double originalQuantity) {
        return (root, criteria, builder) -> builder.equal(root.get("originalQuantity"), originalQuantity);
    }

    public static Specification<Order> executedQuantityIs(Double executedQuantity) {
        return (root, criteria, builder) -> builder.equal(root.get("executedQuantity"), executedQuantity);
    }

    //CLOSE TIME
    public static Specification<Order> rowDateIs(Date date) {
        return (root, criteria, builder) -> builder.equal(root.get("rowDate").as(Date.class), date);
    }

    public static Specification<Order> rowDateIsAfter(Date date) {
        return (root, criteria, builder) -> builder.greaterThan(root.get("rowDate").as(Date.class), date);
    }

    public static Specification<Order> rowDateIsAfterOrEqualTo(Date date) {
        return (root, criteria, builder) -> builder.greaterThanOrEqualTo(root.get("rowDate").as(Date.class), date);
    }

    public static Specification<Order> rowDateIsBefore(Date date) {
        return (root, criteria, builder) -> builder.lessThan(root.get("rowDate").as(Date.class), date);
    }

    public static Specification<Order> rowDateIsBeforeOrEqualTo(Date date) {
        return (root, criteria, builder) -> builder.lessThanOrEqualTo(root.get("rowDate").as(Date.class), date);
    }

    public static Specification<Order> timeOfLastUpdateIsAfterOrEqualTo(Date date) {
        return (root, criteria, builder) -> builder.greaterThanOrEqualTo(root.get("timeOfLastUpdate").as(Date.class), date);
    }

    public static Specification<Order> timeOfLastUpdateIsAfter(Date date) {
        return (root, criteria, builder) -> builder.greaterThan(root.get("timeOfLastUpdate").as(Date.class), date);
    }

    public static Specification<Order> timeOfCreationIsBeforeOrEqualTo(Date date) {
        return (root, criteria, builder) -> builder.lessThanOrEqualTo(root.get("timeOfCreation").as(Date.class), date);
    }

    public static Specification<Order> timeOfLastUpdateIsBeforeOrEqualTo(Date date) {
        return (root, criteria, builder) -> builder.lessThanOrEqualTo(root.get("timeOfLastUpdate").as(Date.class), date);
    }

    public static Specification<Order> timeOfLastUpdateIsBefore(Date date) {
        return (root, criteria, builder) -> builder.lessThan(root.get("timeOfLastUpdate").as(Date.class), date);
    }

    public static Specification<Order> build(OrderFilterCriteria orderFilterCriteria) {

        List<Specification<Order>> specifications = new ArrayList<>();

        if (orderFilterCriteria.getId() != null) {
            specifications.add(idIs(orderFilterCriteria.getId()));
        }

        if (orderFilterCriteria.getUser() != null) {
            specifications.add(userIs(orderFilterCriteria.getUser()));
        }

        if (orderFilterCriteria.getTradingStrategy() != null) {
            specifications.add(tradingStrategyIs(orderFilterCriteria.getTradingStrategy()));
        }

        if (orderFilterCriteria.getType() != null) {
            specifications.add(typeIs(orderFilterCriteria.getType()));
        }

        if (orderFilterCriteria.getSide() != null) {
            specifications.add(sideIs(orderFilterCriteria.getSide()));
        }

        if (orderFilterCriteria.getBaseAsset() != null) {
            specifications.add(baseAssetIs(orderFilterCriteria.getBaseAsset()));
        }

        if (orderFilterCriteria.getQuoteAsset() != null) {
            specifications.add(quoteAssetIs(orderFilterCriteria.getQuoteAsset()));
        }

        if (orderFilterCriteria.getExchange() != null) {
            specifications.add(exchangeIs(orderFilterCriteria.getExchange()));
        }

        if (orderFilterCriteria.getStatus() != null) {
            specifications.add(statusIs(orderFilterCriteria.getStatus()));
        }

        if (orderFilterCriteria.getStatusIn() != null && !orderFilterCriteria.getStatusIn().isEmpty()) {
            specifications.add(statusIn(orderFilterCriteria.getStatusIn()));

        }

        if (orderFilterCriteria.getExchangeOrderId() != null) {
            specifications.add(exchangeOrderIdIs(orderFilterCriteria.getExchangeOrderId()));
        }

        if (orderFilterCriteria.getPrice() != null) {
            specifications.add(priceIs(orderFilterCriteria.getPrice()));
        }

        if (orderFilterCriteria.getPriceGreaterThan() != null) {
            specifications.add(priceGreaterThan(orderFilterCriteria.getPriceGreaterThan()));
        }

        if (orderFilterCriteria.getPriceGreaterThanOrEqualTo() != null) {
            specifications.add(priceGreaterThanOrEqualTo(orderFilterCriteria.getPriceGreaterThanOrEqualTo()));
        }

        if (orderFilterCriteria.getPriceLessThan() != null) {
            specifications.add(priceLessThan(orderFilterCriteria.getPriceLessThan()));
        }

        if (orderFilterCriteria.getPriceLessThanOrEqualTo() != null) {
            specifications.add(priceLessThanOrEqualTo(orderFilterCriteria.getPriceLessThanOrEqualTo()));
        }

        if (orderFilterCriteria.getOriginalQuantity() != null) {
            specifications.add(originalQuantityIs(orderFilterCriteria.getOriginalQuantity()));
        }

        if (orderFilterCriteria.getExecutedQuantity() != null) {
            specifications.add(executedQuantityIs(orderFilterCriteria.getExecutedQuantity()));
        }


        if (orderFilterCriteria.getRowDate() != null) {
            specifications.add(rowDateIs(orderFilterCriteria.getRowDate()));
        }

        if (orderFilterCriteria.getRowDateGreaterThan() != null) {
            specifications.add(rowDateIsAfter(orderFilterCriteria.getRowDateGreaterThan()));
        }

        if (orderFilterCriteria.getRowDateGreaterThanOrEqualTo() != null) {
            specifications.add(rowDateIsAfterOrEqualTo(orderFilterCriteria.getRowDateGreaterThanOrEqualTo()));
        }

        if (orderFilterCriteria.getRowDateLessThan() != null) {
            specifications.add(rowDateIsBefore(orderFilterCriteria.getRowDateLessThan()));
        }

        if (orderFilterCriteria.getRowDateLessThanOrEqualTo() != null) {
            specifications.add(rowDateIsBeforeOrEqualTo(orderFilterCriteria.getRowDateLessThanOrEqualTo()));
        }

        if (orderFilterCriteria.getTimeOfLastUpdateGreaterThanOrEqualTo() != null) {
            specifications.add(timeOfLastUpdateIsAfterOrEqualTo(orderFilterCriteria.getTimeOfLastUpdateGreaterThanOrEqualTo()));
        }

        if (orderFilterCriteria.getTimeOfLastUpdateGreaterThan() != null) {
            specifications.add(timeOfLastUpdateIsAfter(orderFilterCriteria.getTimeOfLastUpdateGreaterThan()));
        }

        if (orderFilterCriteria.getTimeOfLastUpdateLessThanOrEqualTo() != null) {
            specifications.add(timeOfLastUpdateIsBeforeOrEqualTo(orderFilterCriteria.getTimeOfLastUpdateLessThanOrEqualTo()));
        }

        if (orderFilterCriteria.getTimeOfLastUpdateLessThan() != null) {
            specifications.add(timeOfLastUpdateIsBefore(orderFilterCriteria.getTimeOfLastUpdateLessThan()));
        }

        if (orderFilterCriteria.getTimeOfCreationLessThanOrEqualTo() != null) {
            specifications.add(timeOfCreationIsBeforeOrEqualTo(orderFilterCriteria.getTimeOfCreationLessThanOrEqualTo()));
        }

        if (specifications.isEmpty()) {
            throw new BadRequestException("The given criteria is empty");
        }

        Specification<Order> specification = Specification.where(specifications.remove(0));
        for (Specification<Order> orderSpecification : specifications) {
            specification = specification.and(orderSpecification);
        }
        return specification;
    }

}
