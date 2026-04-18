package com.cosmicdeflation.cryptogenerator.repository;

import com.cosmicdeflation.cryptogenerator.entity.TopProfitableStrategyViewEntity;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface TopProfitableStrategyViewRepository extends JpaRepository<TopProfitableStrategyViewEntity, Integer> {

    List<TopProfitableStrategyViewEntity> findByStrategyTypeOrderByCalculatedPnlDesc(String strategyType, Pageable pageable);

    List<TopProfitableStrategyViewEntity> findAllByOrderByCalculatedPnlDesc(Pageable pageable);
}
