package com.americanproducts.f4dualcontrol.ui.main;

import static com.americanproducts.f4dualcontrol.core.enums.UUIDType.CALIBRATION_VAR_CONFIG;
import static com.americanproducts.f4dualcontrol.core.enums.UUIDType.CONTROL_LEFT_P_SET_POINT;
import static com.americanproducts.f4dualcontrol.core.enums.UUIDType.CONTROL_M1_P_SET_POINT;
import static com.americanproducts.f4dualcontrol.core.enums.UUIDType.CONTROL_M2_P_SET_POINT;
import static com.americanproducts.f4dualcontrol.core.enums.UUIDType.CONTROL_RIGHT_P_SET_POINT;

import static com.americanproducts.f4dualcontrol.core.enums.UUIDType.CONTROL_TANK_MODE;
import static com.americanproducts.f4dualcontrol.core.enums.UUIDType.DIAGNOSTIC_CONTROLLER_INFO;
import static com.americanproducts.f4dualcontrol.core.enums.UUIDType.DIAGNOSTIC_FAULT;
import static com.americanproducts.f4dualcontrol.core.enums.UUIDType.STATUS_LEFT_P;
import static com.americanproducts.f4dualcontrol.core.enums.UUIDType.STATUS_RIGHT_P;
import static com.americanproducts.f4dualcontrol.core.enums.UUIDType.STATUS_SUP_P;

import android.bluetooth.BluetoothGatt;

import com.americanproducts.f4dualcontrol.core.utils.SharedHelper;
import com.blemate.blemaster.callback.BleGattCallback;
import com.blemate.blemaster.callback.BleMtuChangedCallback;
import com.blemate.blemaster.callback.BleNotifyCallback;
import com.blemate.blemaster.callback.BleReadCallback;
import com.blemate.blemaster.callback.BleScanCallback;
import com.blemate.blemaster.callback.BleWriteCallback;
import com.blemate.blemaster.data.BleDevice;
import com.blemate.blemaster.exception.BleException;
import com.americanproducts.f4dualcontrol.core.enums.UUIDType;
import com.americanproducts.f4dualcontrol.core.utils.BleUtil;
import com.americanproducts.f4dualcontrol.core.utils.ByteUtil;
import com.americanproducts.f4dualcontrol.data.device.ReadNotifyObject;
import com.americanproducts.f4dualcontrol.data.device.WriteObject;
import com.americanproducts.f4dualcontrol.ui.base.CoreViewModel;

import java.util.ArrayList;
import java.util.List;

import javax.inject.Inject;

import io.reactivex.Observable;
import io.reactivex.subjects.BehaviorSubject;

public class MainViewModel extends CoreViewModel {

    private BleUtil bleUtil;
    private SharedHelper sharedHelper;

    private BehaviorSubject<List<BleDevice>> scanResult = BehaviorSubject.create();
    private BehaviorSubject<BleDevice> deviceConnected = BehaviorSubject.create();
    private BehaviorSubject<Boolean> deviceDisconnected = BehaviorSubject.create();
    private BehaviorSubject<Boolean> connectFailed = BehaviorSubject.create();
    private BehaviorSubject<Boolean> showProgressDialog = BehaviorSubject.create();
    private BehaviorSubject<Float> rightPressureChanged = BehaviorSubject.create();
    private BehaviorSubject<Float> leftPressureChanged = BehaviorSubject.create();
    private BehaviorSubject<Float> supPressureChanged = BehaviorSubject.create();
    private BehaviorSubject<Float> leftTargetChanged = BehaviorSubject.create();
    private BehaviorSubject<Float> rightTargetChanged = BehaviorSubject.create();
    private BehaviorSubject<Integer> m1LeftPressure = BehaviorSubject.create();
    private BehaviorSubject<Integer> m1RightPressure = BehaviorSubject.create();
    private BehaviorSubject<String> m1Name = BehaviorSubject.create();
    private BehaviorSubject<Integer> m2LeftPressure = BehaviorSubject.create();
    private BehaviorSubject<Integer> m2RightPressure = BehaviorSubject.create();
    private BehaviorSubject<String> m2Name = BehaviorSubject.create();

    private BehaviorSubject<byte[]> faultValueChanged = BehaviorSubject.create();

