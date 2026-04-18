package com.cosmicdeflation.cryptogenerator.exception;

public class AssetServiceException extends Exception {
    public AssetServiceException(String message, Exception e) {
        super(message + " for this reason: " + e.getMessage(), e);
    }

}
