package com.cosmicdeflation.cryptogenerator.service.impl.util;

import com.cosmicdeflation.cryptogenerator.dto.CombinationElementDto;
import com.cosmicdeflation.cryptogenerator.dto.ParamArrayDto;
import com.cosmicdeflation.cryptogenerator.dto.request.CombinationListDto;
import com.cosmicdeflation.cryptogenerator.enums.CombinationMode;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class CombinationsCalculator {

    public List<CombinationListDto> calculateCombinations(List<ParamArrayDto> paramArrayList, CombinationMode combinationMode) {

        if (paramArrayList == null || paramArrayList.isEmpty()) {
            return Collections.emptyList();
        }

        if (CombinationMode.CARTESIAN.equals(combinationMode)) {
            return calculateCartesianCombinations(paramArrayList);
        }
        if (CombinationMode.INDEXED.equals(combinationMode)) {
            return calculateIndexedCombinations(paramArrayList);
        }

        return Collections.emptyList();
    }


    private List<CombinationListDto> calculateIndexedCombinations(List<ParamArrayDto> paramArrayList) {
        List<CombinationListDto> combinations = new ArrayList<>();

        int targetSize = paramArrayList.stream()
                .mapToInt(p -> p.getElements().length)
                .max()
                .orElse(0);

        // Validazione: size == 1 oppure size == targetSize
        for (ParamArrayDto param : paramArrayList) {
            int size = param.getElements().length;
            if (size != 1 && size != targetSize) {
                throw new IllegalArgumentException(
                        "INDEXED combination mode requires parameter lists to have size 1 or " + targetSize
                );
            }
        }

        for (int i = 0; i < targetSize; i++) {
            List<CombinationElementDto> combinationElements = new ArrayList<>();

            for (ParamArrayDto param : paramArrayList) {
                String[] elements = param.getElements();

                String value = (elements.length == 1)
                        ? elements[0]
                        : elements[i];

                combinationElements.add(
                        CombinationElementDto.builder()
                                .name(param.getName())
                                .value(value)
                                .isGenericParam(param.isGenericParam())
                                .build()
                );
            }

            CombinationListDto combinationListDto = new CombinationListDto();
            combinationListDto.setCombinationElements(combinationElements);
            combinations.add(combinationListDto);
        }

        return combinations;
    }


    private List<CombinationListDto> calculateCartesianCombinations(
            List<ParamArrayDto> vectors
    ) {
        List<CombinationListDto> combinations = new ArrayList<>();
        calculateCartesianCombinationsRecursive(
                vectors,
                0,
                new ArrayList<>(),
                combinations
        );
        return combinations;
    }

    private static void calculateCartesianCombinationsRecursive(
            List<ParamArrayDto> vectors,
            int index,
            List<CombinationElementDto> currentCombination,
            List<CombinationListDto> combinations
    ) {
        if (index == vectors.size()) {
            CombinationListDto combinationListDto = new CombinationListDto();
            combinationListDto.setCombinationElements(new ArrayList<>(currentCombination));
            combinations.add(combinationListDto);
            return;
        }

        String[] currentVector = vectors.get(index).getElements();

        for (String value : currentVector) {
            currentCombination.add(
                    CombinationElementDto.builder()
                            .name(vectors.get(index).getName())
                            .value(value)
                            .isGenericParam(vectors.get(index).isGenericParam())
                            .build()
            );

            calculateCartesianCombinationsRecursive(
                    vectors,
                    index + 1,
                    currentCombination,
                    combinations
            );

            currentCombination.remove(currentCombination.size() - 1);
        }
    }
}
