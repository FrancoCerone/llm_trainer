package com.cosmicdeflation.cryptogenerator.service.impl;

import com.cosmicdeflation.cryptogenerator.service.ColorUtilService;
import com.googlecode.charts4j.Color;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;

@Service
public class ColorUtilServiceImpl implements ColorUtilService {


    @Override
    public List<Color> getColorList() {

        List<Color> colors = new ArrayList<>();
        colors.add(Color.ALICEBLUE);
        colors.add(Color.AQUA);
        colors.add(Color.AQUAMARINE);
        colors.add(Color.AZURE);
        colors.add(Color.BEIGE);
        colors.add(Color.BISQUE);
        colors.add(Color.BLACK);
        colors.add(Color.BLANCHEDALMOND);
        colors.add(Color.BLUE);
        colors.add(Color.BLUEVIOLET);
        colors.add(Color.BROWN);
        colors.add(Color.BURLYWOOD);
        colors.add(Color.CADETBLUE);
        colors.add(Color.CHARTREUSE);
        colors.add(Color.CHOCOLATE);
        colors.add(Color.CORAL);
        colors.add(Color.CORNFLOWERBLUE);
        colors.add(Color.CORNSILK);
        colors.add(Color.CRIMSON);
        colors.add(Color.CYAN);
        colors.add(Color.DARKBLUE);
        colors.add(Color.DARKCYAN);
        colors.add(Color.DARKGOLDENROD);
        colors.add(Color.DARKGRAY);
        colors.add(Color.DARKGREEN);
        colors.add(Color.DARKKHAKI);
        colors.add(Color.DARKMAGENTA);
        colors.add(Color.DARKOLIVEGREEN);
        colors.add(Color.DARKORANGE);
        colors.add(Color.DARKORCHID);
        colors.add(Color.DARKSALMON);
        colors.add(Color.DARKSEAGREEN);
        colors.add(Color.DARKSLATEBLUE);
        colors.add(Color.DARKSLATEGRAY);
        colors.add(Color.DARKTURQUOISE);
        colors.add(Color.DARKVIOLET);
        colors.add(Color.DEEPPINK);
        colors.add(Color.DEEPSKYBLUE);
        colors.add(Color.DIMGRAY);

        return colors;
    }

    @Override
    public Color getMainColor() {
        return Color.DARKRED;
    }


}
