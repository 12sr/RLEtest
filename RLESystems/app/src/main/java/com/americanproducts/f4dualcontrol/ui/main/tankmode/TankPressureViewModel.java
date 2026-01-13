package com.americanproducts.f4dualcontrol.ui.main.tankmode;

import static com.americanproducts.f4dualcontrol.core.enums.UUIDType.CONTROL_TANK_HIGH;
import static com.americanproducts.f4dualcontrol.core.enums.UUIDType.CONTROL_TANK_LOW;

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

public class TankPressureViewModel extends CoreViewModel {

    private BleUtil bleUtil;
    private BleDevice connectedDevice;
    private boolean writing = false;
    private boolean reading = false;
    private ArrayList<WriteObject> writeData = new ArrayList<>();
    private ArrayList<ReadNotifyObject> readNotifyData = new ArrayList<>();

    private BehaviorSubject<Integer> tankHigh = BehaviorSubject.create();
    private BehaviorSubject<Integer> tankLow = BehaviorSubject.create();

    @Inject
    public TankPressureViewModel(BleUtil bleUtil) {
        this.bleUtil = bleUtil;
        connectedDevice = bleUtil.getConnectedDevice();

        if (connectedDevice != null) {
            addReadNotifyData(new ReadNotifyObject(CONTROL_TANK_HIGH, ReadNotifyObject.DataType.READ));
            addReadNotifyData(new ReadNotifyObject(CONTROL_TANK_LOW, ReadNotifyObject.DataType.READ));

            addReadNotifyData(new ReadNotifyObject(CONTROL_TANK_HIGH, ReadNotifyObject.DataType.NOTIFY));
            addReadNotifyData(new ReadNotifyObject(CONTROL_TANK_LOW, ReadNotifyObject.DataType.NOTIFY));
        }
    }

    public void stopNotify() {
        bleUtil.stopNotify(connectedDevice, CONTROL_TANK_LOW);
        bleUtil.stopNotify(connectedDevice, CONTROL_TANK_HIGH);
    }

    public void addWriteData(WriteObject writeObject) {
        writeData.add(writeObject);

        write();
    }

    public void addReadNotifyData(ReadNotifyObject readNotifyObject) {
        readNotifyData.add(readNotifyObject);
        readNotify();
    }



    public Observable<Integer> tankHighChanged() {
        return tankHigh;
    }

    public Observable<Integer> tankLowChanged() {
        return tankLow;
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
                        case CONTROL_TANK_HIGH:
                            tankHigh.onNext(ByteUtil.byteToInt8(data[0]));
                            break;

                        case CONTROL_TANK_LOW:
                            tankLow.onNext(ByteUtil.byteToInt8(data[0]));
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
                        case CONTROL_TANK_HIGH:
                            tankHigh.onNext(ByteUtil.byteToInt8(data[0]));
                            break;

                        case CONTROL_TANK_LOW:
                            tankLow.onNext(ByteUtil.byteToInt8(data[0]));
                            break;
                    }
                }
            });
        }
    }
}