    private BehaviorSubject<Integer> fwVersion = BehaviorSubject.create();
    private BehaviorSubject<Integer> hwVersion = BehaviorSubject.create();
    private BehaviorSubject<Boolean> isRemote = BehaviorSubject.create();

    private BehaviorSubject<Boolean> tankMode = BehaviorSubject.create();
    private BehaviorSubject<Integer> tankHigh = BehaviorSubject.create();
    private BehaviorSubject<Integer> tankLow = BehaviorSubject.create();

    private BehaviorSubject<Integer> pinCode = BehaviorSubject.create();
    private BehaviorSubject<byte[]> varConfig = BehaviorSubject.create();

    private BleDevice connectedDevice;
    private ArrayList<WriteObject> writeData = new ArrayList<>();
    private ArrayList<ReadNotifyObject> readNotifyData = new ArrayList<>();

    private boolean writing = false;
    private boolean reading = false;

    @Inject
    public MainViewModel(BleUtil bleUtil, SharedHelper sharedHelper) {
        this.bleUtil = bleUtil;
        this.sharedHelper = sharedHelper;
    }

    public Observable<List<BleDevice>> getScanResult() {
        return scanResult;
    }

    public void scan() {
        bleUtil.startScan(scanCallback);
    }

    public void connect(String mac) {
        bleUtil.connect(mac, connectCallback);
    }

    public void disconnect(BleDevice device) {
        bleUtil.disconnectDevice(device);
    }

    public void disconnectAll() {
        bleUtil.disconnectAllDevice();
    }

    public boolean isDeviceConnected() {
        return bleUtil.isConnected();
    }

    public void resetPin() {
        pinCode = BehaviorSubject.create();
    }

    public void writeTarget(int data, boolean isLeft) {
        int value = Math.min(data, 150) * 100;
        byte[] byteData = ByteUtil.intToByteArray(value, 4);

        UUIDType type = isLeft ? UUIDType.CONTROL_LEFT_P_SET_POINT : UUIDType.CONTROL_RIGHT_P_SET_POINT;

        WriteObject writeObject = new WriteObject(type, byteData);

        addWriteData(writeObject);
    }

    public void addWriteData(WriteObject writeObject) {
        writeData.add(writeObject);

        write();
    }

    public void readSpringMode() {
        byte[] idB = ByteUtil.intToByteArray(ByteUtil.VAR_CONFIG_SPRING_MODE, 2);
        addWriteData(new WriteObject(UUIDType.CALIBRATION_VAR_CONFIG, idB));
    }

    public void readSensitivityLevel() {
        byte[] idB = ByteUtil.intToByteArray(ByteUtil.VAR_CONFIG_SENSITIVITY_LEVEL, 2);
        addWriteData(new WriteObject(UUIDType.CALIBRATION_VAR_CONFIG, idB));
    }

    public void addReadNotifyData(ReadNotifyObject readNotifyObject) {
        readNotifyData.add(readNotifyObject);
        readNotify();
    }

    private void initRead(){
        addReadNotifyData(new ReadNotifyObject(STATUS_LEFT_P, ReadNotifyObject.DataType.READ));
        addReadNotifyData(new ReadNotifyObject(STATUS_RIGHT_P, ReadNotifyObject.DataType.READ));
        addReadNotifyData(new ReadNotifyObject(STATUS_SUP_P, ReadNotifyObject.DataType.READ));

        addReadNotifyData(new ReadNotifyObject(CONTROL_LEFT_P_SET_POINT, ReadNotifyObject.DataType.READ));
        addReadNotifyData(new ReadNotifyObject(CONTROL_RIGHT_P_SET_POINT, ReadNotifyObject.DataType.READ));

        addReadNotifyData(new ReadNotifyObject(CONTROL_M1_P_SET_POINT, ReadNotifyObject.DataType.READ));
        addReadNotifyData(new ReadNotifyObject(CONTROL_M2_P_SET_POINT, ReadNotifyObject.DataType.READ));
        addReadNotifyData(new ReadNotifyObject(DIAGNOSTIC_FAULT, ReadNotifyObject.DataType.READ));
      //  addReadNotifyData(new ReadNotifyObject(DIAGNOSTIC_CONTROLLER_INFO, ReadNotifyObject.DataType.READ));
        addReadNotifyData(new ReadNotifyObject(CONTROL_TANK_MODE, ReadNotifyObject.DataType.READ));
    }

