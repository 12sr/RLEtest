package com.americanproducts.f4dualcontrol.ui.main.auxport;

import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.content.IntentFilter;
import android.view.LayoutInflater;
import android.view.View;

import androidx.lifecycle.ViewModelProviders;
import androidx.localbroadcastmanager.content.LocalBroadcastManager;
import androidx.navigation.fragment.NavHostFragment;

import com.americanproducts.f4dualcontrol.R;
import com.americanproducts.f4dualcontrol.core.customview.GaugeView;
import com.americanproducts.f4dualcontrol.core.customview.VerticalThreeStateSwitch;
import com.americanproducts.f4dualcontrol.core.enums.UUIDType;
import com.americanproducts.f4dualcontrol.core.enums.UnitType;
import com.americanproducts.f4dualcontrol.core.interfaces.TargetPSICallback;
import com.americanproducts.f4dualcontrol.core.utils.ByteUtil;
import com.americanproducts.f4dualcontrol.core.utils.DialogUtils;
import com.americanproducts.f4dualcontrol.core.utils.UnitUtil;
import com.americanproducts.f4dualcontrol.data.AppConst;
import com.americanproducts.f4dualcontrol.data.device.WriteObject;
import com.americanproducts.f4dualcontrol.databinding.FragmentAuxBinding;
import com.americanproducts.f4dualcontrol.ui.base.BaseFragment;

public class AuxFragment extends BaseFragment<FragmentAuxBinding> {

    private AuxViewModel viewModel;
    private float currentTargetPSI = 0;

    private BroadcastReceiver disconnectedReceiver = new BroadcastReceiver() {
        @Override
        public void onReceive(Context context, Intent intent) {
            NavHostFragment.findNavController(AuxFragment.this).navigateUp();
        }
    };

    private BroadcastReceiver compressorFaultReceiver = new BroadcastReceiver() {
        @Override
        public void onReceive(Context context, Intent intent) {
            boolean isFault = false;
            if (intent.getExtras() != null) {
                isFault = intent.getBooleanExtra(AppConst.BROADCAST_DATA_COMPRESSOR_FAULT, false);
            }

            updateCompressorFaultIndicator(isFault);
        }
    };

    private BroadcastReceiver tankModeChangedReceiver = new BroadcastReceiver() {
        @Override
        public void onReceive(Context context, Intent intent) {
            boolean isOn = intent.getBooleanExtra(AppConst.BROADCAST_DATA_TANK_MODE, false);
            tankModeChanged(isOn);
        }
    };

    @Override
    public FragmentAuxBinding inflateBinding(LayoutInflater layoutInflater) {
        return FragmentAuxBinding.inflate(layoutInflater);
    }

    @Override
    public void initializeUI() {
        binding.titleBar.title.setText(getString(R.string.pressure));
        binding.subTitle.setText(String.format(getString(R.string.actual_unit), sharedHelper.getCurrentUnit()));
        binding.titleBar.back.setOnClickListener(v -> NavHostFragment.findNavController(this).navigateUp());
        binding.gaugeView.setMode(GaugeView.Mode.LEFT);
        binding.gaugeView.setUnit(sharedHelper.getCurrentUnit());

        boolean tankMode = false;
        if (getArguments() != null)
            tankMode = getArguments().getBoolean(AppConst.BROADCAST_DATA_TANK_MODE);

        tankModeChanged(tankMode);

        binding.auxSwitch.setOnChangeListener(new VerticalThreeStateSwitch.OnStateChangeListener() {
            @Override
            public void onStateChanged(VerticalThreeStateSwitch.State currentState) {
                if (currentState == VerticalThreeStateSwitch.State.OFF) {
                    //send stop
                    viewModel.addWriteData(new WriteObject(UUIDType.CONTROL_AUX_P_START_STOP, ByteUtil.intToByteArray(0, 1)));
                }else if (currentState == VerticalThreeStateSwitch.State.MANUAL) {
                    //send manual
                    viewModel.addWriteData(new WriteObject(UUIDType.CONTROL_AUX_P_START_STOP, ByteUtil.intToByteArray(1, 1)));
                }else if (currentState == VerticalThreeStateSwitch.State.AUTO) {
                    viewModel.addWriteData(new WriteObject(UUIDType.CONTROL_AUX_P_START_STOP, ByteUtil.intToByteArray(2, 1)));
                }
            }

            @Override
            public void onTargetSet() {
                setTargetPSI();
            }
        });

        binding.twoStepSwitch.setOnCheckedChangeListener((compoundButton, fromUser) -> {
            if (fromUser) {
                boolean checked = binding.twoStepSwitch.isChecked();
                viewModel.addWriteData(new WriteObject(UUIDType.CONTROL_AUX_P_START_STOP, ByteUtil.intToByteArray(checked ? 1 : 0, 1)));
            }
        });

        updateTargetValueLabel();

        LocalBroadcastManager.getInstance(requireActivity()).registerReceiver(disconnectedReceiver, new IntentFilter(AppConst.BROADCAST_DEVICE_DISCONNECTED));
        LocalBroadcastManager.getInstance(requireActivity()).registerReceiver(compressorFaultReceiver, new IntentFilter(AppConst.BROADCAST_COMPRESSOR_OVERRUN_FAULT));
        LocalBroadcastManager.getInstance(requireActivity()).registerReceiver(tankModeChangedReceiver, new IntentFilter(AppConst.BROADCAST_TANK_MODE_ON));

        showWarningDialog();
    }

