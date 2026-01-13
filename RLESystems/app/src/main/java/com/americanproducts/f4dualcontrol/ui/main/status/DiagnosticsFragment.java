package com.americanproducts.f4dualcontrol.ui.main.status;

import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.content.IntentFilter;
import android.view.LayoutInflater;

import androidx.lifecycle.ViewModelProviders;
import androidx.localbroadcastmanager.content.LocalBroadcastManager;
import androidx.navigation.fragment.NavHostFragment;
import androidx.recyclerview.widget.LinearLayoutManager;

import com.americanproducts.f4dualcontrol.BuildConfig;
import com.americanproducts.f4dualcontrol.R;
import com.americanproducts.f4dualcontrol.core.enums.StatusType;
import com.americanproducts.f4dualcontrol.core.enums.UUIDType;
import com.americanproducts.f4dualcontrol.core.interfaces.DialogButtonCallback;
import com.americanproducts.f4dualcontrol.core.utils.ByteUtil;
import com.americanproducts.f4dualcontrol.core.utils.DialogUtils;
import com.americanproducts.f4dualcontrol.core.utils.UnitUtil;
import com.americanproducts.f4dualcontrol.data.AppConst;
import com.americanproducts.f4dualcontrol.data.device.WriteObject;
import com.americanproducts.f4dualcontrol.data.other.DiagnosticEntity;
import com.americanproducts.f4dualcontrol.databinding.FragmentDiagnosticBinding;
import com.americanproducts.f4dualcontrol.ui.base.BaseFragment;

import java.util.ArrayList;

public class DiagnosticsFragment extends BaseFragment<FragmentDiagnosticBinding> implements DiagnosticListAdapter.ResetClickListener {

    private DiagnosticListAdapter adapter;
    private ArrayList<DiagnosticEntity> statusData = new ArrayList<>();
    private DiagnosticViewModel viewModel;

    private BroadcastReceiver disconnectedReceiver = new BroadcastReceiver() {
        @Override
        public void onReceive(Context context, Intent intent) {
            NavHostFragment.findNavController(DiagnosticsFragment.this).navigateUp();
        }
    };

    @Override
    public FragmentDiagnosticBinding inflateBinding(LayoutInflater layoutInflater) {
        return FragmentDiagnosticBinding.inflate(layoutInflater);
    }

    @Override
    public void initializeUI() {
        binding.titlebar.title.setText(getString(R.string.diagnostics));
        binding.titlebar.back.setOnClickListener(v -> NavHostFragment.findNavController(this).navigateUp());

        adapter = new DiagnosticListAdapter(this);
        binding.listview.setLayoutManager(new LinearLayoutManager(requireActivity()));
        binding.listview.setAdapter(adapter);
        adapter.submitList(statusData);

        binding.appVersion.setText(BuildConfig.VERSION_NAME);

        setData();

        LocalBroadcastManager.getInstance(requireActivity()).registerReceiver(disconnectedReceiver, new IntentFilter(AppConst.BROADCAST_DEVICE_DISCONNECTED));
    }

    @Override
    public void initializeVM() {
        viewModel = ViewModelProviders.of(this, viewModelFactory).get(DiagnosticViewModel.class);
    }

    @Override
    protected void observeViewModel() {
        autoDispose(viewModel.readRssi().subscribe(data->{
            getStatusEntity(StatusType.CONNECTION).setValue(data);
            adapter.notifyDataSetChanged();
        }));

        autoDispose(viewModel.batteryVoltageChanged().subscribe(data->{
            getStatusEntity(StatusType.BATTERY).setValue(data);
            adapter.notifyDataSetChanged();
        }));

        autoDispose(viewModel.compValueStatChanged().subscribe(data->{
            if (data.length > 0) {
                parseStat(data[0]);
            }
        }));

        autoDispose(viewModel.hourMeterValueChanged().subscribe(data->{
            if (data.length > 0) {
                parseHourMeter(data);
            }
        }));

        autoDispose(viewModel.getHWVersion().subscribe(data->{
            binding.hardwareVersion.setText(String.valueOf(data));
        }));

        autoDispose(viewModel.getFWVersion().subscribe(data->{
            binding.firmwareVersion.setText(String.valueOf(data));
        }));
    }

    @Override
    public void onDestroy() {
        super.onDestroy();

        viewModel.stopNotify();
        LocalBroadcastManager.getInstance(requireActivity()).unregisterReceiver(disconnectedReceiver);
    }

