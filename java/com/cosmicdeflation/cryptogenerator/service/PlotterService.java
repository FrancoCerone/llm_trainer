package com.cosmicdeflation.cryptogenerator.service;

import com.googlecode.charts4j.Color;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public interface PlotterService {
    String drawGraph(double[] mainArray, String title);

    String drawGraph(double[] mainArray, List<double[]> otherArraysList, String title);

    String drawGraph(double[] mainArray, List<double[]> otherArraysList, String title, List<Color> colorsList);

    String drawGraph(double[] mainArray, List<double[]> otherArraysList, String title, List<Color> colorsList, List<String> nameList);

    String drawGraph(boolean normalizeValue, double[] mainArray, List<double[]> otherArraysList, String title, List<Color> colorsList, List<String> nameList);


    double getMinNumber(double[] assetArray);

    double getMaxNumber(double[] assetArray);

    double[] normalizeValues(boolean normalizeValue, double min, double[] array, double max);
}
