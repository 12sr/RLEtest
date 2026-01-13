package com.americanproducts.f4dualcontrol.ui.main.status;

import static com.americanproducts.f4dualcontrol.core.enums.UUIDType.CALIBRATION_VAR_CONFIG;
import static com.americanproducts.f4dualcontrol.core.enums.UUIDType.DIAGNOSTIC_CONTROLLER_INFO;
import static com.americanproducts.f4dualcontrol.core.enums.UUIDType.DIAGNOSTIC_HOUR_METER;
import static com.americanproducts.f4dualcontrol.core.enums.UUIDType.STATUS_BATTERY_P;
import static com.americanproducts.f4dualcontrol.core.enums.UUIDType.STATUS_COMP_VALVE_STAT;

import android.os.Handler;

import com.americanproducts.f4dualcontrol.core.enums.UUIDType;
import com.blemate.blemaster.callback.BleNotifyCallback;
import com.blemate.blemaster.callback.BleReadCallback;
import com.blemate.blemaster.callback.BleRssiCallback;
import com.blemate.blemaster.callback.BleWriteCallback;
import com.blemate.blemaster.data.BleDevice;
import com.blemate.blemaster.exception.BleException;
import com.americanproducts.f4dualcontrol.core.utils.BleUtil;
import com.americanproducts.f4dualcontrol.core.utils.ByteUtil;
import com.americanproducts.f4dualcontrol.data.device.ReadNotifyObject;
import com.americanproducts.f4dualcontrol.data.device.WriteObject;
import com.americanproducts.f4dualcontrol.ui.base.CoreViewModel;

import java.util.ArrayList;

import javax.inject.Inject;

import io.reactivex.Observable;
import io.reactivex.subjects.BehaviorSubject;

public class DiagnosticViewModel extends CoreViewModel {

    private BleUtil bleUtil;
    private BleDevice connectedDevice;
    private boolean writing = false;
    private boolean reading = false;
    private ArrayList<WriteObject> writeData = new ArrayList<>();
    private ArrayList<ReadNotifyObject> readNotifyData = new ArrayList<>();

    private BehaviorSubject<byte[]> compValueStatChanged = BehaviorSubject.create();

    private BehaviorSubject<Float> batteryVoltageChanged = BehaviorSubject.create();

    private BehaviorSubject<byte[]> hourMeterValueChanged = BehaviorSubject.create();

    private BehaviorSubject<Integer> rssiValue = BehaviorSubject.create();

    private BehaviorSubject<Integer> fwVersion = BehaviorSubject.create();
    private BehaviorSubject<Integer> hwVersion = BehaviorSubject.create();

    @Inject
    public DiagnosticViewModel(BleUtil bleUtil) {
        this.bleUtil = bleUtil;
        connectedDevice = bleUtil.getConnectedDevice();

        if (connectedDevice != null) {
            notifyRssi();

            new Handler().postDelayed(new Runnable() {
                @Override
                public void run() {
                    addWriteData(new WriteObject(DIAGNOSTIC_HOUR_METER, new byte[]{0x01}));
                }
            }, 500);

            addReadNotifyData(new ReadNotifyObject(STATUS_BATTERY_P, ReadNotifyObject.DataType.READ));
            addReadNotifyData(new ReadNotifyObject(STATUS_COMP_VALVE_STAT, ReadNotifyObject.DataType.READ));
            addReadNotifyData(new ReadNotifyObject(DIAGNOSTIC_CONTROLLER_INFO, ReadNotifyObject.DataType.READ));

            addReadNotifyData(new ReadNotifyObject(STATUS_BATTERY_P, ReadNotifyObject.DataType.NOTIFY));
            addReadNotifyData(new ReadNotifyObject(STATUS_COMP_VALVE_STAT, ReadNotifyObject.DataType.NOTIFY));
        }
    }

    public void stopNotify() {
        bleUtil.stopNotify(connectedDevice, STATUS_COMP_VALVE_STAT);
        bleUtil.stopNotify(connectedDevice, STATUS_BATTERY_P);
    }

    public void addWriteData(WriteObject writeObject) {
        writeData.add(writeObject);

        write();
    }

    public void addReadNotifyData(ReadNotifyObject readNotifyObject) {
        readNotifyData.add(readNotifyObject);
        readNotify();
    }

    public Observable<Integer> readRssi() {
        return rssiValue;
    }

    public Observable<Float> batteryVoltageChanged() {
        return batteryVoltageChanged;
    }

    public Observable<byte[]> compValueStatChanged() {
        return compValueStatChanged;
    }

    public Observable<byte[]> hourMeterValueChanged() {
        return hourMeterValueChanged;
    }

    public Observable<Integer> getFWVersion() {
        return fwVersion;
    }

    public Observable<Integer> getHWVersion() {
        return hwVersion;
    }

    private void notifyRssi() {
        bleUtil.readRssi(connectedDevice, new BleRssiCallback() {
            @Override
            public void onRssiFailure(BleException exception) {

            }

            @Override
            public void onRssiSuccess(int rssi) {
                rssiValue.onNext(rssi);
            }
        });
    }

    private void write() {
        if (connectedDevice == null || writeData.isEmpty()) {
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

                if (current == total) {

                    if (writeData.get(0).getType() == DIAGNOSTIC_HOUR_METER || writeData.get(0).getType() == CALIBRATION_VAR_CONFIG) {
                        addReadNotifyData(new ReadNotifyObject(DIAGNOSTIC_HOUR_METER, ReadNotifyObject.DataType.READ));
                    }
                }

                writing = false;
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

    private void readNotify() {
        if (connectedDevice == null || readNotifyData.isEmpty()) {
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
                        case STATUS_BATTERY_P:
                            batteryVoltageChanged.onNext(ByteUtil.byteToInt32(data) / 1000f);
                            break;

                        case STATUS_COMP_VALVE_STAT:
                            compValueStatChanged.onNext(data);
                            break;

                        case DIAGNOSTIC_CONTROLLER_INFO:
                            if (data.length >= 8) {
                                byte[] fw = new byte[4];
                                byte[] hw = new byte[4];

                                System.arraycopy(data, 0, fw, 0, 4);
                                System.arraycopy(data, 4, hw, 0, 4);

                                fwVersion.onNext(ByteUtil.byteToInt32(fw));
                                hwVersion.onNext(ByteUtil.byteToInt32(hw));
                            }
                            break;

                        case DIAGNOSTIC_HOUR_METER:
                            hourMeterValueChanged.onNext(data);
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
                        case STATUS_BATTERY_P:
                            batteryVoltageChanged.onNext(ByteUtil.byteToInt32(data) / 1000f);
                            break;

                        case STATUS_COMP_VALVE_STAT:
                            compValueStatChanged.onNext(data);
                            break;
                    }
                }
            });
        }
    }
}
