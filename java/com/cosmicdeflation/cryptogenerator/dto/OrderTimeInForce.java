package com.cosmicdeflation.cryptogenerator.dto;

public enum OrderTimeInForce {
    GTC, //Good Til Canceled. An order will be on the book unless the order is canceled.
    IOC //Immediate Or Cancel. An order will try to fill the order as much as it can before the order expires.
}
