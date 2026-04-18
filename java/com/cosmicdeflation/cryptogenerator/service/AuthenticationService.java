package com.cosmicdeflation.cryptogenerator.service;

import com.cosmicdeflation.cryptogenerator.entity.User;

public interface AuthenticationService {

    User getAuthenticatedUser();
}
