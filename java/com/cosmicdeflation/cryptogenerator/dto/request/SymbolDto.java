package com.cosmicdeflation.cryptogenerator.dto.request;

import lombok.AccessLevel;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.function.Predicate;

@Data
@NoArgsConstructor
@AllArgsConstructor(access = AccessLevel.PROTECTED)
@Builder
public class SymbolDto {

    private String baseAsset;
    private String quoteAsset;

    public static Predicate<SymbolDto> containsAsset(String asset) {
        return baseAssetIs(asset).or(quoteAssetIs(asset));
    }

    public static Predicate<SymbolDto> baseAssetIs(String asset) {
        return s -> s.getBaseAsset().equalsIgnoreCase(asset);
    }

    public static Predicate<SymbolDto> quoteAssetIs(String asset) {
        return s -> s.getQuoteAsset().equalsIgnoreCase(asset);
    }
}
