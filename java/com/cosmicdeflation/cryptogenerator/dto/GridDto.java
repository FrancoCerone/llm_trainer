package com.cosmicdeflation.cryptogenerator.dto;


import lombok.Builder;
import lombok.Data;

import java.util.Date;
import java.util.function.Predicate;

@Data
@Builder
public class GridDto {
    Integer id;
    Decimal lowerPrice;
    Decimal upperPrice;
    Date createDate;
    Date lastUpdate;

    public static Predicate<GridDto> upperPriceIsEqualTo(Decimal price) {
        return grid -> grid.upperPrice.equalTo(price);
    }

    public static Predicate<GridDto> upperPriceIsLessThan(Decimal price) {
        return grid -> grid.upperPrice.lessThan(price);
    }

    public static Predicate<GridDto> upperPriceIsLessOrEqualTo(Decimal price) {
        return upperPriceIsLessThan(price).or(upperPriceIsEqualTo(price));
    }

    public static Predicate<GridDto> upperPriceIsGreaterThan(Decimal price) {
        return grid -> grid.upperPrice.greaterThan(price);
    }

    public static Predicate<GridDto> upperPriceIsGreaterOrEqualTo(Decimal price) {
        return upperPriceIsGreaterThan(price).or(upperPriceIsEqualTo(price));
    }


    public static Predicate<GridDto> lowerPriceIsEqualTo(Decimal price) {
        return grid -> grid.lowerPrice.equalTo(price);
    }

    public static Predicate<GridDto> lowerPriceIsLessThan(Decimal price) {
        return grid -> grid.lowerPrice.lessThan(price);
    }

    public static Predicate<GridDto> lowerPriceIsLessOrEqualTo(Decimal price) {
        return lowerPriceIsLessThan(price).or(lowerPriceIsEqualTo(price));
    }

    public static Predicate<GridDto> lowerPriceIsGreaterThan(Decimal price) {
        return grid -> grid.lowerPrice.greaterThan(price);
    }

    public static Predicate<GridDto> lowerPriceIsGreaterOrEqualTo(Decimal price) {
        return lowerPriceIsGreaterThan(price).or(lowerPriceIsEqualTo(price));
    }
}