    private void initNotify() {
        //notify
        addReadNotifyData(new ReadNotifyObject(STATUS_LEFT_P, ReadNotifyObject.DataType.NOTIFY));
        addReadNotifyData(new ReadNotifyObject(STATUS_RIGHT_P, ReadNotifyObject.DataType.NOTIFY));
        addReadNotifyData(new ReadNotifyObject(STATUS_SUP_P, ReadNotifyObject.DataType.NOTIFY));
        addReadNotifyData(new ReadNotifyObject(CONTROL_LEFT_P_SET_POINT, ReadNotifyObject.DataType.NOTIFY));
        addReadNotifyData(new ReadNotifyObject(CONTROL_RIGHT_P_SET_POINT, ReadNotifyObject.DataType.NOTIFY));
        addReadNotifyData(new ReadNotifyObject(CONTROL_M1_P_SET_POINT, ReadNotifyObject.DataType.NOTIFY));
        addReadNotifyData(new ReadNotifyObject(CONTROL_M2_P_SET_POINT, ReadNotifyObject.DataType.NOTIFY));
        addReadNotifyData(new ReadNotifyObject(DIAGNOSTIC_FAULT, ReadNotifyObject.DataType.NOTIFY));
        addReadNotifyData(new ReadNotifyObject(CONTROL_TANK_MODE, ReadNotifyObject.DataType.NOTIFY));
    }

    private void readNotify() {
        if (connectedDevice == null || readNotifyData.size() == 0) {
            reading = false;
            readNotifyData.clear();
            return;
        }

        if (reading)
            return;

        reading = true;

        ReadNotifyObject readNotifyObject = readNotifyData.get(0);
        if (readNotifyObject.getDataType() == ReadNotifyObject.DataType.READ){
            bleUtil.read(connectedDevice, readNotifyObject.getType(), new BleReadCallback() {
                @Override
                public void onReadSuccess(byte[] data) {
                    reading = false;

                    switch (readNotifyObject.getType()) {
                        case STATUS_LEFT_P:
                            leftPressureChanged.onNext(ByteUtil.byteToInt32(data) / 100f);
                            break;

                        case STATUS_RIGHT_P:
                            rightPressureChanged.onNext(ByteUtil.byteToInt32(data) / 100f);
                            break;

                        case STATUS_SUP_P:
                            supPressureChanged.onNext(ByteUtil.byteToInt32(data) / 100f);
                            break;

                        case CONTROL_LEFT_P_SET_POINT:
                            leftTargetChanged.onNext(ByteUtil.byteToInt32(data) / 100f);
                            break;

                        case CONTROL_RIGHT_P_SET_POINT:
                            rightTargetChanged.onNext(ByteUtil.byteToInt32(data) / 100f);
                            break;

                        case CONTROL_M1_P_SET_POINT:
                            parseMemoryInfo(true, data);
                            break;

                        case CONTROL_M2_P_SET_POINT:
                            parseMemoryInfo(false, data);
                            break;

                        case DIAGNOSTIC_FAULT:
                            faultValueChanged.onNext(data);
                            break;

                        case CONTROL_TANK_MODE:
                            tankMode.onNext(ByteUtil.byteToInt8(data[0]) == 1);
                            break;

                        case CONTROL_BLE_PIN_SETTINGS:
                            if (data.length > 0) {
                                pinCode.onNext(ByteUtil.byteToInt32(data));
                            }else {
                                pinCode.onNext(-1);
                            }
                            break;

                        case CALIBRATION_VAR_CONFIG:
                            varConfig.onNext(data);
                            break;

                    }
                    readNotifyData.remove(0);
                    readNotify();
                }

                @Override
                public void onReadFailure(BleException exception) {
                    reading = false;
                    readNotifyData.remove(0);
                    readNotify();
                }
            });
        }else if (readNotifyObject.getDataType() == ReadNotifyObject.DataType.NOTIFY){
            bleUtil.notify(connectedDevice, readNotifyObject.getType(), new BleNotifyCallback() {
                @Override
                public void onNotifySuccess() {
                    reading = false;
                    readNotifyData.remove(0);
                    readNotify();
                }

                @Override
                public void onNotifyFailure(BleException exception) {
                    reading = false;
                    readNotifyData.remove(0);
                    readNotify();
                }

                @Override
                public void onCharacteristicChanged(byte[] data) {
                    switch (readNotifyObject.getType()) {
                        case STATUS_LEFT_P:
                            leftPressureChanged.onNext(ByteUtil.byteToInt32(data) / 100f);
                            break;

                        case STATUS_RIGHT_P:
                            rightPressureChanged.onNext(ByteUtil.byteToInt32(data) / 100f);
                            break;

                        case STATUS_SUP_P:
                            supPressureChanged.onNext(ByteUtil.byteToInt32(data) / 100f);
                            break;

                        case CONTROL_LEFT_P_SET_POINT:
                            leftTargetChanged.onNext(ByteUtil.byteToInt32(data) / 100f);
                            break;

                        case CONTROL_RIGHT_P_SET_POINT:
                            rightTargetChanged.onNext(ByteUtil.byteToInt32(data) / 100f);
                            break;

                        case CONTROL_M1_P_SET_POINT:
                            parseMemoryInfo(true, data);
                            break;

                        case CONTROL_M2_P_SET_POINT:
                            parseMemoryInfo(false, data);
                            break;

                        case DIAGNOSTIC_FAULT:
                            faultValueChanged.onNext(data);
                            break;

                        case CONTROL_TANK_MODE:
                            tankMode.onNext(ByteUtil.byteToInt8(data[0]) == 1);
                            break;
                    }
                }
            });
        }
    }

