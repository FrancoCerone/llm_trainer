package com.cosmicdeflation.cryptogenerator.repository;

import com.cosmicdeflation.cryptogenerator.entity.MultistategyPayload;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.repository.query.Param;
import org.springframework.data.rest.core.annotation.RepositoryRestResource;

import java.util.Optional;

@RepositoryRestResource(path = "multistrategy-payload")
public interface MultistrategyPayloadRepository extends JpaRepository<MultistategyPayload, Integer> {

    int deleteBySimulationId(Integer simulationID);

    @SuppressWarnings("unused")
    Optional<MultistategyPayload> findBySimulationId(@Param("simulationId") Integer simulationId);

}
