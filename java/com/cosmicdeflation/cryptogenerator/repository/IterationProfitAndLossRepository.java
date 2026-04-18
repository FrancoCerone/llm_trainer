package com.cosmicdeflation.cryptogenerator.repository;

import com.cosmicdeflation.cryptogenerator.entity.IterationProfitAndLoss;
import com.cosmicdeflation.cryptogenerator.entity.TradingStrategy;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.CrudRepository;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.Date;
import java.util.Optional;

@Repository
public interface IterationProfitAndLossRepository extends CrudRepository<IterationProfitAndLoss, IterationProfitAndLoss>, JpaSpecificationExecutor<IterationProfitAndLoss> {


    @Modifying
    @Transactional
    @Query(value = """
            INSERT INTO strategydb.iteration_profit_and_loss (
                strategy_id,
                base_asset_amount,
                base_fee_amount,
                quote_asset_amount,
                quote_fee_amount,
                pnl_asset_amount,
                pnl_asset_fee_amount,
                iteration_date
            )
            VALUES (
                :strategyId,
                :baseAssetAmount,
                :baseFeeAmount,
                :quoteAssetAmount,
                :quoteFeeAmount,
                :pnlAssetAmount,
                :pnlAssetFeeAmount,
                :iterationDate
            )
            ON DUPLICATE KEY UPDATE
                base_asset_amount       = VALUES(base_asset_amount),
                base_fee_amount         = VALUES(base_fee_amount),
                quote_asset_amount      = VALUES(quote_asset_amount),
                quote_fee_amount        = VALUES(quote_fee_amount),
                pnl_asset_amount        = VALUES(pnl_asset_amount),
                pnl_asset_fee_amount    = VALUES(pnl_asset_fee_amount)
            """, nativeQuery = true)
    void upsert(
            @Param("strategyId") Integer strategyId,
            @Param("baseAssetAmount") BigDecimal baseAssetAmount,
            @Param("baseFeeAmount") BigDecimal baseFeeAmount,
            @Param("quoteAssetAmount") BigDecimal quoteAssetAmount,
            @Param("quoteFeeAmount") BigDecimal quoteFeeAmount,
            @Param("pnlAssetAmount") BigDecimal pnlAssetAmount,
            @Param("pnlAssetFeeAmount") BigDecimal pnlAssetFeeAmount,
            @Param("iterationDate") Date iterationDate
    );

    Optional<IterationProfitAndLoss> findTopByTradingStrategyOrderByIterationDateDesc(TradingStrategy tradingStrategy);

    Optional<IterationProfitAndLoss> findTopByTradingStrategyAndIterationDateLessThanOrderByIterationDateDesc(
            TradingStrategy tradingStrategy,
            Date iterationDate
    );

    Integer deleteAllByTradingStrategy(TradingStrategy tradingStrategy);


}
