package com.americanproducts.f4dualcontrol.core.utils;

import android.text.TextUtils;

import com.blemate.blemaster.BleManager;
import com.blemate.blemaster.callback.BleGattCallback;
import com.blemate.blemaster.callback.BleIndicateCallback;
import com.blemate.blemaster.callback.BleMtuChangedCallback;
import com.blemate.blemaster.callback.BleNotifyCallback;
import com.blemate.blemaster.callback.BleReadCallback;
import com.blemate.blemaster.callback.BleRssiCallback;
import com.blemate.blemaster.callback.BleScanCallback;
import com.blemate.blemaster.callback.BleWriteCallback;
import com.blemate.blemaster.data.BleDevice;
import com.blemate.blemaster.data.BleScanState;
import com.blemate.blemaster.scan.BleScanRuleConfig;
import com.americanproducts.f4dualcontrol.core.enums.UUIDType;

import java.util.List;
import java.util.UUID;

public class BleUtil {

    private static final String DEVICE_NAME = "FIRESTONE";
    private static final String SCAN_SERVICE_UUID = "00001812-0000-1000-8000-00805f9b34fb";

    private static final String CONTROL_SERVICE_UUID = "60c54a65-5c42-4764-8385-3432bd918dd2";
    private static final String CONTROL_LEFT_P_SET_POINT_UUID = "3fbd838a-fcfe-40b2-933f-8b711705aff2";
    private static final String CONTROL_RIGHT_P_SET_POINT_UUID = "a77da9ee-76e2-42ad-808c-d41f15d12c06";
    private static final String CONTROL_SUP_P_SET_POINT_UUID = "db04747d-7932-4bef-b6c7-bae2090fce5d";
    private static final String CONTROL_AUX_P_SET_POINT_UUID = "02801b1e-7050-400c-9d08-2eb7512dd13b";
    private static final String CONTROL_AUX_P_START_STOP_UUID = "d067b1ae-e763-4983-8d5e-2d6cd6e14bfa";
    private static final String CONTROL_TANK_MODE_UUID = "76852ef9-0596-4969-888f-6c86ff8d6a0c";
    private static final String CONTROL_TANK_HIGH_UUID = "4c33067a-0ac4-4084-90a7-9c4f40588691";
    private static final String CONTROL_TANK_LOW_UUID = "adfa2f13-23f0-4a42-945d-df3b9358a1bb";
    private static final String CONTROL_M1_P_SET_POINT_UUID = "4494e4fd-c524-47bb-be61-b94622ffd94a";
    private static final String CONTROL_M2_P_SET_POINT_UUID = "41757121-ddf8-4609-8f4b-1a02cb03af1e";

    private static final String CONTROL_BLE_PIN_SETTINGS_UUID = "3062a78d-f595-4cc6-b58e-cf223eb56690";

    private static final String STATUS_SERVICE_UUID = "1039f02d-c2f4-46a9-a02a-49ec42299526";
    private static final String STATUS_LEFT_P_UUID = "9a2d22de-c8ec-4acf-a8f4-3b5aecf82e9d";
    private static final String STATUS_RIGHT_P_UUID = "270b0244-fc7b-4bc9-afba-a93ed03baf11";
    private static final String STATUS_SUP_P_UUID = "1388cb05-5fea-4e03-afd1-a00d7fa1d5df";
    private static final String STATUS_AUX_P_UUID = "40ef04b6-02be-4f66-b7c7-606db66d8c1b";
    private static final String STATUS_BATTERY_P_UUID = "b65ac320-06b6-4644-b4dc-d479f5ae1196";
    private static final String STATUS_COMP_VALVE_UUID = "7519e2b3-5da8-4744-b1f7-77b63816f3b3";

    private static final String STATUS_AUX_AUTO_SHUTOFF_UUID = "7af6fcc2-e9c9-493f-82d4-e1e62ad71d15";
    private static final String STATUS_ERROR_CODES_UUID = "";

    private static final String DIAGNOSTIC_SERVICE_UUID = "1638ce14-5b3f-4304-9156-a4577ad3f21f";
    private static final String DIAGNOSTIC_CONTROLLER_UUID = "dac40ff7-5c65-4964-8f44-c7dd65b7211a";
    private static final String DIAGNOSTIC_RAW_DATA_UUID = "";
    private static final String DIAGNOSTIC_DATA_LOG_UUID = "e3988df9-de8c-4e7d-a29f-7a3ccf278a8c";
    private static final String DIAGNOSTIC_ABNORMAL_LOG_UUID = "70e0fc96-4da6-4803-9873-d85fff9984d7";
    private static final String DIAGNOSTIC_FAST_LOG_UUID = "b7fcac01-a3e6-42de-a64a-62547cc5b569";
    private static final String DIAGNOSTIC_FAULT_UUID = "26716c6e-ce38-4aad-91a4-2ceda40dfe28";
    private static final String DIAGNOSTIC_HOUR_METER_UUID = "f2176bb1-4a63-4d8e-a4ba-5a5450471099";

