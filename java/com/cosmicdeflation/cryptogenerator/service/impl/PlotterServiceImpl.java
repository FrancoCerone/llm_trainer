package com.cosmicdeflation.cryptogenerator.service.impl;

import com.cosmicdeflation.cryptogenerator.service.ColorUtilService;
import com.cosmicdeflation.cryptogenerator.service.PlotterService;
import com.googlecode.charts4j.*;
import lombok.extern.java.Log;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.ThreadLocalRandom;
import java.util.stream.IntStream;

@Component
@Log
public class PlotterServiceImpl implements PlotterService {

    ColorUtilService colorUtil = new ColorUtilServiceImpl();

    @Override
    public String drawGraph(double[] mainArray, String title) {
        List<double[]> emptyList = new ArrayList<>();
        return drawGraph(true, mainArray, emptyList, title, List.of(Color.GREEN), null);
    }

    @Override
    public String drawGraph(double[] mainArray, List<double[]> otherArraysList, String title) {
        return drawGraph(true, mainArray, otherArraysList, title, null, null);
    }

    @Override
    public String drawGraph(double[] mainArray, List<double[]> otherArraysList, String title, List<Color> colorsList) {
        return drawGraph(true, mainArray, otherArraysList, title, colorsList, null);
    }

    public String drawGraph(double[] mainArray, List<double[]> otherArraysList, String title, List<Color> colorsList, List<String> nameList) {
        return drawGraph(true, mainArray, otherArraysList, title, colorsList, nameList);
    }

    @Override
    public String drawGraph(boolean normalizeValue, double[] mainArray, List<double[]> otherArraysList, String title, List<Color> colorsList, List<String> nameList) {

        double min = getMinNumber(mainArray);
        double max = getMaxNumber(mainArray);

        double[] normalizedMainArray = normalizeValues(normalizeValue, min, mainArray, max);

        List<double[]> normalizedOtherArraysList = new ArrayList<>();
        if (otherArraysList != null) {
            for (double[] doubles : otherArraysList) {
                normalizedOtherArraysList.add(normalizeValues(normalizeValue, min, doubles, max));
            }
        }
        List<Plot> plotList = createPlots(normalizedMainArray, normalizedOtherArraysList, colorsList);

        final LineChart chart = GCharts.newLineChart(plotList.toArray(new Plot[1]));
        String legend = createLegend(nameList, colorsList);
        chart.setTitle(legend.isEmpty() ? title : title + " " + legend);
        chart.setSize(720, 360);
        String chartUrl = buildChartUrl(chart);
        log.info("Graph: " + title + " available on url:\n\t " + chartUrl);

        return chartUrl;

    }

    private String createLegend(List<String> nameList, List<Color> colorsList) {
        String legend = "";
        if (nameList != null && !nameList.isEmpty()) {
            List<String> list = IntStream.range(0, nameList.size())
                    .mapToObj(i -> (colorsList != null && i < colorsList.size() && colorsList.get(i) != null ?
                            nameList.get(i) + " = " + colorsList.get(i) :
                            nameList.get(i)
                    )).toList();
            legend = list.toString();
        }
        return legend;
    }

    private static String buildChartUrl(LineChart chart) {
        return "https" + chart.toURLString().substring(4);
    }

    private List<Plot> createPlots(double[] normalizedMainArray, List<double[]> normalizedOtherArraysList, List<Color> colorsList) {
        List<Color> usedColor = new ArrayList<>();
        List<Plot> plotList = new ArrayList<>();
        final Plot mainPlot = Plots.newPlot(Data.newData(normalizedMainArray));
        mainPlot.setColor((colorsList != null && !colorsList.isEmpty()) ? colorsList.get(0) : colorUtil.getMainColor());
        plotList.add(mainPlot);
        for (int i = 0; i < normalizedOtherArraysList.size(); i++) {
            final Plot plot = Plots.newPlot(Data.newData(normalizedOtherArraysList.get(i)));
            Color color = buildColor(i + 1, colorsList, usedColor);
            plot.setColor(color);
            usedColor.add(color);
            plotList.add(plot);

        }
        return plotList;
    }

    private Color buildColor(int i, List<Color> colorsList, List<Color> usedColor) {
        List<Color> colors = colorUtil.getColorList();
        Color color;
        if (colorsList != null && colorsList.get(i) != null) {
            color = colorsList.get(i);
        } else {
            int randomNum = ThreadLocalRandom.current().nextInt(0, colorUtil.getColorList().size()) % colorUtil.getColorList().size();
            while (usedColor.contains(colors.get(randomNum))) {
                randomNum = ThreadLocalRandom.current().nextInt(0, colorUtil.getColorList().size()) % colorUtil.getColorList().size();
            }
            color = colors.get(randomNum);
        }
        return color;
    }


    @Override
    public double[] normalizeValues(boolean normalizeValue, double min, double[] array, double max) {
        if (normalizeValue) {
            double[] normalizedArray = new double[array.length];
            for (int i = 0; i < array.length; i++) {
                normalizedArray[i] = (array[i] - min) / (max - min) * 100;
            }
            return removeMaxValue(normalizedArray);
        } else {
            return removeMaxValue(array);
        }
    }

    private static double[] removeMaxValue(double[] normalizedArray) {
        // fixo un baco, in pratica se vale il massimo [100] ci sono dei problemi,
        // quindi gli tolgo l'1 %
        for (int i = 0; i < normalizedArray.length; i++) {
            if (normalizedArray[i] == 100d) {
                normalizedArray[i] = 99d;
            }
        }
        return normalizedArray;
    }

    @Override
    public double getMinNumber(double[] array) {
        double min = Double.MAX_VALUE;
        for (double d : array) {
            if (d < min) {
                min = d;
            }
        }
        return min;
    }


    @Override
    public double getMaxNumber(double[] calculateRsi) {
        double max = Double.MIN_VALUE;
        for (double d : calculateRsi) {
            if (d > max) {
                max = d;
            }
        }
        return max;
    }


}