    private void write() {
        if (connectedDevice == null || writeData.size() == 0) {
            writing = false;
            writeData.clear();
            return;
        }

        if (writing)
            return;

        writing = true;
        bleUtil.writeData(connectedDevice, writeData.get(0).getType(), writeData.get(0).getData(), new BleWriteCallback() {
            @Override
            public void onWriteSuccess(int current, int total, byte[] justWrite) {
                writing = false;

                if (writeData.get(0).getType() == CALIBRATION_VAR_CONFIG && justWrite.length == 2)
                    addReadNotifyData(new ReadNotifyObject(UUIDType.CALIBRATION_VAR_CONFIG, ReadNotifyObject.DataType.READ));

                writeData.remove(0);

                write();
            }

            @Override
            public void onWriteFailure(BleException exception) {
                writing = false;
                writeData.remove(0);
                write();
            }
        });
    }

    private void parseMemoryInfo(boolean isM1, byte[] data) {
        if (data.length <= 2)
            return;

        if (isM1) {
            m1LeftPressure.onNext(ByteUtil.byteToInt8(data[0]));
            m1RightPressure.onNext(ByteUtil.byteToInt8(data[1]));
            m1Name.onNext(ByteUtil.parseMemoryName(data));
        }else {
            m2LeftPressure.onNext(ByteUtil.byteToInt8(data[0]));
            m2RightPressure.onNext(ByteUtil.byteToInt8(data[1]));
            m2Name.onNext(ByteUtil.parseMemoryName(data));
        }
    }

    public String getMacAddress() {
        if (connectedDevice != null) {
            return connectedDevice.getMac();
        }

        return "";
    }

    public Observable<BleDevice> deviceConnected() {
        return deviceConnected;
    }

    public Observable<Boolean> deviceDisconnected() {
        return deviceDisconnected;
    }

    public Observable<Boolean> connectFailed() {
        return connectFailed;
    }

    public Observable<Boolean> showProgressDialog() {
        return showProgressDialog;
    }

    public Observable<Float> leftTargetChanged() {
        return leftTargetChanged;
    }

    public Observable<Float> rightTargetChanged() {
        return rightTargetChanged;
    }

    public Observable<Float> leftPressureChanged() {
        return leftPressureChanged;
    }

    public Observable<Float> rightPressureChanged() {
        return rightPressureChanged;
    }

    public Observable<Float> supPressureChanged() {
        return supPressureChanged;
    }

    //memory
    public Observable<Integer> m1LeftPressureChanged() {
        return m1LeftPressure;
    }

    public Observable<Integer> m1RightPressureChanged() {
        return m1RightPressure;
    }

    public Observable<String> m1NameChanged() {
        return m1Name;
    }

    public Observable<Integer> m2LeftPressureChanged() {
        return m2LeftPressure;
    }

    public Observable<Integer> m2RightPressureChanged() {
        return m2RightPressure;
    }

    public Observable<String> m2NameChanged() {
        return m2Name;
    }

