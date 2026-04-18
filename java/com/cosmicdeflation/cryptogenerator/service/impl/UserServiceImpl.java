package com.cosmicdeflation.cryptogenerator.service.impl;

import com.cosmicdeflation.cryptogenerator.dto.CreateUserRequest;
import com.cosmicdeflation.cryptogenerator.dto.UserDto;
import com.cosmicdeflation.cryptogenerator.entity.User;
import com.cosmicdeflation.cryptogenerator.factory.UserFactory;
import com.cosmicdeflation.cryptogenerator.keycloak.service.KeycloakAuthenticationService;
import com.cosmicdeflation.cryptogenerator.repository.UserRepository;
import com.cosmicdeflation.cryptogenerator.service.ResourceAccessService;
import com.cosmicdeflation.cryptogenerator.service.SubscriptionService;
import com.cosmicdeflation.cryptogenerator.service.UserService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class UserServiceImpl implements UserService {


    private final UserRepository userRepository;

    private final ResourceAccessService resourceAccessService;

    private final  KeycloakAuthenticationService keycloakAuthService;
    
    private final SubscriptionService subscriptionService;

    @Override
    @Transactional
    public UserDto createUser(CreateUserRequest request) {
        User userToBeCreated = UserFactory.create(request);
        User createdUser = userRepository.save(userToBeCreated);
        
        // Create trial subscription for new user
        subscriptionService.createTrialSubscription(createdUser);
        
        keycloakAuthService.createUser(request);
        return UserFactory.create(createdUser);
    }

    @Override
    public UserDto getUser(Integer id) {
        User user = resourceAccessService.getUser(id);
        return UserFactory.create(user);
    }

    @Override
    public UserDto getCurrentUser(String username) {
        User user = userRepository.findByUsername(username)
            .orElseThrow(() -> new RuntimeException("User not found with username: " + username));
        return UserFactory.create(user);
    }
}
