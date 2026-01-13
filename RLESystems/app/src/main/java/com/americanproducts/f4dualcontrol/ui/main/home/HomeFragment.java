package com.americanproducts.f4dualcontrol.ui.main.home;

import static com.americanproducts.f4dualcontrol.core.enums.UUIDType.CONTROL_BLE_PIN_SETTINGS;

import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.content.IntentFilter;
import android.os.Bundle;
import android.os.Handler;
import android.text.TextUtils;
import android.view.LayoutInflater;
import android.view.View;

import androidx.core.view.GravityCompat;
import androidx.lifecycle.ViewModelProviders;
import androidx.localbroadcastmanager.content.LocalBroadcastManager;
import androidx.navigation.fragment.NavHostFragment;

import com.americanproducts.f4dualcontrol.BuildConfig;
import com.americanproducts.f4dualcontrol.R;
import com.americanproducts.f4dualcontrol.core.customview.TargetView;
import com.americanproducts.f4dualcontrol.core.enums.UUIDType;
import com.americanproducts.f4dualcontrol.core.enums.UnitType;
import com.americanproducts.f4dualcontrol.core.interfaces.DialogButtonCallback;
import com.americanproducts.f4dualcontrol.core.interfaces.OTACallback;
import com.americanproducts.f4dualcontrol.core.interfaces.PinCodeCallback;
import com.americanproducts.f4dualcontrol.core.interfaces.SensitivityLevelChanged;
import com.americanproducts.f4dualcontrol.core.interfaces.SpringSetupChanged;
import com.americanproducts.f4dualcontrol.core.interfaces.TargetValueCallback;
import com.americanproducts.f4dualcontrol.core.interfaces.UnitChanged;
import com.americanproducts.f4dualcontrol.core.utils.ByteUtil;
import com.americanproducts.f4dualcontrol.core.utils.CommonUtils;
import com.americanproducts.f4dualcontrol.core.utils.DialogUtils;
import com.americanproducts.f4dualcontrol.core.utils.FirmwareUtil;
import com.americanproducts.f4dualcontrol.core.utils.UnitUtil;
import com.americanproducts.f4dualcontrol.data.AppConst;
import com.americanproducts.f4dualcontrol.data.device.ReadNotifyObject;
import com.americanproducts.f4dualcontrol.data.device.WriteObject;
import com.americanproducts.f4dualcontrol.data.other.MemoryInfoEntity;
import com.americanproducts.f4dualcontrol.databinding.FragmentHomeBinding;
import com.americanproducts.f4dualcontrol.ui.base.BaseFragment;
import com.americanproducts.f4dualcontrol.ui.main.MainViewModel;
import com.americanproducts.f4dualcontrol.ui.main.WebViewActivity;
import com.americanproducts.f4dualcontrol.ui.main.tankmode.TankPressureFragment;

public class HomeFragment extends BaseFragment<FragmentHomeBinding> implements UnitChanged, SpringSetupChanged, SensitivityLevelChanged, OTACallback {

    private TargetView leftTargetView, rightTargetView, bothTargetView;

    private MainViewModel viewModel;
    private MemoryInfoEntity m1Info, m2Info;
    private FirmwareUtil firmwareUtil;
    private float currentLeftPressure = 0, currentRightPressure = 0, currentSupPressure = 0;
    private float currentLeftTarget = 0, currentRightTarget = 0;
    private int faultStatus = 0; //0 : good, 1 : warning, 2 : fault

    private int fwVersion = -1;

    private boolean shouldCheckFirmwareAgain = false;

    private boolean isLeftRightMode = true;
    private int sensitivityLevel = 0;

    private enum Target {
        LEFT,
        BOTH,
        RIGHT
    }

    private BroadcastReceiver firmwareUpdatedReceiver = new BroadcastReceiver() {
        @Override
        public void onReceive(Context context, Intent intent) {
            shouldCheckFirmwareAgain = false;
        }
    };

    @Override
    public FragmentHomeBinding inflateBinding(LayoutInflater layoutInflater) {
        return FragmentHomeBinding.inflate(layoutInflater);
    }

