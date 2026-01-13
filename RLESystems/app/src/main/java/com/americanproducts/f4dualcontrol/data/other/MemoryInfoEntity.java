package com.americanproducts.f4dualcontrol.data.other;

import java.io.Serializable;

public class MemoryInfoEntity implements Serializable {

    private String name;
    private int leftValue;
    private int rightValue;

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public int getLeftValue() {
        return leftValue;
    }

    public void setLeftValue(int leftValue) {
        this.leftValue = leftValue;
    }

    public int getRightValue() {
        return rightValue;
    }

    public void setRightValue(int rightValue) {
        this.rightValue = rightValue;
    }
}
