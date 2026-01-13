package com.americanproducts.f4dualcontrol.core.utils;

import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.Date;

public class DateUtil {

    public static final String DATE_FORMAT_YYMMDD = "yyyyMMdd_HH:mm:ss";

    public static final String SYNC_TIME_FORMAT = "yy-MM-dd-HH-mm-ss";

    public static String convertDateFormat(String source, String inputFormat, String outputFormat){
        SimpleDateFormat inputFormatter = new SimpleDateFormat(inputFormat);
        SimpleDateFormat outputFormatter = new SimpleDateFormat(outputFormat);

        try {
            Date inputDate = inputFormatter.parse(source);
            return outputFormatter.format(inputDate);
        }catch (Exception e) {
            return "";
        }
    }

    public static long convertDateStrToMilliseconds(String source, String inputFormat){
        SimpleDateFormat inputFormatter = new SimpleDateFormat(inputFormat);

        try {
            Date inputDate = inputFormatter.parse(source);
            return inputDate.getTime();
        }catch (Exception e) {
            return 0L;
        }
    }

    public static String convertMilliToDate(String dateFormat, long milliseconds){
        SimpleDateFormat formatter = new SimpleDateFormat(dateFormat);
        Calendar calendar = Calendar.getInstance();
        calendar.setTimeInMillis(milliseconds);
        return formatter.format(calendar.getTime());
    }
}