    @Override
    public void initializeUI() {
        firmwareUtil = new FirmwareUtil(requireActivity(), this);

        m1Info = new MemoryInfoEntity();
        m2Info = new MemoryInfoEntity();

        binding.titleBar.back.setVisibility(View.GONE);
        binding.titleBar.title.setText(getString(R.string.pressure));
        binding.titleBar.settings.setVisibility(View.VISIBLE);

        //set target
        setTarget(Target.LEFT);
        setTarget(Target.BOTH);
        setTarget(Target.RIGHT);

        binding.titleBar.settings.setOnClickListener(v -> binding.drawer.openDrawer(GravityCompat.END));
        binding.navigationMenu.navBack.setOnClickListener(v -> binding.drawer.closeDrawers());
        binding.navigationMenu.units.setOnClickListener(v -> DialogUtils.showUnitDialog(requireActivity(), sharedHelper.getCurrentUnit(), this));
        binding.navigationMenu.faults.setOnClickListener(v -> goFault());
        binding.navigationMenu.contactUs.setOnClickListener(v -> goContact());
        binding.navigationMenu.status.setOnClickListener(v -> goStatus());
        binding.navigationMenu.debug.setOnClickListener(v -> goDebug());
        binding.navigationMenu.auxPort.setOnClickListener(v -> goAux());
        binding.navigationMenu.tankMode.setOnClickListener(v -> goTanKPressure());
        binding.navigationMenu.data.setOnClickListener(v -> goData());
        binding.navigationMenu.config.setOnClickListener(v -> goConfig());
        binding.navigationMenu.bluetoothSettings.setOnClickListener(view -> viewModel.addReadNotifyData(new ReadNotifyObject(CONTROL_BLE_PIN_SETTINGS, ReadNotifyObject.DataType.READ)));
        binding.navigationMenu.springSetup.setOnClickListener(view-> DialogUtils.showSpringSetupDialog(requireActivity(), isLeftRightMode, this));
        binding.navigationMenu.sensitivityLevel.setOnClickListener(view-> DialogUtils.showSensitivityLevelDialog(requireActivity(), sensitivityLevel, this));

        binding.navigationMenu.memorySettings.setOnClickListener(v -> goMemorySettings());

        binding.indicatorParent.setOnClickListener(view -> goFault());

        binding.m1Parent.setOnClickListener(v -> setLeftRightFromMemoryInfo(true));
        binding.m2Parent.setOnClickListener(v -> setLeftRightFromMemoryInfo(false));
        binding.navigationMenu.firmware.setOnClickListener(v -> goFirmware());

        binding.navigationMenu.config.setVisibility(BuildConfig.DEBUG? View.VISIBLE : View.GONE);

        updateUI();
        updateFaultStatus();

        LocalBroadcastManager.getInstance(requireActivity()).registerReceiver(firmwareUpdatedReceiver, new IntentFilter(AppConst.BROADCAST_FIRMWARE_UPDATED));

    }

    @Override
    public void initializeVM() {
        viewModel = ViewModelProviders.of(requireActivity(), viewModelFactory).get(MainViewModel.class);
        viewModel.readSpringMode();


       // viewModel.readSensitivityLevel();
    }

