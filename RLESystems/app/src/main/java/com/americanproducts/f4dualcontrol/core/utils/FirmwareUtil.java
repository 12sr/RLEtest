package com.americanproducts.f4dualcontrol.core.utils;

import android.content.Context;

import com.americanproducts.f4dualcontrol.R;
import com.americanproducts.f4dualcontrol.core.interfaces.OTACallback;

import java.io.InputStream;
import java.security.MessageDigest;

public class FirmwareUtil {
    public static final int FIRMWARE_VERSION_THRESHOLD = 241108;
    private static String filePath = "Firestone_FW251002.bin";
    private static String rmFilePath = "Firestone_RM_240725.bin";
    private Context context;
    private OTACallback callback;

    private byte[] firmwareData;
    public static int BLOCK_SIZE = 512;
    private int totalBlockSize = 0;
    private int transferredBlockSize = 0;
    private String checkSum = "";
    private int currentFWVersion;
    private int currentHWVersion;

    private int bundledFWVersion;
    private int bundledHWVersion;
    private boolean isRemote = false;

    private static byte[] fwValidationBytes = new byte[]{0x1C, (byte) 0x8C, (byte) 0xA6, (byte) 0xF3,0x1E, (byte) 0xD6, (byte) 0xFD, (byte) 0xA3,
            0x23,0x07, (byte) 0x90, (byte) 0xD0,0x0B, (byte) 0x8D,0x2F,0x14,0x32,0x7F, (byte) 0xD0,0x51};

    private static byte[] rmFwValidationBytes = new byte[]{0x46, 0x49, 0x52, 0x45, 0x53, 0x54, 0x4f, 0x4e, 0x45, 0x41, 0x49, 0x52, 0x49, 0x44, 0x45, 0x52, 0x45, 0x4d, 0x4f, 0x54};

    public FirmwareUtil(Context context) {
        this.context = context;
    }

    public FirmwareUtil(Context context, OTACallback callback) {
        this.context = context;
        this.callback = callback;
        this.isRemote = false;
    }

    public FirmwareUtil(Context context, OTACallback callback, boolean isRemote) {
        this.context = context;
        this.callback = callback;
        this.isRemote = isRemote;
    }

    public void init() {
        try {
            InputStream inputStream = context.getAssets().open(isRemote? rmFilePath : filePath);
            firmwareData = new byte[inputStream.available()];
            inputStream.read(firmwareData, 0, firmwareData.length);

            checkSum = checkSum();
            inputStream.close();

        }catch (Exception e) {

        }

        if (callback != null) {
            callback.onFileSize(firmwareData.length);

            totalBlockSize = (firmwareData.length % BLOCK_SIZE == 0) ? firmwareData.length / BLOCK_SIZE : (firmwareData.length / BLOCK_SIZE + 1);
            transferredBlockSize = 0;

            callback.onTotalBlockSize(totalBlockSize);
            callback.onTransferredBlockSize(transferredBlockSize);
        }

        //check validation byte array
        int validationPos = checkFWFileValidation();

        if (validationPos == -1) {
            if (callback != null) {
                callback.onFileError();
            }

            return;
        }

        //check hw version
        if (!validateHWVersion(validationPos)) {
            if (callback != null) {
                callback.onHWNotSupport();
            }

            return;
        }

        if (callback != null) {
            callback.onReady();
        }
    }

    public Context getContext() {
        return context;
    }

    public void setContext(Context context) {
        this.context = context;
    }

    public OTACallback getCallback() {
        return callback;
    }

    public void setCallback(OTACallback callback) {
        this.callback = callback;
    }

    public String getCheckSum() {
        return checkSum;
    }

    public void setCheckSum(String checkSum) {
        this.checkSum = checkSum;
    }

    public int fileSize() {
        if (firmwareData == null)
            return 0;

        return firmwareData.length;
    }

    public int getBundledFWVersion() {
        return bundledFWVersion;
    }

    public boolean isLast() {
        return transferredBlockSize == totalBlockSize;
    }

    public int getTransferredBlockSize() {
        return transferredBlockSize;
    }

    public void setTransferredBlockSize(int transferredBlockSize) {
        this.transferredBlockSize = transferredBlockSize;
    }

    public int getCurrentHWVersion() {
        return currentHWVersion;
    }

    public void setCurrentHWVersion(int currentHWVersion) {
        this.currentHWVersion = currentHWVersion;
    }

    public int getCurrentFWVersion() {
        return currentFWVersion;
    }

    public void setCurrentFWVersion(int currentFWVersion) {
        this.currentFWVersion = currentFWVersion;
    }

    private boolean validateHWVersion(int validPosition) {
        byte[] firmware = new byte[4];
        byte[] hardware = new byte[4];

        System.arraycopy(firmwareData, validPosition + 20, firmware, 0, 4);
        System.arraycopy(firmwareData, validPosition + 24, hardware, 0, 4);

        bundledHWVersion = ByteUtil.byteToInt32(hardware);
        bundledFWVersion = ByteUtil.byteToInt32(firmware);

        if (callback != null) {
            callback.onBundledFirmwareVersion(bundledFWVersion);
        }

        return bundledHWVersion <= currentHWVersion;
    }

    private int checkFWFileValidation() {

        byte[] validationBytes = isRemote ? rmFwValidationBytes : fwValidationBytes;
        for (int i = 0; i < firmwareData.length; i++) {
            for (int j = 0; j < validationBytes.length; j++) {
                if (firmwareData[i+j] != validationBytes[j]){
                    break;
                }

                if (j == validationBytes.length-1) {
                    return i;
                }
            }
        }

        return -1;
    }

    public byte[] getNextBlock() {
        if (transferredBlockSize >= totalBlockSize) {
            return null;
        }

        int length = transferredBlockSize == (totalBlockSize - 1) ?  (firmwareData.length % BLOCK_SIZE) : BLOCK_SIZE;

        final byte[] result = new byte[length];
        System.arraycopy(firmwareData, transferredBlockSize * BLOCK_SIZE, result, 0, length);

        transferredBlockSize ++;

        if (callback != null) {
            callback.onTransferredBlockSize(transferredBlockSize);
        }
        return result;
    }

    private String checkSum() throws Exception{
        if (firmwareData == null || firmwareData.length == 0)
            return "";

        MessageDigest md5 = MessageDigest.getInstance("MD5");
        md5.update(firmwareData);

        StringBuilder sb = new StringBuilder();

        for (byte b : md5.digest()) {
            sb.append(String.format("%02x", b));
        }

        return sb.toString();
    }
}
