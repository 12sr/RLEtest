package com.americanproducts.f4dualcontrol.core.utils;

import android.app.Activity;
import android.app.Dialog;
import android.graphics.drawable.ColorDrawable;
import android.os.Handler;
import android.text.Editable;
import android.text.TextUtils;
import android.text.TextWatcher;
import android.view.View;
import android.view.Window;
import android.view.WindowManager;
import android.widget.EditText;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

import com.americanproducts.f4dualcontrol.R;
import com.americanproducts.f4dualcontrol.core.enums.UnitType;
import com.americanproducts.f4dualcontrol.core.interfaces.DialogButtonCallback;
import com.americanproducts.f4dualcontrol.core.interfaces.MemoryInfoDialogCallback;
import com.americanproducts.f4dualcontrol.core.interfaces.MemoryInfoChangedCallback;
import com.americanproducts.f4dualcontrol.core.interfaces.PinCodeCallback;
import com.americanproducts.f4dualcontrol.core.interfaces.SensitivityLevelChanged;
import com.americanproducts.f4dualcontrol.core.interfaces.SpringSetupChanged;
import com.americanproducts.f4dualcontrol.core.interfaces.TargetPSICallback;
import com.americanproducts.f4dualcontrol.core.interfaces.TargetValueCallback;
import com.americanproducts.f4dualcontrol.core.interfaces.UnitChanged;
import com.americanproducts.f4dualcontrol.data.other.MemoryInfoEntity;
import com.americanproducts.f4dualcontrol.databinding.DialogDefaultBinding;
import com.americanproducts.f4dualcontrol.databinding.DialogMemorySettingBinding;
import com.americanproducts.f4dualcontrol.databinding.DialogMemoryValueSetBinding;
import com.americanproducts.f4dualcontrol.databinding.DialogPinSetBinding;
import com.americanproducts.f4dualcontrol.databinding.DialogSensitivityLevelBinding;
import com.americanproducts.f4dualcontrol.databinding.DialogSpringsetupBinding;
import com.americanproducts.f4dualcontrol.databinding.DialogTargetPressureSetBinding;
import com.americanproducts.f4dualcontrol.databinding.DialogTargetPsiBinding;
import com.americanproducts.f4dualcontrol.databinding.DialogUnitBinding;

import java.util.concurrent.atomic.AtomicBoolean;

public class DialogUtils {

    /**
     * show default dialog with button click callback
     * @param activity : current activity
     * @param message : message to be showed
     * @param positiveBtnTxt : positive button text
     * @param negativeBtnTxt : negative button text
     * @param callback  : callback
     */
    public static void showAlertDialog(Activity activity, String title, String message, String positiveBtnTxt, String negativeBtnTxt, @Nullable DialogButtonCallback callback){
        if (activity.isFinishing())
            return;

        AtomicBoolean positiveClicked = new AtomicBoolean(false);

        final Dialog dialog = new Dialog(activity);
        dialog.getWindow().setBackgroundDrawable(new ColorDrawable(android.graphics.Color.TRANSPARENT));
        dialog.setCancelable(false);
        Window window = dialog.getWindow();
        WindowManager.LayoutParams wlp = window.getAttributes();

        wlp.flags &= ~WindowManager.LayoutParams.FLAG_DIM_BEHIND;
        window.setAttributes(wlp);

        dialog.requestWindowFeature(Window.FEATURE_NO_TITLE);

        DialogDefaultBinding binding = DialogDefaultBinding.inflate(activity.getLayoutInflater());

        dialog.setContentView(binding.getRoot());

        binding.title.setText(title);

        if (TextUtils.isEmpty(title))
            binding.title.setVisibility(View.GONE);

        binding.message.setText(message);

        if (TextUtils.isEmpty(message))
            binding.message.setVisibility(View.GONE);

        if (!TextUtils.isEmpty(negativeBtnTxt)){
            binding.negative.setVisibility(View.VISIBLE);
            binding.negative.setText(negativeBtnTxt);
        }else {
            binding.negative.setVisibility(View.GONE);
        }

        if (!TextUtils.isEmpty(positiveBtnTxt)){
            binding.positive.setVisibility(View.VISIBLE);
            binding.positive.setText(positiveBtnTxt);
        }else {
            binding.positive.setVisibility(View.GONE);
        }

        binding.negative.setOnClickListener(v -> {
            positiveClicked.set(false);
            dialog.dismiss();
        });

        binding.positive.setOnClickListener(v -> {
            positiveClicked.set(true);
            dialog.dismiss();
        });

        dialog.setOnDismissListener(dialog1 -> {
            if (callback != null){
                callback.onDismiss(positiveClicked.get());
            }
        });

        dialog.show();
    }

