package com.americanproducts.f4dualcontrol.data.other;

import com.americanproducts.f4dualcontrol.core.enums.FaultType;

import java.io.Serializable;

public class FaultEntity implements Serializable {

    private FaultType faultType;

    private boolean isError;

    public FaultEntity() {
    }

    public FaultEntity(FaultType faultType, boolean isError) {
        this.faultType = faultType;
        this.isError = isError;
    }

    public boolean isError() {
        return isError;
    }

    public void setError(boolean error) {
        isError = error;
    }

    public FaultType getFaultType() {
        return faultType;
    }

    public void setFaultType(FaultType faultType) {
        this.faultType = faultType;
    }

}
