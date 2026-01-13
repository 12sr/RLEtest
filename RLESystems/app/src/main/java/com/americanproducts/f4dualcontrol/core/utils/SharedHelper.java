package com.americanproducts.f4dualcontrol.core.utils;

import com.orhanobut.hawk.Hawk;
import com.americanproducts.f4dualcontrol.core.enums.UnitType;

public class SharedHelper {

    private static String LOCATION_PERMISSION_ASKED = "location_permission_asked";
    private static String BLUETOOTH_PERMISSION_ASKED = "bluetooth_permission_asked";

    private static String DEVICE_MAC = "device_mac";
    private static String PRESS_UNIT = "press_unit";

    private static String SKIPPED_FIRMWARE_VERSION = "skipped_firmware_version";
    private static String OTA_SKIPPED = "ota_skipped";

    private static String HW_ERROR_SKIPPED = "hw_error_skipped";

    public void setLocationPermissionAsked(boolean deniedFirstTime){
        Hawk.put(LOCATION_PERMISSION_ASKED, deniedFirstTime);
    }

    public boolean isLocationPermissionAsked(){
        return Hawk.get(LOCATION_PERMISSION_ASKED, false);
    }

    public void setBluetoothPermissionAsked (boolean value) {
        Hawk.put(BLUETOOTH_PERMISSION_ASKED, value);
    }

    public boolean isBluetoothPermissionAsked() {
        return Hawk.get(BLUETOOTH_PERMISSION_ASKED, false);
    }


    public void setDeviceMac(String mac) {
        Hawk.put(DEVICE_MAC, mac);
    }

    public String getDeviceMac() {
        return Hawk.get(DEVICE_MAC, "");
    }

    public String getCurrentUnit() {
        return Hawk.get(PRESS_UNIT, UnitType.PSI.getType());
    }

    public void setCurrentUnit(String unit) {
        Hawk.put(PRESS_UNIT, unit);
    }

    public void setOtaSkipped(String mac, boolean value) {
        Hawk.put(OTA_SKIPPED + "_" + mac, value);
    }

    public boolean isOtaSkipped(String mac) {
        return Hawk.get(OTA_SKIPPED + "_" + mac, false);
    }

    public void setHWErrorSkipped(String mac, boolean value) {
        Hawk.put(HW_ERROR_SKIPPED + "_" + mac, value);
    }

    public boolean isHWErrorSkipped(String mac) {
        return Hawk.get(HW_ERROR_SKIPPED + "_" + mac, false);
    }

    public void setSkippedFirmwareVersion(String mac, int fwVersion) {
        Hawk.put(SKIPPED_FIRMWARE_VERSION + "_" + mac, fwVersion);
    }

    public int getSkippedFirmwareVersion(String mac) {
        return Hawk.get(SKIPPED_FIRMWARE_VERSION + "_" + mac, 0);
    }

    public void removeOTAReference(String mac) {
        Hawk.delete(HW_ERROR_SKIPPED + "_" + mac);
        Hawk.delete(SKIPPED_FIRMWARE_VERSION + "_" + mac);
        Hawk.delete(OTA_SKIPPED + "_" + mac);
    }
}
