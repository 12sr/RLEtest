package com.americanproducts.f4dualcontrol.data;

import com.americanproducts.f4dualcontrol.BuildConfig;

public class AppConst {

    public static final boolean SHOW_DEMO = false;
    public static final String CONTACT_US = "https://www.firestoneairide.com/contact-us/";

    public static String BROADCAST_DEVICE_DISCONNECTED = BuildConfig.APPLICATION_ID + ".fcm_message";
    public static String BROADCAST_COMPRESSOR_OVERRUN_FAULT = BuildConfig.APPLICATION_ID + ".compressor_overrun";

    public static String BROADCAST_TANK_MODE_ON = BuildConfig.APPLICATION_ID + ".tank_mode_on";
    public static String BROADCAST_LEFT_PRESSURE_CHANGED = BuildConfig.APPLICATION_ID + ".left_pressure_changed";
    public static String BROADCAST_RIGHT_PRESSURE_CHANGED = BuildConfig.APPLICATION_ID +".right_pressure_changed";
    public static String BROADCAST_DATA_PRESSURE = "data_pressure";
    public static String BROADCAST_DATA_TANK_MODE = "tank_mode";
    public static String BROADCAST_DATA_COMPRESSOR_FAULT = "compressor_fault_value";

    public static String BROADCAST_DISCONNECT = BuildConfig.APPLICATION_ID + ".disconnect";

    public static String BROADCAST_FIRMWARE_UPDATED = BuildConfig.APPLICATION_ID + ".firmware_updated";
}
