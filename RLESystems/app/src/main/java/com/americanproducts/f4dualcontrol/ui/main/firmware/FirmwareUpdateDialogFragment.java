package com.americanproducts.f4dualcontrol.ui.main.firmware;

import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.content.IntentFilter;
import android.util.Log;
import android.view.LayoutInflater;

import androidx.lifecycle.ViewModelProviders;
import androidx.localbroadcastmanager.content.LocalBroadcastManager;
import androidx.navigation.fragment.NavHostFragment;

import com.americanproducts.f4dualcontrol.BuildConfig;
import com.americanproducts.f4dualcontrol.R;
import com.americanproducts.f4dualcontrol.core.enums.UUIDType;
import com.americanproducts.f4dualcontrol.core.interfaces.DialogButtonCallback;
import com.americanproducts.f4dualcontrol.core.interfaces.OTACallback;
import com.americanproducts.f4dualcontrol.core.utils.ByteUtil;
import com.americanproducts.f4dualcontrol.core.utils.DialogUtils;
import com.americanproducts.f4dualcontrol.core.utils.FirmwareUtil;
import com.americanproducts.f4dualcontrol.data.AppConst;
import com.americanproducts.f4dualcontrol.data.device.WriteObject;
import com.americanproducts.f4dualcontrol.databinding.DialogFirmwareUpdateBinding;
import com.americanproducts.f4dualcontrol.ui.base.BaseDialogFragment;

public class FirmwareUpdateDialogFragment extends BaseDialogFragment<DialogFirmwareUpdateBinding> implements OTACallback {

    private FirmwareUtil firmwareUtil;
    private FirmwareViewModel viewModel;

    private BroadcastReceiver disconnectedReceiver = new BroadcastReceiver() {
        @Override
        public void onReceive(Context context, Intent intent) {
            dismiss();
        }
    };

    @Override
    public DialogFirmwareUpdateBinding inflateBinding(LayoutInflater layoutInflater) {
        return DialogFirmwareUpdateBinding.inflate(layoutInflater);
    }

    @Override
    public void initializeUI() {
        firmwareUtil = new FirmwareUtil(requireActivity(), this, true);
        LocalBroadcastManager.getInstance(requireActivity()).registerReceiver(disconnectedReceiver, new IntentFilter(AppConst.BROADCAST_DEVICE_DISCONNECTED));
    }

    @Override
    public void initializeVM() {
        viewModel = ViewModelProviders.of(this, viewModelFactory).get(FirmwareViewModel.class);
    }

    @Override
    protected void observeViewModel() {
        autoDispose(viewModel.otaControl().subscribe(data->{
            if (ByteUtil.byteToInt8(data[0]) == 0xA1) {
                //send data
                byte[] firmwareData = firmwareUtil.getNextBlock();
                viewModel.addWriteData(new WriteObject(UUIDType.OTA_RAW_DATA, firmwareData));

                if (firmwareUtil.isLast())
                    sendDone();

            }else if (ByteUtil.byteToInt8(data[0]) == 0xA2) {
                byte[] firmwareData = firmwareUtil.getNextBlock();

                if (firmwareData != null)
                    viewModel.addWriteData(new WriteObject(UUIDType.OTA_RAW_DATA, firmwareData));

                if (firmwareUtil.isLast())
                    sendDone();

            }else if (ByteUtil.byteToInt8(data[0]) == 0xA4) {

            }else if (ByteUtil.byteToInt8(data[0]) == 0xB1) {
                dismiss();
                DialogUtils.showAlertDialog(requireActivity(),"", getString(R.string.update_failed_create_firmware), getString(R.string.ok), "", null);
            }else if (ByteUtil.byteToInt8(data[0]) == 0xB2) {
                dismiss();
                DialogUtils.showAlertDialog(requireActivity(),"", getString(R.string.update_failed_write_firmware), getString(R.string.ok), "", null);
            }else if (ByteUtil.byteToInt8(data[0]) == 0xB3) {
                dismiss();
                DialogUtils.showAlertDialog(requireActivity(),"", getString(R.string.update_failed_timeout), getString(R.string.ok), "", null);
            }else if (ByteUtil.byteToInt8(data[0]) == 0xB4) {
                dismiss();
                DialogUtils.showAlertDialog(requireActivity(),"", getString(R.string.update_failed_wrong_file), getString(R.string.ok), "", null);
            }else if (ByteUtil.byteToInt8(data[0]) == 0xB5) {
                dismiss();
                DialogUtils.showAlertDialog(requireActivity(),"", getString(R.string.update_failed_unsupported_version), getString(R.string.ok), "", null);
            }else if (ByteUtil.byteToInt8(data[0]) == 0xB6) {
                dismiss();
                DialogUtils.showAlertDialog(requireActivity(),"", getString(R.string.update_failed_md5_mismatch), getString(R.string.ok), "", null);
            }else if (ByteUtil.byteToInt8(data[0]) == 0xB7) {
                dismiss();
                DialogUtils.showAlertDialog(requireActivity(),"", getString(R.string.update_failed_programming_flash), getString(R.string.ok), "", null);
            }else if (ByteUtil.byteToInt8(data[0]) == 0xB8) {
                dismiss();
                DialogUtils.showAlertDialog(requireActivity(),"", getString(R.string.update_failed_other_reason), getString(R.string.ok), "", null);
            }else if (ByteUtil.byteToInt8(data[0]) == 0xAA) {
                dismiss();
                Context context = requireActivity().getApplicationContext();
                DialogUtils.showAlertDialog(requireActivity(), "", getString(R.string.successfully_updated), getString(R.string.ok), "", positiveClicked -> {
//                    if (positiveClicked) {
//                        Intent intent = new Intent(AppConst.BROADCAST_DISCONNECT);
//                        LocalBroadcastManager.getInstance(context).sendBroadcast(intent);
//                    }
                });
            }
        }));

        autoDispose(viewModel.getHWVersion().subscribe(data->{
            if (data < 0) {
                //indicate failed
                dismiss();
                DialogUtils.showAlertDialog(requireActivity(), "", getString(R.string.update_failed_other_reason), getString(R.string.ok), "", null);
            }else {
                if (firmwareUtil != null) {
                    firmwareUtil.setCurrentHWVersion(data);
                    firmwareUtil.init();
                    binding.currentHardwareVersion.setText(String.valueOf(data));
                }
            }
        }));

        autoDispose(viewModel.getFWVersion().subscribe(data->{
            if (firmwareUtil != null)
                firmwareUtil.setCurrentFWVersion(data);

            binding.currentFirmwareVersion.setText(String.valueOf(data));
        }));
    }