    private static final String CALIBRATION_SERVICE_UUID = "f668f1ab-2faa-405e-b32a-55be29a4f0fd";
    private static final String CALIBRATION_RAW_DATA_UUID = "";
    private static final String CALIBRATION_VAR_CONFIG_UUID = "722789af-a2b4-43d8-a23b-cde00b5b11c1";
    private static final String CALIBRATION_DATE_TIME_SYNC_UUID = "30832609-a0c3-4b8f-9967-4c43d9359130";

    private static final String OTA_UPDATE_SERVICE_UUID = "3b79701d-8101-4dd1-8030-08d917c64be5";
    private static final String OTA_CONTROL_UUID = "dafd652b-04ca-4eb9-a79d-aa8b89d5cc4f";
    private static final String OTA_RAW_DATA_UUID = "62b0b3bf-4bde-4f9d-b07a-6ec3af55b233";

    private static final int SCAN_PERIOD = 3000;
    private BleManager bleManager;

    public BleUtil(BleManager bleManager) {
        this.bleManager = bleManager;
    }

    public void startScan(BleScanCallback scanCallback) {
        UUID[] serviceUUIDs = {UUID.fromString(SCAN_SERVICE_UUID)};
        String[] names= {DEVICE_NAME};

        BleScanRuleConfig scanRuleConfig = new BleScanRuleConfig.Builder()
                //.setServiceUuids(serviceUUIDs)
                .setDeviceName(true, names)
                .setDeviceMac("")
                .setAutoConnect(false)
                .setScanTimeOut(SCAN_PERIOD)
                .build();

        BleManager.getInstance().initScanRule(scanRuleConfig);

        bleManager.scan(scanCallback);
    }

    public BleDevice getConnectedDevice() {
        if (getAllConnectedDevices() != null && getAllConnectedDevices().size() > 0) {
            return getAllConnectedDevices().get(0);
        }

        return null;
    }

    public List<BleDevice> getAllConnectedDevices() {
        return bleManager.getAllConnectedDevice();
    }

    public void readRssi(BleDevice device, BleRssiCallback callback) {
        bleManager.readRssi(device, callback);
    }

    public void setMtu(BleDevice device, int mtu, BleMtuChangedCallback callback) {
        bleManager.setMtu(device, mtu, callback);
    }

    public boolean isConnected(String deviceMac) {
        if (TextUtils.isEmpty(deviceMac))
            return false;

        return bleManager.isConnected(deviceMac);
    }

    public boolean isConnected() {
        return bleManager.getAllConnectedDevice().size() > 0;
    }

    public void stopScan() {
        if (bleManager.getScanSate() != BleScanState.STATE_IDLE) {
            bleManager.cancelScan();
        }
    }

    public void connect(String macAddress, BleGattCallback gattCallback) {
        bleManager.connect(macAddress, gattCallback);
    }

    public void connect(BleDevice bleDevice, BleGattCallback gattCallback) {
        bleManager.connect(bleDevice, gattCallback);
    }

    public void writeData(BleDevice bleDevice, UUIDType type, byte[] data, BleWriteCallback callback) {
        bleManager.write(bleDevice, getServiceUuid(type), getCharacteristicUUID(type), data, false, callback);
    }

    public void notify(BleDevice bleDevice, UUIDType type, BleNotifyCallback callback) {
        bleManager.notify(bleDevice, getServiceUuid(type), getCharacteristicUUID(type), callback);
    }

    public void indicate(BleDevice bleDevice, UUIDType type, BleIndicateCallback callback) {
        bleManager.indicate(bleDevice, getServiceUuid(type), getCharacteristicUUID(type), callback);
    }

    public void read(BleDevice bleDevice, UUIDType type, BleReadCallback callback) {
        bleManager.read(bleDevice, getServiceUuid(type), getCharacteristicUUID(type), callback);
    }

    public void stopIndicate(BleDevice bleDevice, UUIDType type) {
        bleManager.stopIndicate(bleDevice,  getServiceUuid(type), getCharacteristicUUID(type));
    }

    public void stopNotify(BleDevice bleDevice, UUIDType type) {
        bleManager.stopNotify(bleDevice,  getServiceUuid(type), getCharacteristicUUID(type));
    }

    public void disconnectDevice(BleDevice bleDevice) {
        bleManager.disconnect(bleDevice);
    }

    public void disconnectAllDevice() {
        bleManager.disconnectAllDevice();
    }

    public void destroy() {
        bleManager.destroy();
    }

    public boolean isDeviceConnected(BleDevice bleDevice) {
        return bleManager.isConnected(bleDevice);
    }