    public Observable<byte[]> faultChanged() {
        return faultValueChanged;
    }

    public Observable<Integer> getFWVersion() {
        return fwVersion;
    }

    public Observable<Integer> getHWVersion() {
        return hwVersion;
    }

    public Observable<Integer> getPinCode() {
        return pinCode;
    }

    public Observable<Boolean> tankModeChanged() {
        return tankMode;
    }

    public Observable<Boolean> isRemote() {
        return isRemote;
    }

    public Observable<byte[]> varDataChanged() {
        return varConfig;
    }


    public boolean getRemoteValue() {
        return isRemote.getValue();
    }

    private void syncDateTime(BleDevice device) {
        bleUtil.writeData(device, UUIDType.CALIBRATION_DATE_TIME_SYNC, ByteUtil.generateDateTimeData(), new BleWriteCallback() {
            @Override
            public void onWriteSuccess(int current, int total, byte[] justWrite) {
                setMtu();
            }

            @Override
            public void onWriteFailure(BleException exception) {
                setMtu();
            }
        });
    }

    private void setMtu() {
        if (connectedDevice == null)
            return;

        bleUtil.setMtu(connectedDevice, 516, new BleMtuChangedCallback() {
            @Override
            public void onSetMTUFailure(BleException exception) {
                //read controller version, hw, fw version first
                readControllerInfo();
            }

            @Override
            public void onMtuChanged(int mtu) {
                //read controller version, hw, fw version first
                readControllerInfo();
            }
        });
    }

    private void readControllerInfo() {
        if (connectedDevice == null)
            return;

        bleUtil.read(connectedDevice, UUIDType.DIAGNOSTIC_CONTROLLER_INFO, new BleReadCallback() {
            @Override
            public void onReadSuccess(byte[] data) {

                if (data.length < 8) {
                    disconnectAll();
                    return;
                }

                byte[] fw = new byte[4];
                byte[] hw = new byte[4];

                System.arraycopy(data, 0, fw, 0, 4);
                System.arraycopy(data, 4, hw, 0, 4);

                fwVersion.onNext(ByteUtil.byteToInt32(fw));
                hwVersion.onNext(ByteUtil.byteToInt32(hw));

                boolean remote = false;

                if (data.length > 8) {
                    byte controllerByte = data[8];
                    remote = controllerByte == 0x04;
                }

                if (!remote) {
//                    sharedHelper.setDeviceMac(connectedDevice.getMac());
                    initRead();
                    initNotify();
                }

                isRemote.onNext(remote);

            }

            @Override
            public void onReadFailure(BleException e) {
                disconnectAll();
            }
        });
    }

    private final BleGattCallback connectCallback = new BleGattCallback() {
        @Override
        public void onStartConnect() {
            showProgressDialog.onNext(true);
        }

        @Override
        public void onConnectFail(BleDevice bleDevice, BleException exception) {
            connectFailed.onNext(true);
            showProgressDialog.onNext(false);
        }

        @Override
        public void onConnectSuccess(BleDevice bleDevice, BluetoothGatt gatt, int status) {
            connectedDevice = bleDevice;
            // debug try to fix reconnection
            //sharedHelper.setDeviceMac(bleDevice.getMac());
            deviceConnected.onNext(bleDevice);
            deviceDisconnected.onNext(false);
            showProgressDialog.onNext(false);
            isRemote.onNext(false);
            writeData.clear();
            readNotifyData.clear();
            writing = false;
            reading = false;
            //add rssi notify
            syncDateTime(bleDevice);
        }

        @Override
        public void onDisConnected(boolean isActiveDisConnected, BleDevice device, BluetoothGatt gatt, int status) {
            connectedDevice = null;
            deviceDisconnected.onNext(true);
            showProgressDialog.onNext(false);
            isRemote.onNext(false);
            writing = false;
            reading = false;
            writeData.clear();
            readNotifyData.clear();
        }
    };

    private final BleScanCallback scanCallback = new BleScanCallback() {
        @Override
        public void onScanFinished(List<BleDevice> scanResultList) {
            scanResult.onNext(scanResultList);
            showProgressDialog.onNext(false);
        }

        @Override
        public void onScanStarted(boolean success) {
            showProgressDialog.onNext(true);
        }

        @Override
        public void onScanning(BleDevice bleDevice) {
        }
    };
}
