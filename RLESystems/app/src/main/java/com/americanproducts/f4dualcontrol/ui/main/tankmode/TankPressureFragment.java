package com.americanproducts.f4dualcontrol.ui.main.tankmode;

import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.content.IntentFilter;
import android.text.Editable;
import android.text.InputType;
import android.text.TextUtils;
import android.text.TextWatcher;
import android.view.LayoutInflater;
import android.view.View;

import androidx.lifecycle.ViewModelProviders;
import androidx.localbroadcastmanager.content.LocalBroadcastManager;
import androidx.navigation.fragment.NavHostFragment;

import com.americanproducts.f4dualcontrol.R;
import com.americanproducts.f4dualcontrol.core.enums.UUIDType;
import com.americanproducts.f4dualcontrol.core.enums.UnitType;
import com.americanproducts.f4dualcontrol.core.utils.ByteUtil;
import com.americanproducts.f4dualcontrol.core.utils.UnitUtil;
import com.americanproducts.f4dualcontrol.data.AppConst;
import com.americanproducts.f4dualcontrol.data.device.WriteObject;
import com.americanproducts.f4dualcontrol.databinding.FragmentTankPressureBinding;
import com.americanproducts.f4dualcontrol.ui.base.BaseFragment;

public class TankPressureFragment extends BaseFragment<FragmentTankPressureBinding> {

    public static String LEFT_PRESSURE = "left_pressure";
    public static String RIGHT_PRESSURE = "right_pressure";

    private static int TANK_HIGH_MAX = 170;
    private static int TANK_HIGH_MIN = 25;
    private static int TANK_LOW_MAX = 160;
    private static int TANK_LOW_MIN = 15;
    private static int DELTA = 10;

    private int currentTankHigh;
    private int currentTankLow;

    private float leftPressure = 0, rightPressure = 0;

    private TankPressureViewModel viewModel;
    private float highestBag;

    private BroadcastReceiver disconnectedReceiver = new BroadcastReceiver() {
        @Override
        public void onReceive(Context context, Intent intent) {
            NavHostFragment.findNavController(TankPressureFragment.this).navigateUp();
        }
    };

    private BroadcastReceiver tankModeChangedReceiver = new BroadcastReceiver() {
        @Override
        public void onReceive(Context context, Intent intent) {
            boolean isOn = intent.getBooleanExtra(AppConst.BROADCAST_DATA_TANK_MODE, false);
            updateTankUI(isOn);
        }
    };

    private BroadcastReceiver leftPressureChangedReceiver = new BroadcastReceiver() {
        @Override
        public void onReceive(Context context, Intent intent) {
            leftPressure = intent.getFloatExtra(LEFT_PRESSURE, 0f);
            highestBag = Math.max(leftPressure, rightPressure);
        }
    };

    private BroadcastReceiver rightPressureChangedReceiver = new BroadcastReceiver() {
        @Override
        public void onReceive(Context context, Intent intent) {
            rightPressure = intent.getFloatExtra(RIGHT_PRESSURE, 0f);
            highestBag = Math.max(leftPressure, rightPressure);
        }
    };

    @Override
    public FragmentTankPressureBinding inflateBinding(LayoutInflater layoutInflater) {
        return FragmentTankPressureBinding.inflate(layoutInflater);
    }