    private String getCharacteristicUUID(UUIDType type) {
        switch (type) {
            case CONTROL_LEFT_P_SET_POINT:
                return CONTROL_LEFT_P_SET_POINT_UUID;

            case CONTROL_RIGHT_P_SET_POINT:
                return CONTROL_RIGHT_P_SET_POINT_UUID;

            case CONTROL_SUP_P_SET_POINT:
                return CONTROL_SUP_P_SET_POINT_UUID;

            case CONTROL_AUX_P_SET_POINT:
                return CONTROL_AUX_P_SET_POINT_UUID;

            case CONTROL_AUX_P_START_STOP:
                return CONTROL_AUX_P_START_STOP_UUID;

            case CONTROL_TANK_MODE:
                return CONTROL_TANK_MODE_UUID;

            case CONTROL_TANK_HIGH:
                return CONTROL_TANK_HIGH_UUID;

            case CONTROL_TANK_LOW:
                return CONTROL_TANK_LOW_UUID;

            case CONTROL_M1_P_SET_POINT:
                return CONTROL_M1_P_SET_POINT_UUID;

            case CONTROL_M2_P_SET_POINT:
                return CONTROL_M2_P_SET_POINT_UUID;

            case CONTROL_BLE_PIN_SETTINGS:
                return CONTROL_BLE_PIN_SETTINGS_UUID;

            case STATUS_LEFT_P:
                return STATUS_LEFT_P_UUID;

            case STATUS_RIGHT_P:
                return STATUS_RIGHT_P_UUID;

            case STATUS_SUP_P:
                return STATUS_SUP_P_UUID;

            case STATUS_AUX_P:
                return STATUS_AUX_P_UUID;

            case STATUS_BATTERY_P:
                return STATUS_BATTERY_P_UUID;

            case STATUS_COMP_VALVE_STAT:
                return STATUS_COMP_VALVE_UUID;

            case STATUS_AUX_AUTO_SHUTOFF:
                return STATUS_AUX_AUTO_SHUTOFF_UUID;

            case STATUS_ERROR_CODES:
                return STATUS_ERROR_CODES_UUID;

            case DIAGNOSTIC_CONTROLLER_INFO:
                return DIAGNOSTIC_CONTROLLER_UUID;

            case DIAGNOSTIC_RAW_DATA:
                return DIAGNOSTIC_RAW_DATA_UUID;

            case DIAGNOSTIC_DATA_LOG:
                return DIAGNOSTIC_DATA_LOG_UUID;

            case DIAGNOSTIC_FAST_LOG:
                return DIAGNOSTIC_FAST_LOG_UUID;

            case DIAGNOSTIC_ABNORMAL_LOG:
                return DIAGNOSTIC_ABNORMAL_LOG_UUID;

            case DIAGNOSTIC_FAULT:
                return DIAGNOSTIC_FAULT_UUID;

            case DIAGNOSTIC_HOUR_METER:
                return DIAGNOSTIC_HOUR_METER_UUID;

            case CALIBRATION_RAW_DATA:
                return CALIBRATION_RAW_DATA_UUID;

            case CALIBRATION_VAR_CONFIG:
                return CALIBRATION_VAR_CONFIG_UUID;

            case CALIBRATION_DATE_TIME_SYNC:
                return CALIBRATION_DATE_TIME_SYNC_UUID;

            case OTA_CONTROL:
                return OTA_CONTROL_UUID;

            case OTA_RAW_DATA:
                return OTA_RAW_DATA_UUID;

        }

        return CONTROL_SERVICE_UUID;
    }

    private String getServiceUuid (UUIDType type) {
        switch (type) {
            case CONTROL_LEFT_P_SET_POINT:
            case CONTROL_RIGHT_P_SET_POINT:
            case CONTROL_SUP_P_SET_POINT:
            case CONTROL_AUX_P_SET_POINT:
            case CONTROL_AUX_P_START_STOP:
            case CONTROL_TANK_MODE:
            case CONTROL_TANK_HIGH:
            case CONTROL_TANK_LOW:
            case CONTROL_M1_P_SET_POINT:
            case CONTROL_M2_P_SET_POINT:
            case CONTROL_BLE_PIN_SETTINGS:
                return CONTROL_SERVICE_UUID;

            case STATUS_LEFT_P:
            case STATUS_RIGHT_P:
            case STATUS_SUP_P:
            case STATUS_AUX_P:
            case STATUS_BATTERY_P:
            case STATUS_ERROR_CODES:
            case STATUS_COMP_VALVE_STAT:
            case STATUS_AUX_AUTO_SHUTOFF:
                return STATUS_SERVICE_UUID;

            case DIAGNOSTIC_CONTROLLER_INFO:
            case DIAGNOSTIC_RAW_DATA:
            case DIAGNOSTIC_DATA_LOG:
            case DIAGNOSTIC_FAST_LOG:
            case DIAGNOSTIC_ABNORMAL_LOG:
            case DIAGNOSTIC_FAULT:
            case DIAGNOSTIC_HOUR_METER:
                return DIAGNOSTIC_SERVICE_UUID;

            case CALIBRATION_RAW_DATA:
            case CALIBRATION_VAR_CONFIG:
            case CALIBRATION_DATE_TIME_SYNC:
                return CALIBRATION_SERVICE_UUID;

            case OTA_CONTROL:
            case OTA_RAW_DATA:
                return OTA_UPDATE_SERVICE_UUID;

        }

        return CONTROL_SERVICE_UUID;
    }
}
