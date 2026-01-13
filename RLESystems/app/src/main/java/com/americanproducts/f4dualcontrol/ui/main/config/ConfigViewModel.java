package com.americanproducts.f4dualcontrol.ui.main.config;

import static com.americanproducts.f4dualcontrol.core.enums.UUIDType.CALIBRATION_VAR_CONFIG;

import com.blemate.blemaster.callback.BleIndicateCallback;
import com.blemate.blemaster.callback.BleReadCallback;
import com.blemate.blemaster.callback.BleWriteCallback;
import com.blemate.blemaster.data.BleDevice;
import com.blemate.blemaster.exception.BleException;
import com.americanproducts.f4dualcontrol.core.utils.BleUtil;
import com.americanproducts.f4dualcontrol.data.device.ReadNotifyObject;
import com.americanproducts.f4dualcontrol.data.device.WriteObject;
import com.americanproducts.f4dualcontrol.ui.base.CoreViewModel;

import java.util.ArrayList;

import javax.inject.Inject;

import io.reactivex.Observable;
import io.reactivex.subjects.BehaviorSubject;

public class ConfigViewModel extends CoreViewModel {

    private BleUtil bleUtil;
    private BleDevice connectedDevice;
    private boolean writing = false;
    private boolean reading = false;

    private BehaviorSubject<byte[]> writeCompleted = BehaviorSubject.create();

    private ArrayList<WriteObject> writeData = new ArrayList<>();
    private ArrayList<ReadNotifyObject> readNotifyData = new ArrayList<>();

    private BehaviorSubject<byte[]> varConfig = BehaviorSubject.create();

    @Inject
    public ConfigViewModel(BleUtil bleUtil) {
        this.bleUtil = bleUtil;
        connectedDevice = bleUtil.getConnectedDevice();
    }

    public void addWriteData(WriteObject writeObject) {
        writeData.add(writeObject);

        write();
    }

    public void addReadNotifyData(ReadNotifyObject readNotifyObject) {
        readNotifyData.add(readNotifyObject);
        readNotify();
    }

    public Observable<byte[]> varDataChanged() {
        return varConfig;
    }

    public Observable<byte[]> writeCompleted() {
        return writeCompleted;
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

                if (current == total) {
                    writeCompleted.onNext(justWrite);
                }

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
        if (readNotifyObject.getDataType() == ReadNotifyObject.DataType.READ) {
            bleUtil.read(connectedDevice, readNotifyObject.getType(), new BleReadCallback() {
                @Override
                public void onReadSuccess(byte[] data) {
                    reading = false;

                    if (readNotifyObject.getType() == CALIBRATION_VAR_CONFIG) {
                        varConfig.onNext(data);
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
        } else if (readNotifyObject.getDataType() == ReadNotifyObject.DataType.INDICATE){
            bleUtil.indicate(connectedDevice, readNotifyObject.getType(), new BleIndicateCallback() {

                @Override
                public void onIndicateSuccess() {
                    reading = false;
                    readNotifyData.remove(0);
                    readNotify();
                }

                @Override
                public void onIndicateFailure(BleException exception) {
                    reading = false;
                    readNotifyData.remove(0);
                    readNotify();
                }

                @Override
                public void onCharacteristicChanged(byte[] data) {
                    if (readNotifyObject.getType() == CALIBRATION_VAR_CONFIG) {
                        varConfig.onNext(data);
                    }
                }
            });
        }
    }
}
