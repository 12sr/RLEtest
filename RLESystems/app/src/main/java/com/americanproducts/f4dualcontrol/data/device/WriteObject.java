package com.americanproducts.f4dualcontrol.data.device;

import com.americanproducts.f4dualcontrol.core.enums.UUIDType;

public class WriteObject {
    private UUIDType type;
    private byte[] data;

    public WriteObject(UUIDType type, byte[] data) {
        this.type = type;
        this.data = data;
    }

    public UUIDType getType() {
        return type;
    }

    public void setType(UUIDType type) {
        this.type = type;
    }

    public byte[] getData() {
        return data;
    }

    public void setData(byte[] data) {
        this.data = data;
    }
}
