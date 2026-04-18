package com.cosmicdeflation.cryptogenerator.repository;

import com.cosmicdeflation.cryptogenerator.entity.Plan;
import org.springframework.data.repository.CrudRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface PlanRepository extends CrudRepository<Plan, Integer> {

    Optional<Plan> findById(Integer id);
    
    Optional<Plan> findByName(String name);
    
    Iterable<Plan> findAll();
}
