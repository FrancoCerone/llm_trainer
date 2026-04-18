package com.cosmicdeflation.cryptogenerator.repository;

import com.cosmicdeflation.cryptogenerator.entity.User;
import org.springframework.data.repository.CrudRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface UserRepository extends CrudRepository<User, Integer> {

    Optional<User> findById(Integer id);

    Optional<User> findByUsername(String username);
}