    public static void updateMemoryPressure(Dialog dialog, int leftP, int rightP, String unit) {
        if (dialog == null)
            return;

        EditText left = dialog.findViewById(R.id.left);
        EditText right = dialog.findViewById(R.id.right);
        left.setText(UnitUtil.showTwoDigit(UnitUtil.convertPSItoOther(leftP, unit), unit.equals(UnitType.PSI.getType())));
        right.setText(UnitUtil.showTwoDigit(UnitUtil.convertPSItoOther(rightP, unit), unit.equals(UnitType.PSI.getType())));
    }

    public static Dialog showMemorySet(Activity activity, MemoryInfoEntity memoryInfo, boolean isM1, String unit, @NonNull MemoryInfoChangedCallback callback,
                                       @NonNull  MemoryInfoDialogCallback dialogCallback){
        if (activity.isFinishing())
            return null;

        final Dialog dialog = new Dialog(activity);
        dialog.getWindow().setBackgroundDrawable(new ColorDrawable(android.graphics.Color.TRANSPARENT));
        dialog.setCancelable(true);
        Window window = dialog.getWindow();
        WindowManager.LayoutParams wlp = window.getAttributes();

        wlp.flags &= ~WindowManager.LayoutParams.FLAG_DIM_BEHIND;
        window.setAttributes(wlp);

        dialog.requestWindowFeature(Window.FEATURE_NO_TITLE);

        DialogMemorySettingBinding binding = DialogMemorySettingBinding.inflate(activity.getLayoutInflater());

        dialog.setContentView(binding.getRoot());

        binding.title.setText(activity.getString(isM1? R.string.memory1_settings : R.string.memory2_settings));
        binding.name.setText(memoryInfo.getName());
        binding.nameLayout.setHint(activity.getString(isM1 ? R.string.memory1_name : R.string.memory2_name));
        binding.left.setText(UnitUtil.showTwoDigit(UnitUtil.convertPSItoOther(memoryInfo.getLeftValue(), unit), unit.equals(UnitType.PSI.getType())));
        binding.right.setText(UnitUtil.showTwoDigit(UnitUtil.convertPSItoOther(memoryInfo.getRightValue(), unit), unit.equals(UnitType.PSI.getType())));
        binding.left.setHint(String.format(activity.getString(R.string.set_target_title), activity.getString(R.string.left), unit.toUpperCase()));
        binding.right.setHint(String.format(activity.getString(R.string.set_target_title), activity.getString(R.string.right), unit.toUpperCase()));
        binding.getCurrentValue.setOnClickListener(v -> dialogCallback.requestCurrentValue(isM1));

        binding.left.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {

            }

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {

            }

            @Override
            public void afterTextChanged(Editable s) {
                String value = binding.left.getText().toString().trim();

                if (TextUtils.isEmpty(value))
                    value = "0";

                if (Float.parseFloat(value)> UnitUtil.getPressureMaxValue(unit)) {
                    binding.left.setError(String.format(activity.getString(R.string.memory_max), UnitUtil.getPressureMaxValue(unit)));
                    binding.left.requestFocus();
                }
            }
        });

        binding.right.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {

            }

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {

            }

            @Override
            public void afterTextChanged(Editable s) {
                String value = binding.right.getText().toString().trim();
                if (TextUtils.isEmpty(value)) {
                    value = "0";
                }

                if (Float.parseFloat(value)> UnitUtil.getPressureMaxValue(unit)) {
                    binding.right.setError(String.format(activity.getString(R.string.memory_max), UnitUtil.getPressureMaxValue(unit)));
                    binding.right.requestFocus();
                }
            }
        });

        binding.save.setOnClickListener(v -> {
            String newName = binding.name.getText().toString().trim();
            if (TextUtils.isEmpty(newName)) {
                binding.name.setError(activity.getString(R.string.invalid_name));
                binding.name.requestFocus();
                return;
            }

            String left = binding.left.getText().toString().trim();
            String right = binding.right.getText().toString().trim();

            if (TextUtils.isEmpty(left))
                left = "0";

            if (TextUtils.isEmpty(right)) {
                right = "0";
            }

            memoryInfo.setLeftValue(Math.round(UnitUtil.convertValueToPSI(Float.parseFloat(left), unit)));
            memoryInfo.setRightValue(Math.round(UnitUtil.convertValueToPSI(Float.parseFloat(right), unit)));
            memoryInfo.setName(newName);
            callback.onMemoryInfoChanged(memoryInfo, isM1);
            dialog.dismiss();
        });

        dialog.setOnDismissListener(dialog1 -> dialogCallback.onDismissed());

        dialog.show();


        return dialog;
    }

    public static void showMemoryValueSet(Activity activity, MemoryInfoEntity memoryInfo, boolean isM1, String unit,  @NonNull MemoryInfoChangedCallback callback){
        if (activity.isFinishing())
            return;

        final Dialog dialog = new Dialog(activity);
        dialog.getWindow().setBackgroundDrawable(new ColorDrawable(android.graphics.Color.TRANSPARENT));
        dialog.setCancelable(true);
        Window window = dialog.getWindow();
        WindowManager.LayoutParams wlp = window.getAttributes();

        wlp.flags &= ~WindowManager.LayoutParams.FLAG_DIM_BEHIND;
        window.setAttributes(wlp);

        dialog.requestWindowFeature(Window.FEATURE_NO_TITLE);

        DialogMemoryValueSetBinding binding = DialogMemoryValueSetBinding.inflate(activity.getLayoutInflater());

        dialog.setContentView(binding.getRoot());

        binding.title.setText(String.format(activity.getString(isM1? R.string.set_memory1_value : R.string.set_memory2_value), unit.toUpperCase()));
        binding.left.setText(UnitUtil.showTwoDigit(UnitUtil.convertPSItoOther(memoryInfo.getLeftValue(), unit), unit.equals(UnitType.PSI.getType())));
        binding.right.setText(UnitUtil.showTwoDigit(UnitUtil.convertPSItoOther(memoryInfo.getRightValue(), unit), unit.equals(UnitType.PSI.getType())));

        binding.left.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {

            }

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {

            }

            @Override
            public void afterTextChanged(Editable s) {
                String value = binding.left.getText().toString().trim();

                if (TextUtils.isEmpty(value))
                    value = "0";

                if (Float.parseFloat(value)> UnitUtil.getPressureMaxValue(unit)) {
                    binding.left.setError(String.format(activity.getString(R.string.memory_max), UnitUtil.getPressureMaxValue(unit)));
                    binding.left.requestFocus();
                }
            }
        });

        binding.right.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {

            }

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {

            }

            @Override
            public void afterTextChanged(Editable s) {
                String value = binding.right.getText().toString().trim();
                if (TextUtils.isEmpty(value)) {
                    value = "0";
                }

                if (Float.parseFloat(value)> UnitUtil.getPressureMaxValue(unit)) {
                    binding.right.setError(String.format(activity.getString(R.string.memory_max), UnitUtil.getPressureMaxValue(unit)));
                    binding.right.requestFocus();
                }
            }
        });


        binding.set.setOnClickListener(v -> {
            String left = binding.left.getText().toString().trim();
            String right = binding.right.getText().toString().trim();

            if (TextUtils.isEmpty(left))
                left = "0";

            if (TextUtils.isEmpty(right)) {
                right = "0";
            }

            memoryInfo.setLeftValue(Math.round(UnitUtil.convertValueToPSI(Float.parseFloat(left), unit)));
            memoryInfo.setRightValue(Math.round(UnitUtil.convertValueToPSI(Float.parseFloat(right), unit)));
            callback.onMemoryInfoChanged(memoryInfo, isM1);
            dialog.dismiss();
        });

        dialog.show();
    }

    public static void showTargetPressureSetDialog(Activity activity, float leftValue, float rightValue, String unit, @NonNull TargetValueCallback callback){
        if (activity.isFinishing())
            return;

        final Dialog dialog = new Dialog(activity);
        dialog.getWindow().setBackgroundDrawable(new ColorDrawable(android.graphics.Color.TRANSPARENT));
        dialog.setCancelable(true);
        Window window = dialog.getWindow();
        WindowManager.LayoutParams wlp = window.getAttributes();

        wlp.flags &= ~WindowManager.LayoutParams.FLAG_DIM_BEHIND;
        window.setAttributes(wlp);

        dialog.requestWindowFeature(Window.FEATURE_NO_TITLE);

        DialogTargetPressureSetBinding binding = DialogTargetPressureSetBinding.inflate(activity.getLayoutInflater());

        dialog.setContentView(binding.getRoot());

        binding.leftTitle.setText(String.format(activity.getString(R.string.set_target_title), activity.getString(R.string.left), unit.toUpperCase()));
        binding.rightTitle.setText(String.format(activity.getString(R.string.set_target_title), activity.getString(R.string.right), unit.toUpperCase()));
        binding.leftValue.setText(UnitUtil.showTwoDigit(leftValue, unit.equals(UnitType.PSI.getType())));
        binding.rightValue.setText(UnitUtil.showTwoDigit(rightValue, unit.equals(UnitType.PSI.getType())));

        binding.set.setOnClickListener(v -> {
            String leftTarget = binding.leftValue.getText().toString().trim();
            String rightTarget = binding.rightValue.getText().toString().trim();

            if (TextUtils.isEmpty(leftTarget))
                leftTarget = "0";

            if (TextUtils.isEmpty(rightTarget))
                rightTarget = "0";

            callback.onTargetValueSet(Float.parseFloat(leftTarget), Float.parseFloat(rightTarget));
            dialog.dismiss();
        });

        binding.leftValue.setOnFocusChangeListener(new View.OnFocusChangeListener() {
            @Override
            public void onFocusChange(View v, boolean hasFocus) {
                binding.leftValue.setBackgroundResource(hasFocus?R.color.transparent : R.color.gray);
                binding.leftDivider.setBackgroundResource(hasFocus?R.color.colorAccent : R.color.black);
            }
        });

        binding.rightValue.setOnFocusChangeListener(new View.OnFocusChangeListener() {
            @Override
            public void onFocusChange(View v, boolean hasFocus) {
                binding.rightValue.setBackgroundResource(hasFocus?R.color.transparent : R.color.gray);
                binding.rightDivider.setBackgroundResource(hasFocus?R.color.colorAccent : R.color.black);
            }
        });

        binding.leftValue.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {

            }

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {

            }

            @Override
            public void afterTextChanged(Editable s) {
                String value = binding.leftValue.getText().toString().trim();
                if (TextUtils.isEmpty(value)) {
                    value = "0";
                }

                if (Float.parseFloat(value)> UnitUtil.getPressureMaxValue(unit)) {
                    binding.leftValue.setError(String.format(activity.getString(R.string.memory_max), UnitUtil.getPressureMaxValue(unit)));
                    binding.leftValue.requestFocus();
                }
            }
        });

        binding.rightValue.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {

            }

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {

            }

            @Override
            public void afterTextChanged(Editable s) {
                String value = binding.rightValue.getText().toString().trim();
                if (TextUtils.isEmpty(value)) {
                    value = "0";
                }

                if (Float.parseFloat(value)> UnitUtil.getPressureMaxValue(unit)) {
                    binding.rightValue.setError(String.format(activity.getString(R.string.memory_max), UnitUtil.getPressureMaxValue(unit)));
                    binding.rightValue.requestFocus();
                }
            }
        });

        dialog.show();
    }

    public static void showUnitDialog(Activity activity, String currentType, @NonNull UnitChanged callback){
        if (activity.isFinishing())
            return;

        final Dialog dialog = new Dialog(activity);
        dialog.getWindow().setBackgroundDrawable(new ColorDrawable(android.graphics.Color.TRANSPARENT));
        dialog.setCancelable(true);
        Window window = dialog.getWindow();
        WindowManager.LayoutParams wlp = window.getAttributes();

        wlp.flags &= ~WindowManager.LayoutParams.FLAG_DIM_BEHIND;
        window.setAttributes(wlp);

        dialog.requestWindowFeature(Window.FEATURE_NO_TITLE);

        DialogUnitBinding binding = DialogUnitBinding.inflate(activity.getLayoutInflater());

        dialog.setContentView(binding.getRoot());

        binding.title.setText(activity.getString(R.string.units));

        if (currentType.equals(UnitType.KPA.getType())) {
            binding.kpa.setChecked(true);
        }else if (currentType.equals(UnitType.BAR.getType())) {
            binding.bar.setChecked(true);
        }else {
            binding.psi.setChecked(true);
        }
        binding.set.setOnClickListener(v -> {
            int radioId = binding.unitGroup.getCheckedRadioButtonId();
            if (radioId == R.id.psi) {
                callback.unitChanged(UnitType.PSI.getType());
            }else if (radioId == R.id.bar) {
                callback.unitChanged(UnitType.BAR.getType());
            }else {
                callback.unitChanged(UnitType.KPA.getType());
            }

            dialog.dismiss();
        });

        dialog.show();
    }

    public static void showSpringSetupDialog(Activity activity, boolean isLeftRight, @Nullable SpringSetupChanged callback){
        if (activity.isFinishing())
            return;

        final Dialog dialog = new Dialog(activity);
        dialog.getWindow().setBackgroundDrawable(new ColorDrawable(android.graphics.Color.TRANSPARENT));
        dialog.setCancelable(true);
        Window window = dialog.getWindow();
        WindowManager.LayoutParams wlp = window.getAttributes();

        wlp.flags &= ~WindowManager.LayoutParams.FLAG_DIM_BEHIND;
        window.setAttributes(wlp);

        dialog.requestWindowFeature(Window.FEATURE_NO_TITLE);

        DialogSpringsetupBinding binding = DialogSpringsetupBinding.inflate(activity.getLayoutInflater());

        dialog.setContentView(binding.getRoot());

        binding.title.setText(activity.getString(R.string.spring_setup));
        binding.leftRight.setText(CommonUtils.generateTwoLineText(activity.getString(R.string.left), activity.getString(R.string.right)));
        binding.frontRear.setText(CommonUtils.generateTwoLineText(activity.getString(R.string.front), activity.getString(R.string.rear)));

        binding.leftRight.setChecked(isLeftRight);
        binding.frontRear.setChecked(!isLeftRight);

        binding.cancel.setOnClickListener(view -> dialog.dismiss());
        
        binding.set.setOnClickListener(v -> {
            if (callback != null)
                callback.springSetupChanged(binding.leftRight.isChecked());

            dialog.dismiss();
        });

        dialog.show();
    }

    private static int getSelectedSensitivityLevel(DialogSensitivityLevelBinding binding) {
        int checkedId = binding.sensitivityGroup.getCheckedRadioButtonId();
    // conversion from radio button to internal value
        if (checkedId == R.id.sensitivity_high) {
            return 0;  // HIGH (top button)
        } else if (checkedId == R.id.sensitivity_medium) {
            return 1;  // MEDIUM
        } else if (checkedId == R.id.sensitivity_low) {
            return 2;  // LOW
        } else if (checkedId == R.id.sensitivity_off) {
            return 3;  // OFF (bottom button)
        }
        return -1; // (shouldn't happen)
    }


    public static void showSensitivityLevelDialog(Activity activity, int currentSensitivity, @Nullable SensitivityLevelChanged callback){

        if (activity.isFinishing())
            return;

        final Dialog dialog = new Dialog(activity);
        dialog.getWindow().setBackgroundDrawable(new ColorDrawable(android.graphics.Color.TRANSPARENT));
        dialog.setCancelable(true);
        Window window = dialog.getWindow();
        WindowManager.LayoutParams wlp = window.getAttributes();

        wlp.flags &= ~WindowManager.LayoutParams.FLAG_DIM_BEHIND;
        window.setAttributes(wlp);

        dialog.requestWindowFeature(Window.FEATURE_NO_TITLE);

        DialogSensitivityLevelBinding binding = DialogSensitivityLevelBinding.inflate(activity.getLayoutInflater());

        dialog.setContentView(binding.getRoot());
        callback.sensitivityLevelChanged( -1 );  // force read
        binding.sensitivityGroup.clearCheck();
        // similar to re-reading after write--async wait for device response
        new Handler().postDelayed(new Runnable() {
            @Override
            public void run() {
                   switch (callback.getSensitivityLevel()) {
                        case 0:
                           binding.sensitivityGroup.check(R.id.sensitivity_high);
                           break;
                        case 1:
                          binding.sensitivityGroup.check(R.id.sensitivity_medium);
                          break;
                        case 2:
                          binding.sensitivityGroup.check(R.id.sensitivity_low);
                          break;
                        case 3:
                           binding.sensitivityGroup.check(R.id.sensitivity_off);
                          break;
                       default:
                         // Clear all selections if invalid value
                           binding.sensitivityGroup.clearCheck();
                           break;
        }}
        }, 300);

        binding.cancel.setOnClickListener(view -> dialog.dismiss());

        binding.set.setOnClickListener(v -> {
            // Use the selectedSensitivity value (0=HIGH, 1=MEDIUM, 2=LOW, 3=OFF)
            if (callback != null) {
                int selectedSensitivity = getSelectedSensitivityLevel( binding );
                callback.sensitivityLevelChanged(selectedSensitivity);
            }

            dialog.dismiss();
        });

        dialog.show();
    }


    public static void showTargetPSISetDialog(Activity activity, float auxValue, String unit, @NonNull TargetPSICallback callback){
        if (activity.isFinishing())
            return;

        final Dialog dialog = new Dialog(activity);
        dialog.getWindow().setBackgroundDrawable(new ColorDrawable(android.graphics.Color.TRANSPARENT));
        dialog.setCancelable(true);
        Window window = dialog.getWindow();
        WindowManager.LayoutParams wlp = window.getAttributes();

        wlp.flags &= ~WindowManager.LayoutParams.FLAG_DIM_BEHIND;
        window.setAttributes(wlp);

        dialog.requestWindowFeature(Window.FEATURE_NO_TITLE);

        DialogTargetPsiBinding binding = DialogTargetPsiBinding.inflate(activity.getLayoutInflater());

        dialog.setContentView(binding.getRoot());
        binding.psi.setText(String.valueOf(auxValue));
        binding.title.setText(String.format(activity.getString(R.string.set_target_psi), unit.toUpperCase()));
        binding.psi.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {

            }

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {

            }

            @Override
            public void afterTextChanged(Editable s) {
                String value = binding.psi.getText().toString().trim();

                if (TextUtils.isEmpty(value))
                    value = "0";

                int max = Math.round(UnitUtil.convertPSItoOther(150, unit));
                if (Float.parseFloat(value)> max) {
                    binding.psi.setError(String.format(activity.getString(R.string.memory_max), max));
                    binding.psi.requestFocus();
                }
            }
        });

        binding.set.setOnClickListener(v -> {

            String psi = binding.psi.getText().toString().trim();

            if (TextUtils.isEmpty(psi))
                psi = "0";

            callback.targetPSIChanged(Float.parseFloat(psi));
            dialog.dismiss();
        });

        dialog.show();
    }

    public static void showPinCodeSetDialog(Activity activity, String pinCode, @NonNull PinCodeCallback callback){
        if (activity.isFinishing())
            return;

        final Dialog dialog = new Dialog(activity);
        dialog.getWindow().setBackgroundDrawable(new ColorDrawable(android.graphics.Color.TRANSPARENT));
        dialog.setCancelable(true);
        Window window = dialog.getWindow();
        WindowManager.LayoutParams wlp = window.getAttributes();

        wlp.flags &= ~WindowManager.LayoutParams.FLAG_DIM_BEHIND;
        window.setAttributes(wlp);

        dialog.requestWindowFeature(Window.FEATURE_NO_TITLE);

        DialogPinSetBinding binding = DialogPinSetBinding.inflate(activity.getLayoutInflater());

        dialog.setContentView(binding.getRoot());
        binding.pincode.setText(pinCode);
        binding.cancel.setOnClickListener(view -> dialog.dismiss());

        binding.set.setOnClickListener(v -> {

            String pin = binding.pincode.getText().toString().trim();
            if (TextUtils.isEmpty(pin) || pin.length() < 6) {
                binding.pincode.setError(activity.getString(R.string.pin_code_error));
                binding.pincode.requestFocus();
                return;
            }


            callback.onPinSet(Integer.parseInt(pin));
            dialog.dismiss();
        });

        dialog.show();
    }
}