    @Override
    public void observeViewModel() {
        autoDispose(viewModel.deviceDisconnected().subscribe(data->{
            if (data) {
                sendDisconnectBroadcast();
                NavHostFragment.findNavController(HomeFragment.this).navigateUp();
            }
        }));

        autoDispose(viewModel.leftPressureChanged().subscribe(data->{
            requireActivity().runOnUiThread(() -> {
                binding.gaugeView.setLeftProgress(data, true);
                currentLeftPressure = data;
                binding.leftValue.setText(UnitUtil.showTwoDigit(UnitUtil.convertPSItoOther(data, sharedHelper.getCurrentUnit()), sharedHelper.getCurrentUnit().equals(UnitType.PSI.getType())));
            });
        }));

        autoDispose(viewModel.rightPressureChanged().subscribe(data->{
            requireActivity().runOnUiThread(() -> {
                binding.gaugeView.setRightProgress(data, true);
                currentRightPressure = data;
                binding.rightValue.setText(UnitUtil.showTwoDigit(UnitUtil.convertPSItoOther(data, sharedHelper.getCurrentUnit()), sharedHelper.getCurrentUnit().equals(UnitType.PSI.getType())));
            });
        }));

        autoDispose(viewModel.leftTargetChanged().subscribe(data->{
            requireActivity().runOnUiThread(()->{
                currentLeftTarget = data;
                leftTargetView.setTargetValue(UnitUtil.convertPSItoOther(data, leftTargetView.getUnit()));
                sendPressureChangedBroadcast(true, data);

            });
        }));

        autoDispose(viewModel.rightTargetChanged().subscribe(data->{
            requireActivity().runOnUiThread(()->{
                currentRightTarget = data;
                rightTargetView.setTargetValue(UnitUtil.convertPSItoOther(data, rightTargetView.getUnit()));
                sendPressureChangedBroadcast(false, data);

            });
        }));

        autoDispose(viewModel.m1NameChanged().subscribe(data->{
            m1Info.setName(data);
            updateMemoryButton(true);
        }));

        autoDispose(viewModel.m2NameChanged().subscribe(data->{
            m2Info.setName(data);
            updateMemoryButton(false);
        }));

        autoDispose(viewModel.m1LeftPressureChanged().subscribe(data->{
            m1Info.setLeftValue(data);
            updateMemoryButton(true);
        }));

        autoDispose(viewModel.m2LeftPressureChanged().subscribe(data->{
            m2Info.setLeftValue(data);
            updateMemoryButton(false);
        }));

        autoDispose(viewModel.m1RightPressureChanged().subscribe(data->{
            m1Info.setRightValue(data);
            updateMemoryButton(true);
        }));

        autoDispose(viewModel.m2RightPressureChanged().subscribe(data->{
            m2Info.setRightValue(data);
            updateMemoryButton(false);
        }));

        //fault status
        autoDispose(viewModel.faultChanged().subscribe(this::parseFaultData));

        autoDispose(viewModel.getFWVersion().subscribe(data->{
            this.fwVersion = data;
        }));

        autoDispose(viewModel.getHWVersion().subscribe(data->{
            if (firmwareUtil != null) {
                firmwareUtil.setCurrentHWVersion(data);
                firmwareUtil.init();
            }
        }));

        autoDispose(viewModel.getPinCode().subscribe(data->{
            if (data < 0) {
                showPINCodeDialog("");
            }else {
                String formatted = String.format("%06d", data);
                showPINCodeDialog(formatted);
            }
        }));

        autoDispose(viewModel.tankModeChanged().subscribe(data->{
            binding.tankParent.setVisibility(data? View.VISIBLE : View.GONE);
            sendTankModeChangedBroadcast(data);
        }));

        autoDispose(viewModel.supPressureChanged().subscribe(data->{
            currentSupPressure = data;
            updateTankValue();
        }));

        autoDispose(viewModel.varDataChanged().subscribe(data->{
            requireActivity().runOnUiThread(new Runnable() {
                @Override
                public void run() {
                    if (data.length < 6) {
                        return;
                    }

                    byte[] id = new byte[2];
                    byte[] varData = new byte[4];

                    System.arraycopy(data, 0, id, 0, 2);
                    System.arraycopy(data, 2, varData, 0, 4);

                    if (ByteUtil.byteToInt16(id) == ByteUtil.VAR_CONFIG_SPRING_MODE) {
                       isLeftRightMode = ByteUtil.byteToInt32(varData) == 0;
                        updateSpringMode();
                    }
                    if (ByteUtil.byteToInt16(id) == ByteUtil.VAR_CONFIG_SENSITIVITY_LEVEL) {
                        sensitivityLevel = ByteUtil.byteToInt32(varData);
                    }
                }
            });
        }));
    }

