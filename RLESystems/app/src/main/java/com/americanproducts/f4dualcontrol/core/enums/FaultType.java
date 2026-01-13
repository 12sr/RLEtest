package com.americanproducts.f4dualcontrol.core.enums;

public enum FaultType {
    FAULT_0("Compressor Overrun Fault"),
    FAULT_1("Left Inflate Fault"),
    FAULT_2("Left Deflate Fault"),
    FAULT_3("Right Inflate Fault"),
    FAULT_4("Right Deflate Fault"),
    FAULT_5("EEPROM Fault"),
    FAULT_6("Flash Fault"),
    FAULT_7("Pressure Sensor Fault"),
    FAULT_8("8"),
    FAULT_9("9"),
    FAULT_10("10"),
    FAULT_11("11"),
    FAULT_12("12"),
    FAULT_13("13"),
    FAULT_14("14"),
    FAULT_15("15"),
    FAULT_16("16"),
    FAULT_17("17"),
    FAULT_18("18"),
    FAULT_19("19"),
    FAULT_20("20"),
    FAULT_21("21"),
    FAULT_22("22"),
    FAULT_23("23"),
    FAULT_24("24"),
    FAULT_25("25"),
    FAULT_26("26"),
    FAULT_27("27"),
    FAULT_28("28"),
    FAULT_29("29"),
    FAULT_30("30"),
    FAULT_31("31");

    private String type;

    FaultType(String type) {
        this.type = type;
    }

    public String getType() {
        return type;
    }
}
