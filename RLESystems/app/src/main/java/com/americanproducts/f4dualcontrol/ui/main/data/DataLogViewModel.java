package com.americanproducts.f4dualcontrol.ui.main.data;

import static com.americanproducts.f4dualcontrol.core.enums.UUIDType.DIAGNOSTIC_ABNORMAL_LOG;
import static com.americanproducts.f4dualcontrol.core.enums.UUIDType.DIAGNOSTIC_DATA_LOG;
import static com.americanproducts.f4dualcontrol.core.enums.UUIDType.DIAGNOSTIC_FAST_LOG;

import com.blemate.blemaster.callback.BleIndicateCallback;
import com.blemate.blemaster.callback.BleReadCallback;
import com.blemate.blemaster.callback.BleWriteCallback;
import com.blemate.blemaster.data.BleDevice;
import com.blemate.blemaster.exception.BleException;
import com.americanproducts.f4dualcontrol.core.utils.BleUtil;
import com.americanproducts.f4dualcontrol.core.utils.ByteUtil;
import com.americanproducts.f4dualcontrol.data.device.ReadNotifyObject;
import com.americanproducts.f4dualcontrol.data.device.WriteObject;
import com.americanproducts.f4dualcontrol.ui.base.CoreViewModel;

import java.nio.charset.StandardCharsets;
import java.util.ArrayList;

import javax.inject.Inject;

import io.reactivex.Observable;
import io.reactivex.subjects.BehaviorSubject;

public class DataLogViewModel extends CoreViewModel {

    private BleUtil bleUtil;
    private BleDevice connectedDevice;
    private boolean writing = false;
    private boolean reading = false;
    private ArrayList<WriteObject> writeData = new ArrayList<>();
    private ArrayList<ReadNotifyObject> readNotifyData = new ArrayList<>();

    private BehaviorSubject<String> dataLog = BehaviorSubject.create();
    private BehaviorSubject<Boolean> fastLog = BehaviorSubject.create();
    private BehaviorSubject<Boolean> abNormalLog = BehaviorSubject.create();

    @Inject
    public DataLogViewModel(BleUtil bleUtil) {
        this.bleUtil = bleUtil;
        connectedDevice = bleUtil.getConnectedDevice();

        if (connectedDevice != null) {
            addReadNotifyData(new ReadNotifyObject(DIAGNOSTIC_ABNORMAL_LOG, ReadNotifyObject.DataType.READ));
            addReadNotifyData(new ReadNotifyObject(DIAGNOSTIC_FAST_LOG, ReadNotifyObject.DataType.READ));

            addReadNotifyData(new ReadNotifyObject(DIAGNOSTIC_DATA_LOG, ReadNotifyObject.DataType.INDICATE));
        }
    }

    public void stopIndicate() {
        bleUtil.stopIndicate(connectedDevice, DIAGNOSTIC_DATA_LOG);
    }

    public void addWriteData(WriteObject writeObject) {
        writeData.add(writeObject);

        write();
    }

    public void addReadNotifyData(ReadNotifyObject readNotifyObject) {
        readNotifyData.add(readNotifyObject);
        readNotify();
    }

    public Observable<String> getDataLog() {
        return dataLog;
    }

    public Observable<Boolean> fastLogChanged() {
        return fastLog;
    }

    public Observable<Boolean> abNormalChanged() {
        return abNormalLog;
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
                        case DIAGNOSTIC_FAST_LOG:
                            fastLog.onNext(ByteUtil.byteToInt8(data[0]) == 1);
                            break;

                        case DIAGNOSTIC_ABNORMAL_LOG:
                            abNormalLog.onNext(ByteUtil.byteToInt8(data[0]) == 1);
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
        }else if (readNotifyObject.getDataType() == ReadNotifyObject.DataType.INDICATE) {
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
                    if (readNotifyObject.getType() == DIAGNOSTIC_DATA_LOG) {
                        dataLog.onNext(new String(data, StandardCharsets.UTF_8));
                    }
                }
            });
        }
    }
}
