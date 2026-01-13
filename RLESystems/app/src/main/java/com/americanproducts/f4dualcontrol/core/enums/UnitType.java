package com.americanproducts.f4dualcontrol.core.enums;

public enum UnitType {
    PSI("psi"),
    BAR("bar"),
    KPA("kpa");

    private String type;

    UnitType(String type) {
        this.type = type;
    }

    public String getType() {
        return type;
    }
}
