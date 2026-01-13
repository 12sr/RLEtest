package com.americanproducts.f4dualcontrol.core.enums;

public enum StatusType {
    CONNECTION("connection"),
    COMPRESSOR("compressor"),
    VALVE_EXH("valve_exh"),
    VALVE_AUX("valve_aux"),
    VALVE_LEFT("valve_left"),
    VALVE_RIGHT("valve_right"),
    VALVE_SUP("valve_sup"),
    BATTERY("battery");

    private String type;

    StatusType(String type) {
        this.type = type;
    }

    public String getType() {
        return type;
    }
}