    @Override
    public void initializeUI() {

        setInputType();

        boolean tankMode = false;
        if (getArguments() != null) {
            tankMode = getArguments().getBoolean(AppConst.BROADCAST_DATA_TANK_MODE);
            leftPressure = getArguments().getFloat(LEFT_PRESSURE);
            rightPressure = getArguments().getFloat(RIGHT_PRESSURE);
        }

        highestBag = Math.max(leftPressure, rightPressure);
        updateTankUI(tankMode);

        binding.highInstruction.setText(String.format(getString(R.string.tank_high_instrution), String.valueOf(convertPSIValueToTwoDigit(10)), sharedHelper.getCurrentUnit().toUpperCase()));
        binding.lowInstruction.setText(String.format(getString(R.string.tank_low_instrution), String.valueOf(convertPSIValueToTwoDigit(10)), sharedHelper.getCurrentUnit().toUpperCase()));

        binding.titlebar.title.setText(getString(R.string.tank_pressure));
        binding.titlebar.back.setOnClickListener(v -> NavHostFragment.findNavController(this).navigateUp());

        binding.tankValueHigh.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {

            }

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {

            }

            @Override
            public void afterTextChanged(Editable s) {
                checkSetBtn();
            }


        });

        binding.tankValueLow.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {

            }

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {

            }

            @Override
            public void afterTextChanged(Editable s) {
                binding.tankValueHigh.setError(null);
                binding.tankValueLow.setError(null);
                checkSetBtn();

            }
        });

        binding.tankMode.setOnClickListener(v -> viewModel.addWriteData(new WriteObject(UUIDType.CONTROL_TANK_MODE, ByteUtil.intToByteArray(binding.tankMode.isChecked() ? 1 : 0, 1))));
        binding.set.setOnClickListener(v -> setValues());

        LocalBroadcastManager.getInstance(requireActivity()).registerReceiver(disconnectedReceiver, new IntentFilter(AppConst.BROADCAST_DEVICE_DISCONNECTED));
        LocalBroadcastManager.getInstance(requireActivity()).registerReceiver(tankModeChangedReceiver, new IntentFilter(AppConst.BROADCAST_TANK_MODE_ON));
        LocalBroadcastManager.getInstance(requireActivity()).registerReceiver(leftPressureChangedReceiver, new IntentFilter(AppConst.BROADCAST_LEFT_PRESSURE_CHANGED));
        LocalBroadcastManager.getInstance(requireActivity()).registerReceiver(rightPressureChangedReceiver, new IntentFilter(AppConst.BROADCAST_RIGHT_PRESSURE_CHANGED));
    }

    @Override
    public void initializeVM() {
        viewModel = ViewModelProviders.of(this, viewModelFactory).get(TankPressureViewModel.class);
    }

    @Override
    protected void observeViewModel() {
        autoDispose(viewModel.tankHighChanged().subscribe(data->{
            currentTankHigh = data;
            binding.tankValueHigh.setText(String.valueOf(convertPSIValueToTwoDigit(currentTankHigh)));
        }));

        autoDispose(viewModel.tankLowChanged().subscribe(data->{
            currentTankLow = data;
            binding.tankValueLow.setText(String.valueOf(convertPSIValueToTwoDigit(data)));
        }));
    }

    @Override
    public void onDestroy() {
        super.onDestroy();

        viewModel.stopNotify();

        LocalBroadcastManager.getInstance(requireActivity()).unregisterReceiver(disconnectedReceiver);
        LocalBroadcastManager.getInstance(requireActivity()).unregisterReceiver(tankModeChangedReceiver);
        LocalBroadcastManager.getInstance(requireActivity()).unregisterReceiver(leftPressureChangedReceiver);
        LocalBroadcastManager.getInstance(requireActivity()).unregisterReceiver(rightPressureChangedReceiver);
    }

    private float convertPSIValueToTwoDigit(float psiValue) {
        return UnitUtil.getTwoDigitFormat(UnitUtil.convertPSItoOther(psiValue, sharedHelper.getCurrentUnit()),
                sharedHelper.getCurrentUnit().equals(UnitType.PSI.getType()));
    }

    private int convertOtherValueToPSI(float value) {
        return Math.round(UnitUtil.convertValueToPSI(value, sharedHelper.getCurrentUnit()));
    }

    private void setInputType() {
        if (sharedHelper.getCurrentUnit().equals(UnitType.PSI.getType())) {
            binding.tankValueHigh.setInputType(InputType.TYPE_CLASS_NUMBER | InputType.TYPE_NUMBER_FLAG_SIGNED);
            binding.tankValueLow.setInputType(InputType.TYPE_CLASS_NUMBER | InputType.TYPE_NUMBER_FLAG_SIGNED);
        }else {
            binding.tankValueHigh.setInputType(InputType.TYPE_CLASS_NUMBER | InputType.TYPE_NUMBER_FLAG_DECIMAL);
            binding.tankValueLow.setInputType(InputType.TYPE_CLASS_NUMBER | InputType.TYPE_NUMBER_FLAG_DECIMAL);
        }
    }

    private void checkSetBtn() {

        String highValue = binding.tankValueHigh.getText().toString().trim();
        if (TextUtils.isEmpty(highValue) || highValue.equals(".")){
            binding.tankValueHigh.setError(getString(R.string.invalid));
            binding.set.setEnabled(false);
            return;
        }

        String lowValue = binding.tankValueLow.getText().toString().trim();
        if (TextUtils.isEmpty(lowValue) || lowValue.equals(".")) {
            binding.tankValueLow.setError(getString(R.string.invalid));
            binding.set.setEnabled(false);
            return;
        }

        int high = convertOtherValueToPSI(Float.parseFloat(highValue));
        int low = convertOtherValueToPSI(Float.parseFloat(lowValue));

          /*   1)  */
        if (high > TANK_HIGH_MAX) {
            binding.tankValueHigh.setError(String.format(getString(R.string.max_value), String.valueOf(convertPSIValueToTwoDigit(TANK_HIGH_MAX)), sharedHelper.getCurrentUnit().toUpperCase()));
            binding.set.setEnabled(false);
            return;
        }

        /*   2),  3)   */
        int highMinMax = Math.round(Math.max(TANK_HIGH_MIN, highestBag + 20));
        if (high < highMinMax) {
            binding.tankValueHigh.setError(String.format(getString(R.string.min_value), String.valueOf(convertPSIValueToTwoDigit(highMinMax)), sharedHelper.getCurrentUnit().toUpperCase()));
            binding.set.setEnabled(false);
            return;
        }
        //tank high is accepted

        /*   5)  */
        if (low > high - 10) {
            binding.tankValueLow.setError(String.format(getString(R.string.max_value), String.valueOf(convertPSIValueToTwoDigit(high-10)), sharedHelper.getCurrentUnit().toUpperCase()));
            binding.set.setEnabled(false);
            return;
        }

        /*    6)  , 4) from low  */
        int lowMinMax = Math.round(Math.max(high - 40, highestBag + 10));
        if (low < lowMinMax) {
            binding.tankValueLow.setError(String.format(getString(R.string.min_value), String.valueOf(convertPSIValueToTwoDigit(lowMinMax)), sharedHelper.getCurrentUnit().toUpperCase()));
            binding.set.setEnabled(false);
            return;
        }

        if (currentTankHigh == high && currentTankLow == low){
            binding.set.setEnabled(false);
            return;
        }

        binding.set.setEnabled(true);
    }

    private void updateTankUI(boolean isOn) {
        binding.tankMode.setChecked(isOn);
        binding.valueParent.setVisibility(isOn ? View.VISIBLE : View.GONE);
        binding.set.setVisibility(isOn ? View.VISIBLE : View.GONE);
        binding.instruction.setVisibility(isOn ? View.VISIBLE : View.GONE);
    }

    private void setValues() {
        String highValue = binding.tankValueHigh.getText().toString().trim();
        String lowValue = binding.tankValueLow.getText().toString().trim();

        int highPSI = convertOtherValueToPSI(Float.parseFloat(highValue));
        int lowPSI = convertOtherValueToPSI(Float.parseFloat(lowValue));

        viewModel.addWriteData(new WriteObject(UUIDType.CONTROL_TANK_HIGH, ByteUtil.intToByteArray(highPSI, 1)));
        viewModel.addWriteData(new WriteObject(UUIDType.CONTROL_TANK_LOW, ByteUtil.intToByteArray(lowPSI, 1)));
    }
}