    private void parseFaultData(byte[] data) {
        if (data.length != 4)
            return;


        faultStatus = isFault(data[0]) ? 2 : 0;
        updateFaultStatus();
    }

    private boolean isFault(byte data) {
        if ((data & 0x01) == 0x01){
            sendCompressorFaultBroadcast(true);
            return true;
        }

        sendCompressorFaultBroadcast(false);

        if ((data & 0x02) == 0x02){
            return true;
        }

        if ((data & 0x04) == 0x04){
            return true;
        }

        if ((data & 0x08) == 0x08){
            return true;
        }

        if ((data & 0x10) == 0x10){
            return true;
        }

        if ((data & 0x20) == 0x20){
            return true;
        }

        if ((data & 0x40) == 0x40){
            return true;
        }

        if ((data & 0x80) == 0x80){
            return true;
        }

        return false;
    }

    private void updateFaultStatus() {
        binding.indicatorParent.setVisibility(faultStatus == 0 ? View.GONE : View.VISIBLE);
        if (faultStatus != 0) {
            binding.faultIndicatorLabel.setText(faultStatus == 1 ? R.string.warning : R.string.faults);
            binding.faultIndicatorLabel.setTextColor(getResources().getColor(faultStatus == 1 ? R.color.orange : R.color.colorPrimary));
            binding.faultIndicatorImg.setColorFilter(getResources().getColor(faultStatus == 1 ? R.color.orange : R.color.colorPrimary));
        }
    }

    private void showOADConfirmDialog(boolean shouldExitApp) {
        DialogUtils.showAlertDialog(requireActivity(), getString(R.string.firmware_update_available), shouldExitApp? getString(R.string.firmware_update_des_force) : getString(R.string.firmware_update_des),
                getString(R.string.upgrade), shouldExitApp? getString(R.string.exit) : getString(R.string.skip), positiveClicked -> {
                    if (positiveClicked) {
                        goFirmware();
                        if (shouldExitApp) {
                            shouldCheckFirmwareAgain = true;
                        }
                    }else {
                        if (shouldExitApp) {
                            viewModel.disconnectAll();
                            requireActivity().finishAffinity();
                        }else  {
                            sharedHelper.setOtaSkipped(viewModel.getMacAddress(), true);
                            sharedHelper.setSkippedFirmwareVersion(viewModel.getMacAddress(), firmwareUtil.getBundledFWVersion());
                        }
                    }
                });
    }

    private void updateTankValue() {
        String pressure = UnitUtil.showTwoDigit(UnitUtil.convertPSItoOther(currentSupPressure, sharedHelper.getCurrentUnit()), sharedHelper.getCurrentUnit().equals(UnitType.PSI.getType()));
        if (sharedHelper.getCurrentUnit().equals(UnitType.KPA.getType())) {
            //make it integer
            pressure = String.valueOf(Math.round(Float.parseFloat(pressure)));
        }
        binding.tankValue.setText(pressure);
    }

    private void updateUI() {
        //update unit
        binding.subTitle.setText(String.format(getString(R.string.actual_unit), sharedHelper.getCurrentUnit()));
        binding.gaugeView.setUnit(sharedHelper.getCurrentUnit());
        leftTargetView.setUnit(sharedHelper.getCurrentUnit());
        rightTargetView.setUnit(sharedHelper.getCurrentUnit());
        bothTargetView.setUnit(sharedHelper.getCurrentUnit());
        binding.leftValue.setText(UnitUtil.showTwoDigit(UnitUtil.convertPSItoOther(currentLeftPressure, sharedHelper.getCurrentUnit()), sharedHelper.getCurrentUnit().equals(UnitType.PSI.getType())));
        binding.rightValue.setText(UnitUtil.showTwoDigit(UnitUtil.convertPSItoOther(currentRightPressure, sharedHelper.getCurrentUnit()), sharedHelper.getCurrentUnit().equals(UnitType.PSI.getType())));
        updateTankValue();
        updateMemoryButton(false);
        updateMemoryButton(true);
    }

