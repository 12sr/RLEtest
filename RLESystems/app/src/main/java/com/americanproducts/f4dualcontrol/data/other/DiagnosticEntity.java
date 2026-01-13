package com.americanproducts.f4dualcontrol.data.other;

import android.content.Context;

import androidx.annotation.NonNull;

import com.americanproducts.f4dualcontrol.R;
import com.americanproducts.f4dualcontrol.core.enums.StatusType;

import org.jetbrains.annotations.NotNull;

import java.io.Serializable;

public class DiagnosticEntity implements Serializable {

    private float value;
    private StatusType type;
    private float hourMeter;

    public DiagnosticEntity() {
    }

    public DiagnosticEntity(float value, StatusType type, float hourMeter) {
        this.value = value;
        this.type = type;
        this.hourMeter = hourMeter;
    }

    public float getValue() {
        return value;
    }

    public void setValue(float value) {
        this.value = value;
    }

    public StatusType getType() {
        return type;
    }

    public void setType(StatusType type) {
        this.type = type;
    }

    public float getHourMeter() {
        return hourMeter;
    }

    public void setHourMeter(float hourMeter) {
        this.hourMeter = hourMeter;
    }

    public boolean isError() {
        switch (type) {
            case CONNECTION:
                return value < -100;

            case COMPRESSOR:
            case VALVE_EXH:
            case VALVE_AUX:
            case VALVE_LEFT:
            case VALVE_RIGHT:
            case VALVE_SUP:
                return value == 0;

            case BATTERY:
                return (value < 9.5f) || (value > 16f);
        }

        return true;
    }

    public int getStatusColor() {
        if (isError()) {
            switch (type) {
                case VALVE_EXH:
                case VALVE_AUX:
                case VALVE_LEFT:
                case VALVE_RIGHT:
                case VALVE_SUP:
                case COMPRESSOR:
                    return R.color.divider;

                case CONNECTION:
                case BATTERY:
                    return R.color.colorPrimary;
            }
        }

        return R.color.green;
    }

    public int getImageResource() {
        switch (type) {
            case CONNECTION:
                if (value < -110) {
                    return R.drawable.ic_signal_level0;
                }else if (value < -100) {
                    return R.drawable.ic_signal_level1;
                }else if (value < -85) {
                    return R.drawable.ic_signal_level2;
                }else if (value < -70) {
                    return R.drawable.ic_signal_level3;
                }else {
                    return R.drawable.ic_signal_level4;
                }

            case COMPRESSOR:
                return R.drawable.ic_compressor;

            case VALVE_EXH:
            case VALVE_AUX:
            case VALVE_LEFT:
            case VALVE_RIGHT:
            case VALVE_SUP:
                return R.drawable.ic_valve;

            case BATTERY:
                return R.drawable.ic_battery;
        }

        return R.drawable.ic_signal_level0;
    }

    public String getStatusLabel(Context context) {
        switch (type) {
            case CONNECTION:
                if (value <-110) {
                    return context.getString(R.string.bluetooth_disconnected);
                }else
                    return context.getString(R.string.bluetooth_connected);

            case COMPRESSOR:
                return context.getString(isError() ? R.string.compressor_off : R.string.compressor_on);

            case VALVE_EXH:
                return context.getString(isError() ? R.string.valve_exh_off : R.string.valve_exh_on);
            case VALVE_AUX:
                return context.getString(isError() ? R.string.valve_aux_off : R.string.valve_aux_on);
            case VALVE_LEFT:
                return context.getString(isError() ? R.string.valve_left_off : R.string.valve_left_on);
            case VALVE_RIGHT:
                return context.getString(isError() ? R.string.valve_right_off : R.string.valve_right_on);
            case VALVE_SUP:
                return context.getString(isError() ? R.string.valve_sup_off : R.string.valve_sup_on);

            case BATTERY:
                return String.format(context.getString(R.string.volts_format), value);
        }

        return "";
    }

    public String getHourMeterLabel(Context context) {
        if (hourMeter < 0) {
            return "⋯";
        }else {
            return String.format(context.getString(R.string.hour_meter_value_format), hourMeter);
        }
    }

    @NonNull
    @NotNull
    @Override
    public String toString() {
        return type.getType() + value;
    }
}
