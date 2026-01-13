package com.americanproducts.f4dualcontrol.ui.main.auxport;

import static com.americanproducts.f4dualcontrol.core.enums.UUIDType.CONTROL_AUX_P_SET_POINT;
import static com.americanproducts.f4dualcontrol.core.enums.UUIDType.CONTROL_AUX_P_START_STOP;
import static com.americanproducts.f4dualcontrol.core.enums.UUIDType.DIAGNOSTIC_FAULT;
import static com.americanproducts.f4dualcontrol.core.enums.UUIDType.STATUS_AUX_AUTO_SHUTOFF;
import static com.americanproducts.f4dualcontrol.core.enums.UUIDType.STATUS_AUX_P;

import com.blemate.blemaster.callback.BleNotifyCallback;
import com.blemate.blemaster.callback.BleReadCallback;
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

public class AuxViewModel extends CoreViewModel {

    private BleUtil bleUtil;
    private BleDevice connectedDevice;
    private boolean writing = false;
    private boolean reading = false;
    private ArrayList<WriteObject> writeData = new ArrayList<>();
    private ArrayList<ReadNotifyObject> readNotifyData = new ArrayList<>();

    private BehaviorSubject<Float> auxPressureChanged = BehaviorSubject.create();
    private BehaviorSubject<Integer> auxTargetChanged = BehaviorSubject.create();

    private BehaviorSubject<Integer> auxStartStop = BehaviorSubject.create();

    private BehaviorSubject<Integer> autoShutoff = BehaviorSubject.create();

    private BehaviorSubject<Boolean> compressorOverrunFault = BehaviorSubject.create();

    @Inject
    public AuxViewModel(BleUtil bleUtil) {
        this.bleUtil = bleUtil;
        connectedDevice = bleUtil.getConnectedDevice();

        if (connectedDevice != null) {
            addReadNotifyData(new ReadNotifyObject(STATUS_AUX_P, ReadNotifyObject.DataType.READ));
            addReadNotifyData(new ReadNotifyObject(CONTROL_AUX_P_SET_POINT, ReadNotifyObject.DataType.READ));
            addReadNotifyData(new ReadNotifyObject(CONTROL_AUX_P_START_STOP, ReadNotifyObject.DataType.READ));
            addReadNotifyData(new ReadNotifyObject(STATUS_AUX_AUTO_SHUTOFF, ReadNotifyObject.DataType.READ));
            addReadNotifyData(new ReadNotifyObject(DIAGNOSTIC_FAULT, ReadNotifyObject.DataType.READ));

            addReadNotifyData(new ReadNotifyObject(STATUS_AUX_P, ReadNotifyObject.DataType.NOTIFY));
            addReadNotifyData(new ReadNotifyObject(CONTROL_AUX_P_SET_POINT, ReadNotifyObject.DataType.NOTIFY));
            addReadNotifyData(new ReadNotifyObject(CONTROL_AUX_P_START_STOP, ReadNotifyObject.DataType.NOTIFY));
            addReadNotifyData(new ReadNotifyObject(STATUS_AUX_AUTO_SHUTOFF, ReadNotifyObject.DataType.NOTIFY));
        }
    }

    public void stopNotify() {
        bleUtil.stopNotify(connectedDevice, STATUS_AUX_P);
        bleUtil.stopNotify(connectedDevice, CONTROL_AUX_P_SET_POINT);
        bleUtil.stopNotify(connectedDevice, CONTROL_AUX_P_START_STOP);
        bleUtil.stopNotify(connectedDevice, STATUS_AUX_AUTO_SHUTOFF);
    }

    public void addWriteData(WriteObject writeObject) {
        writeData.add(writeObject);

        write();
    }

    public void addReadNotifyData(ReadNotifyObject readNotifyObject) {
        readNotifyData.add(readNotifyObject);
        readNotify();
    }

    public Observable<Integer> auxTargetChanged() {
        return auxTargetChanged;
    }

    public Observable<Integer> auxStartStopChanged() {
        return auxStartStop;
    }

    public Observable<Integer> autoShutOff() {
        return autoShutoff;
    }

    public Observable<Float> auxPressureChanged() {
        return auxPressureChanged;
    }

    public Observable<Boolean> isCompressorOverRun() {
        return compressorOverrunFault;
    }

    private void parseFaultData(byte[] data) {
        if (data.length != 4) {
            compressorOverrunFault.onNext(false);
            return;
        }

        byte faultByte = data[0];
        compressorOverrunFault.onNext((faultByte & 0x01) == 0x01);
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
                        case STATUS_AUX_P:
                            auxPressureChanged.onNext(ByteUtil.byteToInt32(data) / 100f);
                            break;

                        case CONTROL_AUX_P_SET_POINT:
                            auxTargetChanged.onNext(ByteUtil.byteToInt32(data) / 100);
                            break;

                        case CONTROL_AUX_P_START_STOP:
                            auxStartStop.onNext(ByteUtil.byteToInt8(data[0]));
                            break;

                        case STATUS_AUX_AUTO_SHUTOFF:
                            autoShutoff.onNext(ByteUtil.byteToInt32(data));
                            break;

                        case DIAGNOSTIC_FAULT:
                            parseFaultData(data);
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
                        case STATUS_AUX_P:
                            auxPressureChanged.onNext(ByteUtil.byteToInt32(data) / 100f);
                            break;

                        case CONTROL_AUX_P_SET_POINT:
                            auxTargetChanged.onNext(ByteUtil.byteToInt32(data) / 100);
                            break;

                        case CONTROL_AUX_P_START_STOP:
                            auxStartStop.onNext(ByteUtil.byteToInt8(data[0]));
                            break;

                        case STATUS_AUX_AUTO_SHUTOFF:
                            autoShutoff.onNext(ByteUtil.byteToInt32(data));
                            break;
                    }
                }
            });
        }
    }
}
