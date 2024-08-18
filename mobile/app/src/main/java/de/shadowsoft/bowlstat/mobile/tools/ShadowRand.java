package de.shadowsoft.bowlstat.mobile.tools;

import java.math.RoundingMode;
import java.text.NumberFormat;
import java.util.Random;

public class ShadowRand {

    public static Random rnd = new Random();

    public static int intRand(int min, int max) {
        return rnd.nextInt(max - min) + min;
    }

    public static float floatRand(float min, float max) {
        return floatRand(min, max, -1);
    }

    public static float floatRand(float min, float max, int precision) {
        if (precision < 0) {
            return rnd.nextFloat() * (max - min) + min;
        } else {
//            NumberFormat formatter = NumberFormat.getInstance();
//            formatter.setMaximumFractionDigits(precision);
//            formatter.setMinimumFractionDigits(precision);
//            formatter.setRoundingMode(RoundingMode.HALF_UP);
//            return Float.parseFloat(formatter.format(rnd.nextFloat() * (max - min) + min));
            float value = rnd.nextFloat() * (max - min) + min;
            return (float) Math.round(value * Math.pow(10, precision)) / (float) Math.pow(10, precision);
        }
    }

}
