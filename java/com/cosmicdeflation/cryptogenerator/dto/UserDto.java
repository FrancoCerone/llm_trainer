package com.cosmicdeflation.cryptogenerator.dto;

import lombok.Builder;
import lombok.Data;

@Data
@Builder
public class UserDto {
    Integer id;
    String username;
    String firstname;
    String lastname;
    String email;
    Boolean enabled;
}
