package com.cosmicdeflation.cryptogenerator.dto.auth;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class UserInfoResponse {
    private String sub;
    private String preferredUsername;
    private String email;
    private String givenName;
    private String familyName;
    private Boolean emailVerified;
    private String name;
}
