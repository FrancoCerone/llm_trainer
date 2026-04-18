package com.cosmicdeflation.cryptogenerator.dto;

public enum OrderSide {
    BUY, SELL;

    public static OrderSide getOpposite(OrderSide side) {
        return side == OrderSide.SELL ? OrderSide.BUY : OrderSide.SELL;
    }
}