    @Override
    public void initializeVM() {
        viewModel = ViewModelProviders.of(this, viewModelFactory).get(AuxViewModel.class);
    }

    @Override
    public void observeViewModel() {
        autoDispose(viewModel.auxPressureChanged().subscribe(data->{
            requireActivity().runOnUiThread(() -> {
                binding.gaugeView.setLeftProgress(data, true);
                binding.auxValue.setText(UnitUtil.showTwoDigit(UnitUtil.convertPSItoOther(data, sharedHelper.getCurrentUnit()), sharedHelper.getCurrentUnit().equals(UnitType.PSI.getType())));
            });
        }));

        autoDispose(viewModel.auxTargetChanged().subscribe(data->{
            requireActivity().runOnUiThread(() -> {
                currentTargetPSI = UnitUtil.convertPSItoOther(data, sharedHelper.getCurrentUnit());
                updateTargetValueLabel();
            });
        }));

        autoDispose(viewModel.auxStartStopChanged().subscribe(data->{
            requireActivity().runOnUiThread(() -> {
                switch (data) {
                    case 0: // off
                        binding.auxSwitch.setState(VerticalThreeStateSwitch.State.OFF);
                        binding.indicatorBusy.setVisibility(View.GONE);
                        binding.auxSwitch.disable(false);
                        binding.twoStepSwitch.setChecked(false);
                        binding.twoStepSwitch.setEnabled(true);
                        break;

                    case 1 : //manual
                        binding.auxSwitch.setState(VerticalThreeStateSwitch.State.MANUAL);
                        binding.twoStepSwitch.setChecked(true);
                        break;

                    case 2: //auto
                        binding.auxSwitch.setState(VerticalThreeStateSwitch.State.AUTO);
                        break;

                    case 10:
                        binding.auxSwitch.setState(VerticalThreeStateSwitch.State.OFF);
                        binding.indicatorBusy.setVisibility(View.VISIBLE);
                        binding.auxSwitch.disable(true);
                        binding.twoStepSwitch.setEnabled(false);
                        binding.twoStepSwitch.setChecked(false);
                        break;

                }
            });
        }));

        autoDispose(viewModel.autoShutOff().subscribe(data->{
            if (data >= 999999 || data == 0) {
                binding.indicatorShutoff.setVisibility(View.GONE);
            }else {
                if (binding.indicatorShutoff.getVisibility() != View.VISIBLE)
                    binding.indicatorShutoff.setVisibility(View.VISIBLE);

                binding.indicatorShutoff.setText(String.format(getString(R.string.auto_shutoff_msg), data));
            }
        }));

        autoDispose(viewModel.isCompressorOverRun().subscribe(this::updateCompressorFaultIndicator));
    }

    private void tankModeChanged(boolean isOn) {
        binding.auxSwitch.setVisibility(isOn ? View.GONE : View.VISIBLE);
        binding.twoStepParent.setVisibility(isOn ? View.VISIBLE : View.GONE);
    }

    @Override
    public void onPause() {
        super.onPause();

        if (binding.auxSwitch.getState() != VerticalThreeStateSwitch.State.OFF) {
            viewModel.addWriteData(new WriteObject(UUIDType.CONTROL_AUX_P_START_STOP, ByteUtil.intToByteArray(0, 1)));
        }
    }

    @Override
    public void onDestroy() {
        viewModel.stopNotify();
        LocalBroadcastManager.getInstance(requireActivity()).unregisterReceiver(disconnectedReceiver);
        LocalBroadcastManager.getInstance(requireActivity()).unregisterReceiver(compressorFaultReceiver);
        LocalBroadcastManager.getInstance(requireActivity()).unregisterReceiver(tankModeChangedReceiver);
        super.onDestroy();
    }

    private void updateTargetValueLabel() {
        binding.auxSwitch.setBottomText(String.format(getString(R.string.target_aux_value), UnitUtil.showTwoDigit(currentTargetPSI, sharedHelper.getCurrentUnit().equals(UnitType.PSI.getType())),
                sharedHelper.getCurrentUnit()));
    }

    private void showWarningDialog() {
        String msg = getString(R.string.aux_warning);
        DialogUtils.showAlertDialog(requireActivity(), "Warning", msg, getString(R.string.ok), "", null);
    }

    private void updateCompressorFaultIndicator(boolean show) {
        binding.indicatorCompressorFault.setVisibility(show ? View.VISIBLE : View.GONE);
    }

    private void setTargetPSI() {
        DialogUtils.showTargetPSISetDialog(requireActivity(), currentTargetPSI, sharedHelper.getCurrentUnit(), new TargetPSICallback() {
            @Override
            public void targetPSIChanged(float targetPSI) {
                //set target psi
                currentTargetPSI = targetPSI;
                updateTargetValueLabel();
                int target = Math.round(UnitUtil.convertValueToPSI(currentTargetPSI, sharedHelper.getCurrentUnit()));
                target = Math.max(5, Math.min(150, target));

                viewModel.addWriteData(new WriteObject(UUIDType.CONTROL_AUX_P_SET_POINT, ByteUtil.intToByteArray(target * 100, 4)));
            }
        });
    }
}
