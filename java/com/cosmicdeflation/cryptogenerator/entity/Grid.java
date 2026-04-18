package com.cosmicdeflation.cryptogenerator.entity;

import com.cosmicdeflation.cryptogenerator.dto.Decimal;
import com.cosmicdeflation.cryptogenerator.entity.converter.DecimalConverter;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Date;
import java.util.function.Predicate;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Entity
@Table(name = "GRID")
public class Grid {

  @Id
  @GeneratedValue(strategy = GenerationType.IDENTITY)
  @Column(name = "ID", unique = true)
  private Integer id;

  @ManyToOne(fetch = FetchType.LAZY)
  @JoinColumn(name = "TRADING_STRATEGY_ID")
  private TradingStrategy strategy;

  @Column(name = "LOWER_PRICE", nullable = false)
  @Convert(converter = DecimalConverter.class)
  private Decimal lowerPrice;

  @Column(name = "UPPER_PRICE", nullable = false)
  @Convert(converter = DecimalConverter.class)
  private Decimal upperPrice;

  @Column(name = "ROW_DATE", nullable = false)
  private Date rowDate;

  @Column(name = "LAST_UPDATE", nullable = false)
  private Date lastUpdate;

  @PrePersist
  public void prePersist() {
    this.rowDate = this.lastUpdate = new Date();
  }

  @PreUpdate
  public void preUpdate() {
    this.lastUpdate = new Date();
  }

  public static Predicate<Grid> lowerPriceIs(Decimal lowerPrice) {
    return grid -> grid.getLowerPrice().equals(lowerPrice);
  }

  public static Predicate<Grid> lowerPriceIs(double lowerPrice) {
    return grid -> grid.getLowerPrice().equals(Decimal.valueOf(lowerPrice));
  }

  public static Predicate<Grid> upperPriceIs(Decimal upperPrice) {
    return grid -> grid.getUpperPrice().equals(upperPrice);
  }

  public static Predicate<Grid> upperPriceIs(double upperPrice) {
    return grid -> grid.getUpperPrice().equals(Decimal.valueOf(upperPrice));
  }
}