    private void updateSpringMode() {
        binding.springModeLeft.setText(isLeftRightMode? R.string.left : R.string.front);
        binding.springModeRight.setText(isLeftRightMode? R.string.right: R.string.rear);

        leftTargetView.setLabel(isLeftRightMode? getString(R.string.left) : getString(R.string.front));
        rightTargetView.setLabel(isLeftRightMode? getString(R.string.right) : getString(R.string.rear));
    }

    private void updateMemoryButton(boolean isM1) {
        String m1Left = UnitUtil.showTwoDigit(UnitUtil.convertPSItoOther(m1Info.getLeftValue(), sharedHelper.getCurrentUnit()), sharedHelper.getCurrentUnit().equals(UnitType.PSI.getType()));
        String m1Right = UnitUtil.showTwoDigit(UnitUtil.convertPSItoOther(m1Info.getRightValue(), sharedHelper.getCurrentUnit()), sharedHelper.getCurrentUnit().equals(UnitType.PSI.getType()));
        String m2Left = UnitUtil.showTwoDigit(UnitUtil.convertPSItoOther(m2Info.getLeftValue(), sharedHelper.getCurrentUnit()), sharedHelper.getCurrentUnit().equals(UnitType.PSI.getType()));
        String m2Right = UnitUtil.showTwoDigit(UnitUtil.convertPSItoOther(m2Info.getRightValue(), sharedHelper.getCurrentUnit()), sharedHelper.getCurrentUnit().equals(UnitType.PSI.getType()));

        String m1Value = String.format(getString(R.string.format_memory_value), m1Left, m1Right, sharedHelper.getCurrentUnit());
        String m2Value = String.format(getString(R.string.format_memory_value), m2Left, m2Right, sharedHelper.getCurrentUnit());

        binding.memory1Name.setText(String.format(getString(R.string.format_line_break), m1Info.getName(), m1Value));
        binding.memory2Name.setText(String.format(getString(R.string.format_line_break), m2Info.getName(), m2Value));
    }

    private void setLeftRightFromMemoryInfo(boolean isM1) {
        int leftConverted = isM1 ? m1Info.getLeftValue() : m2Info.getLeftValue();
        int rightConverted = isM1 ? m1Info.getRightValue() : m2Info.getRightValue();
        viewModel.writeTarget(leftConverted, true);
        viewModel.writeTarget(rightConverted, false);
    }

    private void setCustomMemory(int left, int right, boolean isM1) {
        byte[] data = new byte[] {0x04, (byte)left, (byte)(right)};
        viewModel.addWriteData(new WriteObject(isM1? UUIDType.CONTROL_M1_P_SET_POINT : UUIDType.CONTROL_M2_P_SET_POINT, data));
    }

    private void showPINCodeDialog(String pinCode) {
        DialogUtils.showPinCodeSetDialog(requireActivity(), pinCode, new PinCodeCallback() {
            @Override
            public void onPinSet(int pinCode) {
                byte[] data = ByteUtil.intToByteArray(pinCode, 4);
                byte[] pinData = new byte[5];
                System.arraycopy(data, 0, pinData, 1, 4);
                pinData[0] = 0x01;
                viewModel.addWriteData(new WriteObject(CONTROL_BLE_PIN_SETTINGS, pinData));

                CommonUtils.showToast(getString(R.string.controller_reset), 5000);
            }
        });
    }

    private void setTarget(Target target) {
        TargetView targetView = new TargetView(requireActivity());

        switch (target) {
            case LEFT:
                binding.leftTarget.removeAllViews();
                targetView.setLabel(getString(R.string.left));
                targetView.setTargetValue(0);
                targetView.setSideButtonCallback(leftSideButtonCallback);
                binding.leftTarget.addView(targetView);
                leftTargetView = targetView;
                break;

            case BOTH:
                binding.bothTarget.removeAllViews();
                targetView.setLabel(getString(R.string.both));
                targetView.setTargetValue(0);
                targetView.showTargetView(false);
                targetView.setBothButtonCallback(bothButtonCallback);
                binding.bothTarget.addView(targetView);
                bothTargetView = targetView;
                break;

            case RIGHT:
                binding.rightTarget.removeAllViews();
                targetView.setLabel(getString(R.string.right));
                targetView.setTargetValue(0);
                targetView.setSideButtonCallback(rightSideButtonCallback);
                binding.rightTarget.addView(targetView);
                rightTargetView = targetView;
                break;
        }
    }

