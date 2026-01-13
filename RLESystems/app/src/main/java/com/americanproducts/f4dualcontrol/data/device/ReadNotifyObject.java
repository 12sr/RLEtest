package com.americanproducts.f4dualcontrol.data.device;

import com.americanproducts.f4dualcontrol.core.enums.UUIDType;

public class ReadNotifyObject {
    private UUIDType type;
    private DataType dataType;

    public ReadNotifyObject() {
    }

    public ReadNotifyObject(UUIDType type, DataType dataType) {
        this.type = type;
        this.dataType = dataType;
    }

    public UUIDType getType() {
        return type;
    }

    public void setType(UUIDType type) {
        this.type = type;
    }

    public DataType getDataType() {
        return dataType;
    }

    public void setDataType(DataType dataType) {
        this.dataType = dataType;
    }

    public enum DataType {
        READ,
        NOTIFY,
        INDICATE
    }
}
