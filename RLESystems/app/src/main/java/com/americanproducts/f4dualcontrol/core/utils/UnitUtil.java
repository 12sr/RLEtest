package com.americanproducts.f4dualcontrol.core.utils;

import com.americanproducts.f4dualcontrol.core.enums.UnitType;

import java.text.NumberFormat;

public class UnitUtil {

    private static float psiToBar = 0.0689475729f;
    private static float psiToKpa = 6.89475729f;

    public static float convertPSItoOther(float psiValue, String unit) {
        if (psiValue == 0)
            return 0;

        if (unit.equals(UnitType.BAR.getType())) {
            return psiValue * psiToBar;
        }

        if (unit.equals(UnitType.KPA.getType())) {
            return psiValue * psiToKpa;
        }

        return psiValue;
    }

    public static float convertValueToPSI(float value, String unit) {
        if (value == 0)
            return 0;

        if (unit.equals(UnitType.BAR.getType())) {
            return value / psiToBar;
        }

        if (unit.equals(UnitType.KPA.getType())) {
            return value / psiToKpa;
        }

        return value;
    }
//    public static float showTwoDigit(float value) {
//        if (value == Math.round(value))
//            return Math.round(value);
//
//        return Math.round(100 * value) / 100f;
//    }

    public static String showTwoDigit(float val, boolean isPSI) {
        String result;

        NumberFormat amountFormat = NumberFormat.getInstance();
        amountFormat.setMinimumFractionDigits(0);
        amountFormat.setMaximumFractionDigits(isPSI ? 0 : 2);
        amountFormat.setGroupingUsed(false);

        result =  amountFormat.format(val);

        return result;
    }

    public static float getTwoDigitFormat(float val, boolean isPSI) {
        String floatStr = showTwoDigit(val, isPSI);
        return Float.parseFloat(floatStr);
    }

    public static int getPressureMaxValue(String unit) {
        if (unit.equals(UnitType.BAR.getType())) {
            return 12;
        }

        if (unit.equals(UnitType.KPA.getType())) {
            return 1200;
        }

        return 150;
    }

    public static float convertSecondsToHours(int seconds) {
        return Math.round(seconds / 360f)  / 10f;
    }
}