    @Override
    public void onDestroy() {
        super.onDestroy();
        LocalBroadcastManager.getInstance(requireActivity()).unregisterReceiver(disconnectedReceiver);
    }

    @Override
    public void onFileSize(int fileSize) {
        binding.oadFileSize.setText(fileSize + " B");
        binding.oadProgress.setMax(fileSize);
    }

    @Override
    public void onTotalBlockSize(int blockSize) {
        binding.totalBlock.setText(String.valueOf(blockSize));
    }

    @Override
    public void onTransferredBlockSize(int transferredBlockSize) {
        binding.transferredBlock.setText(String.valueOf(transferredBlockSize));
        binding.oadProgress.setProgress(transferredBlockSize * FirmwareUtil.BLOCK_SIZE);
    }

    @Override
    public void onBundledFirmwareVersion(int fwVersion) {
        binding.bundledFirmwareVersion.setText(String.valueOf(fwVersion));
    }

    @Override
    public void onFileError() {
        dismiss();
        DialogUtils.showAlertDialog(requireActivity(),"", getString(R.string.wrong_file), getString(R.string.ok), "", null);
    }

    @Override
    public void onHWNotSupport() {
        dismiss();
        DialogUtils.showAlertDialog(requireActivity(),"", getString(R.string.hw_version_error), getString(R.string.ok), "", null);
    }

    @Override
    public void onReady() {
        if (BuildConfig.DEBUG) {
            startOAD();
        }else {
            if (firmwareUtil.getBundledFWVersion() > firmwareUtil.getCurrentFWVersion()) {
                startOAD();
            }else {
                dismiss();
                DialogUtils.showAlertDialog(requireActivity(),"", getString(R.string.fw_version_already_updated), getString(R.string.ok), "", null);
            }
        }
    }

    private void startOAD() {
        Log.e("Super", "FW started");
         firmwareUtil.setTransferredBlockSize(0);

        //write start oad
        byte[] data = new byte[37];
        data[0] = 1;
        byte[] fileSize = ByteUtil.intToByteArray(firmwareUtil.fileSize(), 4);
        byte[] checkSum = firmwareUtil.getCheckSum().getBytes();

        System.arraycopy(fileSize, 0, data, 1, 4);
        System.arraycopy(checkSum, 0, data, 5, 32);

        viewModel.addWriteData(new WriteObject(UUIDType.OTA_CONTROL, data));
    }

    private void sendDone() {
        viewModel.addWriteData(new WriteObject(UUIDType.OTA_CONTROL, ByteUtil.intToByteArray(2, 1)));
    }
}