    public TargetView.BothButtonCallback bothButtonCallback = new TargetView.BothButtonCallback() {
        @Override
        public void increase() {
            if (leftTargetView != null) {
                leftTargetView.stopTimer();
                leftTargetView.increaseValue();
            }

            if (rightTargetView != null) {
                rightTargetView.stopTimer();
                rightTargetView.increaseValue();
            }
        }

        @Override
        public void decrease() {
            if (leftTargetView != null) {
                leftTargetView.stopTimer();
                leftTargetView.decreaseValue();
            }

            if (rightTargetView != null) {
                rightTargetView.stopTimer();
                rightTargetView.decreaseValue();
            }
        }
    };

    private void goFault() {
        binding.drawer.closeDrawers();
        NavHostFragment.findNavController(this).navigate(R.id.action_go_to_fault);
    }

    private void goAux() {
        binding.drawer.closeDrawers();
        NavHostFragment.findNavController(this).navigate(R.id.action_go_to_aux);
    }

    private void goTanKPressure() {
        binding.drawer.closeDrawers();
        Bundle bundle = new Bundle();
        bundle.putFloat(TankPressureFragment.LEFT_PRESSURE, currentLeftTarget);
        bundle.putFloat(TankPressureFragment.RIGHT_PRESSURE, currentRightTarget);
        bundle.putBoolean(AppConst.BROADCAST_DATA_TANK_MODE, binding.tankParent.getVisibility() == View.VISIBLE);
        NavHostFragment.findNavController(this).navigate(R.id.action_go_to_tank_pressure,  bundle);
    }

    private void goData() {
        binding.drawer.closeDrawers();
        NavHostFragment.findNavController(this).navigate(R.id.action_go_to_data);
    }

    private void goMemorySettings() {
        binding.drawer.closeDrawers();
        NavHostFragment.findNavController(this).navigate(R.id.action_go_to_memory_settings);
    }

    private void goConfig() {
        binding.drawer.closeDrawers();
        NavHostFragment.findNavController(this).navigate(R.id.action_go_to_config);
    }

    private void goStatus() {
        binding.drawer.closeDrawers();
        NavHostFragment.findNavController(this).navigate(R.id.action_go_to_status);
    }

    private void goDebug() {
        binding.drawer.closeDrawers();
        NavHostFragment.findNavController(this).navigate(R.id.action_go_to_debug);
    }

    private void goFirmware() {
        //clear ota related value
        binding.drawer.closeDrawers();
        NavHostFragment.findNavController(this).navigate(R.id.action_go_to_firmware);
    }

    private void goContact() {
        binding.drawer.closeDrawers();
        Intent web = new Intent(requireActivity(), WebViewActivity.class);
        web.putExtra(WebViewActivity.TITLE, getString(R.string.contact_us));
        web.putExtra(WebViewActivity.WEB_URL, AppConst.CONTACT_US);
        startActivity(web);
        requireActivity().overridePendingTransition(R.anim.fade_in, R.anim.fade_out);
    }

    private void sendDisconnectBroadcast() {
        Intent intent = new Intent(AppConst.BROADCAST_DEVICE_DISCONNECTED);
        LocalBroadcastManager.getInstance(requireActivity()).sendBroadcast(intent);
    }

    private void sendPressureChangedBroadcast(boolean isLeft, float value) {
        Intent intent = new Intent(isLeft ? AppConst.BROADCAST_LEFT_PRESSURE_CHANGED : AppConst.BROADCAST_RIGHT_PRESSURE_CHANGED);
        intent.putExtra(AppConst.BROADCAST_DATA_PRESSURE, value);
        LocalBroadcastManager.getInstance(requireActivity()).sendBroadcast(intent);
    }

