package com.cosmicdeflation.cryptogenerator.factory;

import com.cosmicdeflation.cryptogenerator.dto.CreateUserRequest;
import com.cosmicdeflation.cryptogenerator.dto.UserDto;
import com.cosmicdeflation.cryptogenerator.entity.User;

public class UserFactory {

    private UserFactory() {}

    public static User create(CreateUserRequest request) {
        return User.builder()
                .username(request.getUsername())
                .firstname(request.getFirstname())
                .lastname(request.getLastname())
                .email(request.getEmail())
                .enabled(true)
                .build();
    }

    public static UserDto create(User entity) {
        return UserDto.builder()
                .id(entity.getId())
                .username(entity.getUsername())
                .firstname(entity.getFirstname())
                .lastname(entity.getLastname())
                .email(entity.getEmail())
                .enabled(entity.isEnabled())
                .build();
    }
}
