package com.cosmicdeflation.cryptogenerator.entity;

import jakarta.persistence.Column;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.experimental.SuperBuilder;

import java.io.Serializable;
import java.util.Date;

@Data
@NoArgsConstructor
@AllArgsConstructor
@SuperBuilder
public class CandleStickId implements Serializable {

  /**
   *
   */
  private static final long serialVersionUID = 1L;


  @Column(name = "CANDLESTICK_INTERVAL", nullable = false)
  private String interval;
  @Column(name = "BASE_ASSET", nullable = false)
  private String baseAsset;
  @Column(name = "QUOTE_ASSET", nullable = false)
  private String quoteAsset;
  @Column(name = "EXCHANGE", nullable = false)
  private String exchange;
  @Column(name = "OPEN_TIME", nullable = false)
  private Date openTime;
  @Column(name = "CLOSE_TIME", nullable = false)
  private Date closeTime;

}
