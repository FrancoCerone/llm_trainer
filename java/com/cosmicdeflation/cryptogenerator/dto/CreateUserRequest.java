package com.cosmicdeflation.cryptogenerator.dto;

import jakarta.validation.constraints.NotEmpty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class CreateUserRequest {
    @NotEmpty
    String username;
    String firstname;
    String lastname;
    @NotEmpty
    String email;
    @NotEmpty
    String password;
}
