package com.americanproducts.f4dualcontrol.ui.main.memory;

import android.app.Dialog;
import android.view.LayoutInflater;

import androidx.lifecycle.ViewModelProviders;
import androidx.navigation.fragment.NavHostFragment;

import com.americanproducts.f4dualcontrol.R;
import com.americanproducts.f4dualcontrol.core.enums.UUIDType;
import com.americanproducts.f4dualcontrol.core.interfaces.MemoryInfoChangedCallback;
import com.americanproducts.f4dualcontrol.core.interfaces.MemoryInfoDialogCallback;
import com.americanproducts.f4dualcontrol.core.utils.ByteUtil;
import com.americanproducts.f4dualcontrol.core.utils.DialogUtils;
import com.americanproducts.f4dualcontrol.data.device.WriteObject;
import com.americanproducts.f4dualcontrol.data.other.MemoryInfoEntity;
import com.americanproducts.f4dualcontrol.databinding.FragmentMemoryBinding;
import com.americanproducts.f4dualcontrol.ui.base.BaseFragment;
import com.americanproducts.f4dualcontrol.ui.main.MainViewModel;

public class MemoryFragment extends BaseFragment<FragmentMemoryBinding> implements MemoryInfoChangedCallback, MemoryInfoDialogCallback {

    private MemoryInfoEntity m1Info, m2Info;

    private MainViewModel viewModel;
    private Dialog memorySettingDialog;
    private int leftTargetPressure = 0, rightTargetPressure = 0;

    @Override
    public FragmentMemoryBinding inflateBinding(LayoutInflater layoutInflater) {
        return FragmentMemoryBinding.inflate(layoutInflater);
    }


    @Override
    public void initializeUI() {
        m1Info = new MemoryInfoEntity();
        m2Info = new MemoryInfoEntity();

        binding.titlebar.title.setText(getString(R.string.memory_settings));
        binding.titlebar.back.setOnClickListener(v -> NavHostFragment.findNavController(this).navigateUp());

        binding.memory1.setOnClickListener(v -> showMemorySettingsDialog(true));
        binding.memory2.setOnClickListener(v -> showMemorySettingsDialog(false));
    }

    @Override
    public void initializeVM() {
        viewModel = ViewModelProviders.of(requireActivity(), viewModelFactory).get(MainViewModel.class);
    }

    @Override
    protected void observeViewModel() {
        autoDispose(viewModel.deviceDisconnected().subscribe(data->{
            if (data) {
                NavHostFragment.findNavController(this).navigateUp();
            }
        }));

        autoDispose(viewModel.m1NameChanged().subscribe(data->{
            m1Info.setName(data);
        }));

        autoDispose(viewModel.m2NameChanged().subscribe(data->{
            m2Info.setName(data);
        }));

        autoDispose(viewModel.m1LeftPressureChanged().subscribe(data->{
            m1Info.setLeftValue(data);
        }));

        autoDispose(viewModel.m2LeftPressureChanged().subscribe(data->{
            m2Info.setLeftValue(data);
        }));

        autoDispose(viewModel.m1RightPressureChanged().subscribe(data->{
            m1Info.setRightValue(data);
        }));

        autoDispose(viewModel.m2RightPressureChanged().subscribe(data->{
            m2Info.setRightValue(data);
        }));

        autoDispose(viewModel.leftTargetChanged().subscribe(data->{
            leftTargetPressure = Math.round(data);
        }));

        autoDispose(viewModel.rightTargetChanged().subscribe(data->{
            rightTargetPressure = Math.round(data);
        }));
    }

    private void showMemorySettingsDialog(boolean isM1) {
        memorySettingDialog = DialogUtils.showMemorySet(requireActivity(), isM1 ? m1Info : m2Info, isM1, sharedHelper.getCurrentUnit(), this, this);
    }

    @Override
    public void onMemoryInfoChanged(MemoryInfoEntity memoryInfo, boolean isM1) {
        //name update
        viewModel.addWriteData(new WriteObject(isM1? UUIDType.CONTROL_M1_P_SET_POINT : UUIDType.CONTROL_M2_P_SET_POINT, ByteUtil.generateMemoryName(memoryInfo.getName())));

        //value update
        byte[] data = new byte[] {0x04, (byte)memoryInfo.getLeftValue(), (byte)(memoryInfo.getRightValue())};
//        viewModel.addWriteData(new WriteObject(isM1?UUIDType.CONTROL_M1_P_SET_POINT:UUIDType.CONTROL_M2_P_SET_POINT, ByteUtil.intToByteArray(1, 1)));
        viewModel.addWriteData(new WriteObject(isM1? UUIDType.CONTROL_M1_P_SET_POINT : UUIDType.CONTROL_M2_P_SET_POINT, data));
    }

    @Override
    public void requestCurrentValue(boolean isM1) {
        DialogUtils.updateMemoryPressure(memorySettingDialog, leftTargetPressure, rightTargetPressure, sharedHelper.getCurrentUnit());
    }

    @Override
    public void onDismissed() {
        memorySettingDialog = null;
    }
}
