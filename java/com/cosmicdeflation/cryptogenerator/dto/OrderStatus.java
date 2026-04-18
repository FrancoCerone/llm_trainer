package com.cosmicdeflation.cryptogenerator.dto;

public enum OrderStatus {
    NEW, //The order has been accepted by the engine.
    PARTIALLY_FILLED, //A part of the order has been filled.
    FILLED,
    FILLED_BY_TPSL, //The order has been completed.
    FILLED_WITH_OPENED_POSITION,
    FILLED_WITH_TPSL_PENDING,
    CANCELED, //The order has been canceled by the user.
    PARTIALLY_CANCELED, //The order has been canceled by the user.
    PENDING_CANCEL, //Currently unused
    REJECTED, //The order was not accepted by the engine and not processed.,
    EXPIRED,
    LIQUIDATED,
    PARTIALLY_LIQUIDATED
}