    private void sendTankModeChangedBroadcast(boolean isOn) {
        Intent intent = new Intent(AppConst.BROADCAST_TANK_MODE_ON);
        intent.putExtra(AppConst.BROADCAST_DATA_TANK_MODE, isOn);
        LocalBroadcastManager.getInstance(requireActivity()).sendBroadcast(intent);
    }

    private void sendCompressorFaultBroadcast(boolean isFault) {
        Intent intent = new Intent(AppConst.BROADCAST_COMPRESSOR_OVERRUN_FAULT);
        intent.putExtra(AppConst.BROADCAST_DATA_COMPRESSOR_FAULT, isFault);
        LocalBroadcastManager.getInstance(requireActivity()).sendBroadcast(intent);
    }

    @Override
    public void unitChanged(String type) {
        if (!sharedHelper.getCurrentUnit().equals(type)) {
            sharedHelper.setCurrentUnit(type);

            updateUI();
        }
    }

    @Override
    public void springSetupChanged(boolean isLeftRight) {
        if (isLeftRightMode != isLeftRight) {
            byte[] idB = ByteUtil.intToByteArray(ByteUtil.VAR_CONFIG_SPRING_MODE, 2);
            byte[] dataB = ByteUtil.intToByteArray(isLeftRight? 0 : 1, 4);

            byte[] result = new byte[idB.length + dataB.length];
            System.arraycopy(idB, 0, result, 0, idB.length);
            System.arraycopy(dataB, 0, result, idB.length, dataB.length);

            viewModel.addWriteData(new WriteObject(UUIDType.CALIBRATION_VAR_CONFIG, result));

            //read data after some delay
            new Handler().postDelayed(new Runnable() {
                @Override
                public void run() {
                    viewModel.readSpringMode();
                }
            }, 300);
        }
    }

    @Override
    public void sensitivityLevelChanged(int level) {
        if (level < 0) {
            viewModel.readSensitivityLevel();
        }
        else
        if (level != sensitivityLevel) {
            byte[] idB = ByteUtil.intToByteArray(ByteUtil.VAR_CONFIG_SENSITIVITY_LEVEL, 2);
            byte[] dataB = ByteUtil.intToByteArray(level, 4);

            byte[] result = new byte[idB.length + dataB.length];
            System.arraycopy(idB, 0, result, 0, idB.length);
            System.arraycopy(dataB, 0, result, idB.length, dataB.length);

            viewModel.addWriteData(new WriteObject(UUIDType.CALIBRATION_VAR_CONFIG, result));

            //read data after some delay
            new Handler().postDelayed(new Runnable() {
                @Override
                public void run() {
                    viewModel.readSensitivityLevel();
                }

            }, 300);
        }
        }

    @Override
    public int getSensitivityLevel() {
        return sensitivityLevel;
    }
    @Override
    public void onFileSize(int fileSize) {

    }

    @Override
    public void onTotalBlockSize(int blockSize) {

    }

    @Override
    public void onTransferredBlockSize(int transferredBlockSize) {

    }

    @Override
    public void onBundledFirmwareVersion(int newFWVersion) {
        //if bundled firmware version is greater than skipped version, then clear
        if (!TextUtils.isEmpty(viewModel.getMacAddress())) {
            if (newFWVersion > sharedHelper.getSkippedFirmwareVersion(viewModel.getMacAddress())) {
                sharedHelper.removeOTAReference(viewModel.getMacAddress());
            }
        }
    }

    @Override
    public void onFileError() {

    }

    @Override
    public void onHWNotSupport() {
        if (!TextUtils.isEmpty(viewModel.getMacAddress())) {
            //device is connected, check if bundled fw version ? current fw version

            if (firmwareUtil.getBundledFWVersion() > fwVersion) {
                //can be update
                if (!sharedHelper.isHWErrorSkipped(viewModel.getMacAddress())) {
                    DialogUtils.showAlertDialog(requireActivity(), "", getString(R.string.hw_version_error), getString(R.string.ok), "", new DialogButtonCallback() {
                        @Override
                        public void onDismiss(boolean positiveClicked) {
                            sharedHelper.setHWErrorSkipped(viewModel.getMacAddress(), true);
                        }
                    });
                }
            }
        }
    }