    private void setData() {
        statusData.add(new DiagnosticEntity(-200, StatusType.CONNECTION, -1));
        statusData.add(new DiagnosticEntity(0, StatusType.COMPRESSOR, -1));
        statusData.add(new DiagnosticEntity(0, StatusType.VALVE_EXH, -1));
        statusData.add(new DiagnosticEntity(0, StatusType.VALVE_AUX, -1));
        statusData.add(new DiagnosticEntity(0, StatusType.VALVE_LEFT, -1));
        statusData.add(new DiagnosticEntity(0, StatusType.VALVE_RIGHT, -1));
        statusData.add(new DiagnosticEntity(0, StatusType.VALVE_SUP, -1));
        statusData.add(new DiagnosticEntity(0, StatusType.BATTERY, -1f));
        adapter.notifyDataSetChanged();
    }

    private DiagnosticEntity getStatusEntity(StatusType type) {
        for (DiagnosticEntity entity : statusData) {
            if (entity.getType() == type)
                return entity;
        }

        return new DiagnosticEntity(0, type, -1);
    }

    private void parseStat(byte data) {
        statusData.get(1).setValue((data & 0x20) == 0x20 ? 1 : 0);
        statusData.get(2).setValue((data & 0x10) == 0x10 ? 1 : 0);
        statusData.get(3).setValue((data & 0x08) == 0x08 ? 1 : 0);
        statusData.get(4).setValue((data & 0x04) == 0x04 ? 1 : 0);
        statusData.get(5).setValue((data & 0x02) == 0x02 ? 1 : 0);
        statusData.get(6).setValue((data & 0x01) == 0x01 ? 1 : 0);
        adapter.notifyDataSetChanged();
    }

    private void parseHourMeter(byte[] data) {
        byte[] systemHour = new byte[4];
        byte[] compressorHour = new byte[4];
        byte[] valueSupHour = new byte[4];
        byte[] valueLeftHour = new byte[4];
        byte[] valueRightHour = new byte[4];
        byte[] valueAuxHour = new byte[4];
        byte[] valueExhHour = new byte[4];

        if (data.length >= 5) {
            System.arraycopy(data, 1, systemHour, 0, 4);
            //show system hours to left left of voltage
            statusData.get(7).setHourMeter(UnitUtil.convertSecondsToHours(ByteUtil.byteToInt32(systemHour)));
        }

        if (data.length >= 9) {
            System.arraycopy(data, 5, compressorHour, 0, 4);
            statusData.get(1).setHourMeter(UnitUtil.convertSecondsToHours(ByteUtil.byteToInt32(compressorHour)));
        }

        if (data.length >= 13) {
            System.arraycopy(data, 9, valueSupHour, 0, 4);
            statusData.get(6).setHourMeter(UnitUtil.convertSecondsToHours(ByteUtil.byteToInt32(valueSupHour)));
        }

        if (data.length >= 17) {
            System.arraycopy(data, 13, valueLeftHour, 0, 4);
            statusData.get(4).setHourMeter(UnitUtil.convertSecondsToHours(ByteUtil.byteToInt32(valueLeftHour)));
        }

        if (data.length >= 21) {
            System.arraycopy(data, 17, valueRightHour, 0, 4);
            statusData.get(5).setHourMeter(UnitUtil.convertSecondsToHours(ByteUtil.byteToInt32(valueRightHour)));
        }

        if (data.length >= 25) {
            System.arraycopy(data, 21, valueAuxHour, 0, 4);
            statusData.get(3).setHourMeter(UnitUtil.convertSecondsToHours(ByteUtil.byteToInt32(valueAuxHour)));
        }

        if (data.length >= 29) {
            System.arraycopy(data, 25, valueExhHour, 0, 4);
            statusData.get(2).setHourMeter(UnitUtil.convertSecondsToHours(ByteUtil.byteToInt32(valueExhHour)));
        }

        adapter.notifyDataSetChanged();
    }

    private void resetHour(StatusType type) {
        if (type == StatusType.COMPRESSOR) {
            byte[] idB = ByteUtil.intToByteArray(ByteUtil.VAR_CONFIG_RESET_HOURS, 2);
            byte[] dataB = ByteUtil.intToByteArray(0, 4);

            byte[] result = new byte[idB.length + dataB.length];
            System.arraycopy(idB, 0, result, 0, idB.length);
            System.arraycopy(dataB, 0, result, idB.length, dataB.length);

            viewModel.addWriteData(new WriteObject(UUIDType.CALIBRATION_VAR_CONFIG, result));
        }
    }

    @Override
    public void onHourReset(StatusType type) {
        DialogUtils.showAlertDialog(requireActivity(), "", getString(R.string.reset_hour_meter), getString(R.string.ok), getString(R.string.cancel), new DialogButtonCallback() {
            @Override
            public void onDismiss(boolean positiveClicked) {
                if (positiveClicked) {
                    resetHour(type);
                }
            }
        });
    }
}
