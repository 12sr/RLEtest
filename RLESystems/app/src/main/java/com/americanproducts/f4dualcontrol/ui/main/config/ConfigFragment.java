package com.americanproducts.f4dualcontrol.ui.main.config;

import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.content.IntentFilter;
import android.text.TextUtils;
import android.view.LayoutInflater;

import androidx.lifecycle.ViewModelProviders;
import androidx.localbroadcastmanager.content.LocalBroadcastManager;
import androidx.navigation.fragment.NavHostFragment;

import com.americanproducts.f4dualcontrol.R;
import com.americanproducts.f4dualcontrol.core.enums.UUIDType;
import com.americanproducts.f4dualcontrol.core.utils.ByteUtil;
import com.americanproducts.f4dualcontrol.data.AppConst;
import com.americanproducts.f4dualcontrol.data.device.ReadNotifyObject;
import com.americanproducts.f4dualcontrol.data.device.WriteObject;
import com.americanproducts.f4dualcontrol.databinding.FragmentConfigBinding;
import com.americanproducts.f4dualcontrol.ui.base.BaseFragment;

public class ConfigFragment extends BaseFragment<FragmentConfigBinding> {

    private ConfigViewModel viewModel;

    private BroadcastReceiver disconnectedReceiver = new BroadcastReceiver() {
        @Override
        public void onReceive(Context context, Intent intent) {
            NavHostFragment.findNavController(ConfigFragment.this).navigateUp();
        }
    };

    @Override
    public FragmentConfigBinding inflateBinding(LayoutInflater layoutInflater) {
        return FragmentConfigBinding.inflate(layoutInflater);
    }

    @Override
    public void initializeUI() {
        binding.titlebar.title.setText(getString(R.string.variable_config));
        binding.titlebar.back.setOnClickListener(v -> NavHostFragment.findNavController(this).navigateUp());
        binding.set.setOnClickListener(v -> setData());
        binding.read.setOnClickListener(v -> readData());

        LocalBroadcastManager.getInstance(requireActivity()).registerReceiver(disconnectedReceiver, new IntentFilter(AppConst.BROADCAST_DEVICE_DISCONNECTED));
    }

    @Override
    public void initializeVM() {
        viewModel = ViewModelProviders.of(this, viewModelFactory).get(ConfigViewModel.class);
    }

    @Override
    protected void observeViewModel() {
        autoDispose(viewModel.varDataChanged().subscribe(this::parseVarData));

        autoDispose(viewModel.writeCompleted().subscribe(data->{
            if (data.length == 2) {
                int id = ByteUtil.byteToInt16(data);
                if (binding.id.getText().toString().trim().equals(String.valueOf(id))) {
                    viewModel.addReadNotifyData(new ReadNotifyObject(UUIDType.CALIBRATION_VAR_CONFIG, ReadNotifyObject.DataType.READ));
                }
            }
        }));
    }

    @Override
    public void onDestroy() {
        super.onDestroy();
        LocalBroadcastManager.getInstance(requireActivity()).unregisterReceiver(disconnectedReceiver);
    }

    private void parseVarData(byte[] data) {
        if (data.length < 6)
            return;

        byte[] id = new byte[2];
        byte[] varData = new byte[4];

        System.arraycopy(data, 0, id, 0, 2);
        System.arraycopy(data, 2, varData, 0, 4);

        if (binding.id.getText().toString().trim().equals(String.valueOf(ByteUtil.byteToInt16(id)))) {
            binding.varData.setText(String.valueOf(ByteUtil.byteToInt32(varData)));
        }
    }

    private void readData() {
        String idStr = binding.id.getText().toString().trim();

        if (TextUtils.isEmpty(idStr)) {
            binding.id.setError(getString(R.string.input_valid_id));
            binding.id.requestFocus();
            return;
        }

        int id = Integer.parseInt(idStr);
        byte[] idB = ByteUtil.intToByteArray(id, 2);

        viewModel.addWriteData(new WriteObject(UUIDType.CALIBRATION_VAR_CONFIG, idB));
    }

    private void setData() {
        String idStr = binding.id.getText().toString().trim();
        String dataStr = binding.varData.getText().toString().trim();

        if (TextUtils.isEmpty(idStr)) {
            binding.id.setError(getString(R.string.input_valid_id));
            binding.id.requestFocus();
            return;
        }

        if (TextUtils.isEmpty(dataStr)) {
            binding.varData.setError(getString(R.string.input_valid_data));
            binding.varData.requestFocus();
            return;
        }

        int id = Integer.parseInt(idStr);
        int data = Integer.parseInt(dataStr);

        byte[] idB = ByteUtil.intToByteArray(id, 2);
        byte[] dataB = ByteUtil.intToByteArray(data, 4);

        byte[] result = new byte[idB.length + dataB.length];
        System.arraycopy(idB, 0, result, 0, idB.length);
        System.arraycopy(dataB, 0, result, idB.length, dataB.length);

        viewModel.addWriteData(new WriteObject(UUIDType.CALIBRATION_VAR_CONFIG, result));
    }
}
