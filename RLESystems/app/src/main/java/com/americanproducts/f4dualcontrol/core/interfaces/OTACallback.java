package com.americanproducts.f4dualcontrol.core.interfaces;

public interface OTACallback {
    void onFileSize(int fileSize);
    void onTotalBlockSize(int blockSize);
    void onTransferredBlockSize(int transferredBlockSize);
    void onBundledFirmwareVersion(int fwVersion);
    void onFileError();
    void onHWNotSupport();
    void onReady();
}
