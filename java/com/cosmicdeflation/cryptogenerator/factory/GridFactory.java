package com.cosmicdeflation.cryptogenerator.factory;

import com.cosmicdeflation.cryptogenerator.dto.Decimal;
import com.cosmicdeflation.cryptogenerator.dto.GridDto;
import com.cosmicdeflation.cryptogenerator.entity.Grid;

import java.util.List;

public interface GridFactory {
    List<Grid> create(Decimal lowerPrice, Decimal upperPrice, Integer numberOfGrids);

    static GridDto create(Grid entity) {
        return GridDto.builder()
                .id(entity.getId())
                .lowerPrice(entity.getLowerPrice())
                .upperPrice(entity.getUpperPrice())
                .createDate(entity.getRowDate())
                .lastUpdate(entity.getLastUpdate())
                .build();
    }

    static Grid create(GridDto gridDto) {
        return Grid.builder()
            .id(gridDto.getId())
            .lowerPrice(gridDto.getLowerPrice())
            .upperPrice(gridDto.getUpperPrice())
            .build();
    }
}
