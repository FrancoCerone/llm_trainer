package com.cosmicdeflation.cryptogenerator.service;

import com.cosmicdeflation.cryptogenerator.dto.CreateUserRequest;
import com.cosmicdeflation.cryptogenerator.dto.UserDto;

public interface UserService {

    UserDto createUser(CreateUserRequest request);
    UserDto getUser(Integer id);
    UserDto getCurrentUser(String username);
}
