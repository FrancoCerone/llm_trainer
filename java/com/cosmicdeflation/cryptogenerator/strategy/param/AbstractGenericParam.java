package com.cosmicdeflation.cryptogenerator.strategy.param;

import lombok.Data;

import java.lang.reflect.ParameterizedType;

@Data
public abstract class AbstractGenericParam<T> {

    private final String name;
    private final String description;
    private final boolean nullable;

    protected AbstractGenericParam(String name, String description) {
        this.name = name;
        this.description = description;
        this.nullable = false;
    }

    protected AbstractGenericParam(String name, String description, boolean nullable) {
        this.name = name;
        this.description = description;
        this.nullable = nullable;
    }

    public Class<T> getParameterClass() {
        return (Class<T>) ((ParameterizedType) getClass().getGenericSuperclass()).getActualTypeArguments()[0];
    }

    public abstract T convertValueFromString(String stringValue);
}
