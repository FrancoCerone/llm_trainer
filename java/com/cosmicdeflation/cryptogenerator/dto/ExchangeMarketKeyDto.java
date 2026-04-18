package com.cosmicdeflation.cryptogenerator.dto;

import java.util.Objects;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class ExchangeMarketKeyDto {

    Exchange exchange;
    Market market;

    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (o == null || getClass() != o.getClass()) {
            return false;
        }
        ExchangeMarketKeyDto that = (ExchangeMarketKeyDto) o;
        return exchange == that.exchange && market == that.market;
    }

    @Override
    public int hashCode() {
        return Objects.hash(exchange, market);
    }

    @Override
    public String toString() {
        return "ExchangeMarketKey{" +
                "exchange=" + exchange +
                ", market=" + market +
                '}';
    }
}
