package com.americanproducts.f4dualcontrol.ui.main.firmware;

import static com.americanproducts.f4dualcontrol.core.enums.UUIDType.DIAGNOSTIC_CONTROLLER_INFO;
import static com.americanproducts.f4dualcontrol.core.enums.UUIDType.OTA_CONTROL;

import android.util.Log;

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
import com.blemate.blemaster.utils.HexUtil;

import java.util.ArrayList;

import javax.inject.Inject;

import io.reactivex.Observable;
import io.reactivex.subjects.BehaviorSubject;

public class FirmwareViewModel extends CoreViewModel {

    private BleUtil bleUtil;
    private BleDevice connectedDevice;
    private boolean writing = false;
    private boolean reading = false;
    private ArrayList<WriteObject> writeData = new ArrayList<>();
    private ArrayList<ReadNotifyObject> readNotifyData = new ArrayList<>();

    private BehaviorSubject<byte[]> otaControl = BehaviorSubject.create();

    private BehaviorSubject<Integer> fwVersion = BehaviorSubject.create();
    private BehaviorSubject<Integer> hwVersion = BehaviorSubject.create();

    @Inject
    public FirmwareViewModel(BleUtil bleUtil) {
        this.bleUtil = bleUtil;
        connectedDevice = bleUtil.getConnectedDevice();

        if (connectedDevice != null) {
            addReadNotifyData(new ReadNotifyObject(OTA_CONTROL, ReadNotifyObject.DataType.INDICATE));
        }
    }

    public String getMacAddress() {
        if (connectedDevice != null) {
            return connectedDevice.getMac();
        }

        return "";
    }

    public void addWriteData(WriteObject writeObject) {
        writeData.add(writeObject);

        write();
    }

    public void addReadNotifyData(ReadNotifyObject readNotifyObject) {
        readNotifyData.add(readNotifyObject);
        readNotify();
    }

    public Observable<byte[]> otaControl() {
        return otaControl;
    }

    public Observable<Integer> getFWVersion() {
        return fwVersion;
    }

    public Observable<Integer> getHWVersion() {
        return hwVersion;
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
                Log.e("Super", "Write success:  " + HexUtil.encodeHexStr(justWrite));
                write();
            }

            @Override
            public void onWriteFailure(BleException exception) {
                writing = false;
                writeData.remove(0);
                write();

                Log.e("Super", "Write failed:    " + exception.getDescription());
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
        if (readNotifyObject.getDataType() == ReadNotifyObject.DataType.READ) {
            bleUtil.read(connectedDevice, readNotifyObject.getType(), new BleReadCallback() {
                @Override
                public void onReadSuccess(byte[] data) {
                    reading = false;

                    if (readNotifyObject.getType() == DIAGNOSTIC_CONTROLLER_INFO) {
                        if (data.length >= 8) {
                            byte[] fw = new byte[4];
                            byte[] hw = new byte[4];

                            System.arraycopy(data, 0, fw, 0, 4);
                            System.arraycopy(data, 4, hw, 0, 4);

                            fwVersion.onNext(ByteUtil.byteToInt32(fw));
                            hwVersion.onNext(ByteUtil.byteToInt32(hw));
                        }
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
                    Log.e("Super", "indicator success");

                    addReadNotifyData(new ReadNotifyObject(DIAGNOSTIC_CONTROLLER_INFO, ReadNotifyObject.DataType.READ));
                }

                @Override
                public void onIndicateFailure(BleException exception) {
                    reading = false;
                    readNotifyData.remove(0);
                    readNotify();
                    hwVersion.onNext(-1);
                    Log.e("Super", "indicator failed");;
                }

                @Override
                public void onCharacteristicChanged(byte[] data) {
                    if (readNotifyObject.getType() == OTA_CONTROL) {

                        Log.e("Super", "Received success:  " + HexUtil.encodeHexStr(data));
                        otaControl.onNext(data);
                    }
                }
            });
        }
    }
}
