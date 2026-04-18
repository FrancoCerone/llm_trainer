package com.cosmicdeflation.cryptogenerator.service.impl;


import com.cosmicdeflation.cryptogenerator.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Component;


@Component
public class UserDetailsServiceImpl implements UserDetailsService {

    @Autowired
    UserRepository userRepository;

    @Override
    public UserDetails loadUserByUsername(String username) throws UsernameNotFoundException {

        com.cosmicdeflation.cryptogenerator.entity.User user = userRepository.findByUsername(username)
                .orElseThrow(() -> new UsernameNotFoundException(username));

        // Since password is now managed by Keycloak, we use a placeholder
        // The actual authentication is handled by Keycloak
        return User.withUsername(user.getUsername())
                .password("") // Password is managed by Keycloak
                .authorities("USER")
                .build();
    }
}
