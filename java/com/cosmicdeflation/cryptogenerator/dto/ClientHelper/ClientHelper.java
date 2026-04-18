package com.cosmicdeflation.cryptogenerator.dto.ClientHelper;

import org.springframework.http.HttpStatus;

public class ClientHelper {
    public static boolean isError(HttpStatus statusCode) {
        return statusCode.isError();
    }
}
