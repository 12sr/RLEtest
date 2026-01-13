package com.americanproducts.f4dualcontrol.core.utils;

import android.text.TextUtils;


import java.nio.ByteBuffer;
import java.nio.ByteOrder;
import java.nio.charset.StandardCharsets;

public class ByteUtil {

    public static final int VAR_CONFIG_RESET_HOURS = 91;
    public static final int VAR_CONFIG_SENSITIVITY_LEVEL = 88;


    public static final int VAR_CONFIG_SPRING_MODE = 21;

    public static int byteToInt32(byte[] data) {
        ByteBuffer tmp = ByteBuffer.wrap(data);
        tmp.order(ByteOrder.LITTLE_ENDIAN);
        return tmp.getInt();
    }

    public static int byteToInt16(byte[] data) {
        ByteBuffer tmp = ByteBuffer.wrap(data);
        tmp.order(ByteOrder.LITTLE_ENDIAN);
        return tmp.getShort();
    }

    public static int byteToInt8(byte data) {
        return data & 0xFF;

    }

    public static byte[] intToByteArray(int data, int length) {
        byte[] b = new byte[length];

        for (int i = 0; i < length; i++) {
            if (i == 0) {
                b[0] = (byte) (data & 0xFF);
            }else {
                b[i] = (byte) ((data >> (8 * i)) & 0xFF);
            }
        }

        return b;
    }

    public static byte[] generateMemoryName(String name) {
        if (TextUtils.isEmpty(name))
            return new byte[0x08];

        byte[] nameArray = name.getBytes();
        byte[] result = new byte[1 + nameArray.length];
        result[0] = 0x08;

        for (int i = 0; i < nameArray.length; i++) {
            result[i+1] = nameArray[i];
        }

        return result;
    }

    public static String parseMemoryName(byte[] data) {
        if (data.length <= 2)
            return "";

        byte[] result = new byte[data.length - 2];
        System.arraycopy(data, 2, result, 0, result.length);

        return new String(result, StandardCharsets.UTF_8);
    }

    public static byte[] generateDateTimeData() {
        String date = DateUtil.convertMilliToDate(DateUtil.SYNC_TIME_FORMAT, System.currentTimeMillis());

        byte[] result = new byte[8];

        String[] split = date.split("-");
        if (split.length >= 6) {
            result[0] =  (byte) (Integer.parseInt(split[0]) & 0xFF);
            result[1] =  (byte) (Integer.parseInt(split[1]) & 0xFF);
            result[2] =  (byte) (Integer.parseInt(split[2]) & 0xFF);
            result[3] =  0x00;
            result[4] =  (byte) (Integer.parseInt(split[3]) & 0xFF);
            result[5] =  (byte) (Integer.parseInt(split[4]) & 0xFF);
            result[6] =  (byte) (Integer.parseInt(split[5]) & 0xFF);
            result[7] =  0x00;
        }

        return result;
    }
}
