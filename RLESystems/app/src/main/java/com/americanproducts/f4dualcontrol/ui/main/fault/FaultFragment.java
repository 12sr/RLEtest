package com.americanproducts.f4dualcontrol.ui.main.fault;

import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.content.IntentFilter;
import android.view.LayoutInflater;
import android.view.View;

import androidx.lifecycle.ViewModelProviders;
import androidx.localbroadcastmanager.content.LocalBroadcastManager;
import androidx.navigation.fragment.NavHostFragment;
import androidx.recyclerview.widget.LinearLayoutManager;

import com.blemate.blemaster.utils.HexUtil;
import com.americanproducts.f4dualcontrol.R;
import com.americanproducts.f4dualcontrol.core.enums.FaultType;
import com.americanproducts.f4dualcontrol.core.enums.UUIDType;
import com.americanproducts.f4dualcontrol.core.utils.ByteUtil;
import com.americanproducts.f4dualcontrol.data.AppConst;
import com.americanproducts.f4dualcontrol.data.device.WriteObject;
import com.americanproducts.f4dualcontrol.data.other.FaultEntity;
import com.americanproducts.f4dualcontrol.databinding.FragmentFaultBinding;
import com.americanproducts.f4dualcontrol.ui.base.BaseFragment;
import com.americanproducts.f4dualcontrol.ui.main.MainViewModel;

import java.util.ArrayList;

public class FaultFragment extends BaseFragment<FragmentFaultBinding> implements FaultListAdapter.ClearCallback {

    private FaultListAdapter adapter;
    private ArrayList<FaultEntity> faults = new ArrayList<>();
    private MainViewModel viewModel;

    private BroadcastReceiver disconnectedReceiver = new BroadcastReceiver() {
        @Override
        public void onReceive(Context context, Intent intent) {
            NavHostFragment.findNavController(FaultFragment.this).navigateUp();
        }
    };

    @Override
    public FragmentFaultBinding inflateBinding(LayoutInflater layoutInflater) {
        return FragmentFaultBinding.inflate(layoutInflater);
    }

    @Override
    public void initializeUI() {
        binding.titlebar.title.setText(getString(R.string.fault));
        binding.titlebar.back.setOnClickListener(v -> NavHostFragment.findNavController(this).navigateUp());

        adapter = new FaultListAdapter(this);
        binding.listview.setLayoutManager(new LinearLayoutManager(requireActivity()));
        binding.listview.setAdapter(adapter);
        adapter.submitList(faults);

        LocalBroadcastManager.getInstance(requireActivity()).registerReceiver(disconnectedReceiver, new IntentFilter(AppConst.BROADCAST_DEVICE_DISCONNECTED));

        binding.clearAll.setOnClickListener(view -> onClear(32));

        updateView();
    }

    @Override
    public void initializeVM() {
        viewModel = ViewModelProviders.of(requireActivity(), viewModelFactory).get(MainViewModel.class);
    }

    @Override
    protected void observeViewModel() {
        autoDispose(viewModel.faultChanged().subscribe(this::parseData));
    }

    @Override
    public void onDestroy() {
        super.onDestroy();

        LocalBroadcastManager.getInstance(requireActivity()).unregisterReceiver(disconnectedReceiver);
    }

    private void parseData(byte[] data) {
        if (data.length != 4)
            return;

        faults.clear();

        parseData(data[0], 0);

        int value1 = Integer.reverseBytes(ByteUtil.byteToInt32(data));
        binding.faultCode.setText(String.format(getString(R.string.fault_code_format), HexUtil.encodeHexStr(ByteUtil.intToByteArray(value1, 4), false)));

        adapter.notifyDataSetChanged();

        updateView();
    }

    private void updateView() {
        binding.emptyView.setVisibility(faults.isEmpty() ? View.VISIBLE : View.GONE);
        binding.faultInfo.setVisibility(faults.isEmpty() ? View.GONE : View.VISIBLE);
    }

    @Override
    public void onClear(int index) {
        viewModel.addWriteData(new WriteObject(UUIDType.DIAGNOSTIC_FAULT, ByteUtil.intToByteArray(index, 1)));
    }

    private void parseData(byte data, int ordinal) {
        if ((data & 0x01) == 0x01){
            faults.add(new FaultEntity(FaultType.values()[ordinal], true));
        }

        if ((data & 0x02) == 0x02){
            faults.add(new FaultEntity(FaultType.values()[ordinal+1], true));
        }

        if ((data & 0x04) == 0x04){
            faults.add(new FaultEntity(FaultType.values()[ordinal+2], true));
        }

        if ((data & 0x08) == 0x08){
            faults.add(new FaultEntity(FaultType.values()[ordinal+3], true));
        }

        if ((data & 0x10) == 0x10){
            faults.add(new FaultEntity(FaultType.values()[ordinal+4], true));
        }

        if ((data & 0x20) == 0x20){
            faults.add(new FaultEntity(FaultType.values()[ordinal+5], true));
        }

        if ((data & 0x40) == 0x40){
            faults.add(new FaultEntity(FaultType.values()[ordinal+6], true));
        }

        if ((data & 0x80) == 0x80){
            faults.add(new FaultEntity(FaultType.values()[ordinal+7], true));
        }
    }
}
