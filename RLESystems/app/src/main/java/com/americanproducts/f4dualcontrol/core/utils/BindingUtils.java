package com.americanproducts.f4dualcontrol.core.utils;

import android.widget.ImageView;
import android.widget.TextView;

import androidx.databinding.BindingAdapter;

import com.americanproducts.f4dualcontrol.R;
import com.americanproducts.f4dualcontrol.data.other.DiagnosticEntity;

public class BindingUtils {
    @BindingAdapter("setFaultImage")
    public static void setFaultImage(ImageView view, boolean isError) {
        view.setImageResource(isError? R.drawable.ic_error : R.drawable.ic_check);
    }

    @BindingAdapter("setStatusImage")
    public static void setStatusImage(ImageView view, DiagnosticEntity diagnosticEntity) {
        view.setImageResource(diagnosticEntity.getImageResource());
        view.setColorFilter((view.getContext().getColor(diagnosticEntity.getStatusColor())));
    }

    @BindingAdapter("setStatusLabel")
    public static void setStatusLabel(TextView view, DiagnosticEntity diagnosticEntity) {
        view.setText(diagnosticEntity.getStatusLabel(view.getContext()));
        view.setTextColor((view.getContext().getColor(diagnosticEntity.getStatusColor())));
    }

    @BindingAdapter("setHourLabel")
    public static void setHourLabel(TextView view, DiagnosticEntity diagnosticEntity) {
        view.setText(diagnosticEntity.getHourMeterLabel(view.getContext()));
    }
}
