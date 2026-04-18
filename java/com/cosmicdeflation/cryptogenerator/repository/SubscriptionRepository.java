package com.cosmicdeflation.cryptogenerator.repository;

import com.cosmicdeflation.cryptogenerator.entity.Subscription;
import com.cosmicdeflation.cryptogenerator.entity.User;
import com.cosmicdeflation.cryptogenerator.enums.SubscriptionStatus;
import org.springframework.data.repository.CrudRepository;
import org.springframework.stereotype.Repository;

import java.util.Date;
import java.util.List;
import java.util.Optional;

@Repository
public interface SubscriptionRepository extends CrudRepository<Subscription, Integer> {

    Optional<Subscription> findById(Integer id);
    
    List<Subscription> findByUser(User user);
    
    Optional<Subscription> findByUserAndStatus(User user, SubscriptionStatus status);
    
    List<Subscription> findByUserOrderByStartDateDesc(User user);
    
    List<Subscription> findByStatus(SubscriptionStatus status);
    
    List<Subscription> findByEndDateBeforeAndStatus(Date date, SubscriptionStatus status);
    
    boolean existsByUserAndStatus(User user, SubscriptionStatus status);
}