    @Override
    public void onReady() {
        if (!TextUtils.isEmpty(viewModel.getMacAddress())) {
            //device is connected
            //if current device fw version is less than 241108, should show "Exit" instead of "Skip" button
            if (fwVersion < FirmwareUtil.FIRMWARE_VERSION_THRESHOLD) {
                //show "Exit" instead of "Skip"
                showOADConfirmDialog(true);
            }else if (firmwareUtil.getBundledFWVersion() > fwVersion) {
                if (!sharedHelper.isOtaSkipped(viewModel.getMacAddress())) {
                    showOADConfirmDialog(false);
                }
            }
        }
    }

    public TargetView.SideButtonCallback leftSideButtonCallback = new TargetView.SideButtonCallback() {
        @Override
        public void onClick() {
            bothTargetView.stopTimer();
            rightTargetView.stopTimer();
        }

        @Override
        public void onValueSet(float value) {
            int converted = Math.round(UnitUtil.convertValueToPSI(value, sharedHelper.getCurrentUnit()));
            viewModel.writeTarget(converted, true);
        }

        @Override
        public void onTargetClick() {
            bothTargetView.stopTimer();
            rightTargetView.stopTimer();
            DialogUtils.showTargetPressureSetDialog(requireActivity(), leftTargetView.getTargetValue(), rightTargetView.getTargetValue(), sharedHelper.getCurrentUnit(), targetValueCallback);
        }
    };

    public TargetView.SideButtonCallback rightSideButtonCallback = new TargetView.SideButtonCallback() {
        @Override
        public void onClick() {
            bothTargetView.stopTimer();
            leftTargetView.stopTimer();
        }

        @Override
        public void onValueSet(float value) {
            int converted = Math.round(UnitUtil.convertValueToPSI(value, sharedHelper.getCurrentUnit()));
            viewModel.writeTarget(converted, false);
        }

        @Override
        public void onTargetClick() {
            bothTargetView.stopTimer();
            leftTargetView.stopTimer();
            DialogUtils.showTargetPressureSetDialog(requireActivity(), leftTargetView.getTargetValue(), rightTargetView.getTargetValue(), sharedHelper.getCurrentUnit(), targetValueCallback);
        }
    };

    private TargetValueCallback targetValueCallback = new TargetValueCallback() {
        @Override
        public void onTargetValueSet(float leftValue, float rightValue) {
            leftTargetView.setTargetValue(leftValue);
            rightTargetView.setTargetValue(rightValue);
            int leftConverted = Math.round(UnitUtil.convertValueToPSI(leftValue, sharedHelper.getCurrentUnit()));
            int rightConverted = Math.round(UnitUtil.convertValueToPSI(rightValue, sharedHelper.getCurrentUnit()));
            viewModel.writeTarget(leftConverted, true);
            viewModel.writeTarget(rightConverted, false);
        }
    };

    @Override
    public void onDestroy() {
        super.onDestroy();

        if (leftTargetView != null) {
            leftTargetView.stopTimer();
        }

        if (rightTargetView != null) {
            rightTargetView.stopTimer();
        }

        if (bothTargetView != null) {
            bothTargetView.stopTimer();
        }

        LocalBroadcastManager.getInstance(requireActivity()).unregisterReceiver(firmwareUpdatedReceiver);
    }

    @Override
    public void onResume() {
        super.onResume();

        if (shouldCheckFirmwareAgain) {
            if (fwVersion < FirmwareUtil.FIRMWARE_VERSION_THRESHOLD) {
                //show "Exit" instead of "Skip"
                showOADConfirmDialog(true);
            }
        }
    }

    @Override
    public void onPause() {
        super.onPause();
    }


}
