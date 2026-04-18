package com.cosmicdeflation.cryptogenerator.specification;

import com.cosmicdeflation.cryptogenerator.entity.IterationProfitAndLoss;
import com.cosmicdeflation.cryptogenerator.exception.BadRequestException;
import org.springframework.data.jpa.domain.Specification;

import java.util.ArrayList;
import java.util.Date;
import java.util.List;

public class ProfitAndLossSpecification {

    private ProfitAndLossSpecification() {
    }

    public static Specification<IterationProfitAndLoss> empty() {
        return (root, query, cb) -> cb.and();
    }


    //ID
    public static Specification<IterationProfitAndLoss> idIs(Integer id) {
        return (root, criteria, builder) -> builder.equal(root.get("id"), id);
    }

    public static Specification<IterationProfitAndLoss> strategyId(Integer strategyId) {
        return (root, criteria, builder) ->
                builder.equal(root.get("tradingStrategy").get("id"), strategyId);
    }


    public static Specification<IterationProfitAndLoss> iterationDateIs(Date openTime) {
        return (root, criteria, builder) -> builder.equal(root.get("iterationDate").as(Date.class), openTime);
    }

    public static Specification<IterationProfitAndLoss> iterationDateIsAfter(Date openTime) {
        return (root, criteria, builder) -> builder.greaterThan(root.get("iterationDate").as(Date.class), openTime);
    }

    public static Specification<IterationProfitAndLoss> iterationDateIsAfterOrEqualTo(Date openTime) {
        return (root, criteria, builder) -> builder.greaterThanOrEqualTo(root.get("iterationDate").as(Date.class), openTime);
    }

    public static Specification<IterationProfitAndLoss> iterationDateIsBefore(Date date) {
        return (root, criteria, builder) -> builder.lessThan(root.get("iterationDate").as(Date.class), date);
    }

    public static Specification<IterationProfitAndLoss> iterationDateIsBeforeOrEqualTo(Date openTime) {
        return (root, criteria, builder) -> builder.lessThanOrEqualTo(root.get("iterationDate").as(Date.class), openTime);
    }


    public static Specification<IterationProfitAndLoss> build(ProfitAndLossFilterCriteria filterCriteria) {

        List<Specification<IterationProfitAndLoss>> specifications = new ArrayList<>();
        if (filterCriteria.getTradingStrategyId() != null) {
            specifications.add(strategyId(filterCriteria.getTradingStrategyId()));
        }
        if (filterCriteria.getIterationDate() != null) {
            specifications.add(iterationDateIs(filterCriteria.getIterationDate()));
        }

        if (filterCriteria.getIterationDateGreaterThan() != null) {
            specifications.add(iterationDateIsAfter(filterCriteria.getIterationDateGreaterThan()));
        }

        if (filterCriteria.getIterationDateLessThan() != null) {
            specifications.add(iterationDateIsBefore(filterCriteria.getIterationDateLessThan()));
        }
        if (filterCriteria.getIterationDateGreaterThanOrEqualsTo() != null) {
            specifications.add(iterationDateIsAfterOrEqualTo(filterCriteria.getIterationDateGreaterThanOrEqualsTo()));
        }


        if (specifications.isEmpty()) {
            throw new BadRequestException("The given criteria is empty");
        }

        Specification<IterationProfitAndLoss> specification = Specification.where(specifications.remove(0));
        for (Specification<IterationProfitAndLoss> candleStickSpecification : specifications) {
            specification = specification.and(candleStickSpecification);
        }
        return specification;
    }

}
