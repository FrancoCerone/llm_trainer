package com.cosmicdeflation.cryptogenerator.specification;

import com.cosmicdeflation.cryptogenerator.entity.TradingStrategy;
import com.cosmicdeflation.cryptogenerator.entity.TradingStrategy.Status;
import com.cosmicdeflation.cryptogenerator.entity.User;
import com.cosmicdeflation.cryptogenerator.enums.IntervalType;
import com.cosmicdeflation.cryptogenerator.exception.BadRequestException;
import org.springframework.data.jpa.domain.Specification;

import java.util.ArrayList;
import java.util.Date;
import java.util.List;

public class TradingStrategySpecification {

    private TradingStrategySpecification() {
    }

    public static Specification<TradingStrategy> userIs(User user) {
        return (root, criteria, builder) -> builder.equal(root.get("user"), user);
    }

    public static Specification<TradingStrategy> statusIs(Status status) {
        return (root, criteria, builder) -> builder.equal(root.get("status"), status);
    }

    public static Specification<TradingStrategy> baseAssetIs(String baseAsset) {
        return (root, criteria, builder) -> builder.equal(root.get("baseAsset"), baseAsset);
    }

    public static Specification<TradingStrategy> quoteAssetIs(String quoteAsset) {
        return (root, criteria, builder) -> builder.equal(root.get("quoteAsset"), quoteAsset);
    }

    public static Specification<TradingStrategy> startGreaterOrThanOrEqualTo(Date startDate) {
        return (root, criteria, builder) -> builder.greaterThanOrEqualTo(root.get("startDate"), startDate);
    }

    public static Specification<TradingStrategy> endDateLessThanOrEqualTo(Date endDate) {
        return (root, criteria, builder) -> builder.lessThanOrEqualTo(root.get("endDate"), endDate);
    }

    public static Specification<TradingStrategy> exchangeIs(String exchange) {
        return (root, criteria, builder) -> builder.equal(root.get("exchange"), exchange);
    }

    public static Specification<TradingStrategy> marketIs(String market) {
        return (root, criteria, builder) -> builder.equal(root.get("market"), market);
    }

    public static Specification<TradingStrategy> intervalTypeIs(IntervalType intervalType) {
        return (root, criteria, builder) -> builder.equal(root.get("intervalType"), intervalType);
    }

    private static Specification<TradingStrategy> simulationIs(Boolean simulation) {
        return (root, query, builder) -> builder.equal(root.get("simulation"), simulation);
    }

    public static Specification<TradingStrategy> build(TradingStrategyFilterCriteria filterCriteria) {
        List<Specification<TradingStrategy>> specifications = new ArrayList<>();

        if (filterCriteria.getUser() != null) {
            specifications.add(userIs(filterCriteria.getUser()));
        }
        if (filterCriteria.getBaseAsset() != null) {
            specifications.add(baseAssetIs(filterCriteria.getBaseAsset()));
        }
        if (filterCriteria.getQuoteAsset() != null) {
            specifications.add(quoteAssetIs(filterCriteria.getQuoteAsset()));
        }
        if (filterCriteria.getStatus() != null) {
            specifications.add(statusIs(filterCriteria.getStatus()));
        }
        if (filterCriteria.getStartDateGreaterOrThanOrEqualTo() != null) {
            specifications.add(startGreaterOrThanOrEqualTo(filterCriteria.getStartDateGreaterOrThanOrEqualTo()));
        }
        if (filterCriteria.getEndDateLessThanOrEqualTo() != null) {
            specifications.add(endDateLessThanOrEqualTo(filterCriteria.getEndDateLessThanOrEqualTo()));
        }
        if (filterCriteria.getExchange() != null) {
            specifications.add(exchangeIs(filterCriteria.getExchange()));
        }
        if (filterCriteria.getMarket() != null) {
            specifications.add(marketIs(filterCriteria.getMarket()));
        }
        if (filterCriteria.getIntervalType() != null) {
            specifications.add(intervalTypeIs(filterCriteria.getIntervalType()));
        }
        if (filterCriteria.getSimulation() != null) {
            specifications.add(simulationIs(filterCriteria.getSimulation()));
        }

        // Usa lo stream per combinare le specifiche
        return specifications.stream()
                .reduce(Specification::and)
                .orElseThrow(() -> new BadRequestException("The given criteria is empty"));
    }


}
