package com.americanproducts.f4dualcontrol.ui.main.firmware;

import android.app.ProgressDialog;
import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.content.IntentFilter;
import android.text.TextUtils;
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
import com.americanproducts.f4dualcontrol.databinding.FragmentFirmwareBinding;
import com.americanproducts.f4dualcontrol.ui.base.BaseFragment;

public class FirmwareFragment extends BaseFragment<FragmentFirmwareBinding> implements OTACallback {

    private FirmwareUtil firmwareUtil;
    private FirmwareViewModel viewModel;
    private ProgressDialog progressDialog;

    private BroadcastReceiver disconnectedReceiver = new BroadcastReceiver() {
        @Override
        public void onReceive(Context context, Intent intent) {
            NavHostFragment.findNavController(FirmwareFragment.this).navigateUp();
        }
    };

    @Override
    public FragmentFirmwareBinding inflateBinding(LayoutInflater layoutInflater) {
        return FragmentFirmwareBinding.inflate(layoutInflater);
    }

    @Override
    public void initializeUI() {
        binding.titlebar.title.setText(getString(R.string.firmware));
        binding.titlebar.back.setOnClickListener(v -> NavHostFragment.findNavController(this).navigateUp());

        binding.start.setEnabled(false);

        firmwareUtil = new FirmwareUtil(requireActivity(), this);

        binding.start.setOnClickListener(v -> startOAD());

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
                if (progressDialog != null) {
                    progressDialog.setMessage(getString(R.string.processing));
                }
            }else if (ByteUtil.byteToInt8(data[0]) == 0xB1) {
                dismissDialog();
                DialogUtils.showAlertDialog(requireActivity(),"", getString(R.string.update_failed_create_firmware), getString(R.string.ok), "", null);
            }else if (ByteUtil.byteToInt8(data[0]) == 0xB2) {
                dismissDialog();
                DialogUtils.showAlertDialog(requireActivity(),"", getString(R.string.update_failed_write_firmware), getString(R.string.ok), "", null);
            }else if (ByteUtil.byteToInt8(data[0]) == 0xB3) {
                dismissDialog();
                DialogUtils.showAlertDialog(requireActivity(),"", getString(R.string.update_failed_timeout), getString(R.string.ok), "", null);
            }else if (ByteUtil.byteToInt8(data[0]) == 0xB4) {
                dismissDialog();
                DialogUtils.showAlertDialog(requireActivity(),"", getString(R.string.update_failed_wrong_file), getString(R.string.ok), "", null);
            }else if (ByteUtil.byteToInt8(data[0]) == 0xB5) {
                dismissDialog();
                DialogUtils.showAlertDialog(requireActivity(),"", getString(R.string.update_failed_unsupported_version), getString(R.string.ok), "", null);
            }else if (ByteUtil.byteToInt8(data[0]) == 0xB6) {
                dismissDialog();
                DialogUtils.showAlertDialog(requireActivity(),"", getString(R.string.update_failed_md5_mismatch), getString(R.string.ok), "", null);
            }else if (ByteUtil.byteToInt8(data[0]) == 0xB7) {
                dismissDialog();
                DialogUtils.showAlertDialog(requireActivity(),"", getString(R.string.update_failed_programming_flash), getString(R.string.ok), "", null);
            }else if (ByteUtil.byteToInt8(data[0]) == 0xB8) {
                dismissDialog();
                DialogUtils.showAlertDialog(requireActivity(),"", getString(R.string.update_failed_other_reason), getString(R.string.ok), "", null);
            }else if (ByteUtil.byteToInt8(data[0]) == 0xAA) {
                dismissDialog();
                Context context = requireActivity().getApplicationContext();
                Intent intent = new Intent(AppConst.BROADCAST_FIRMWARE_UPDATED);
                LocalBroadcastManager.getInstance(context).sendBroadcast(intent);

                DialogUtils.showAlertDialog(requireActivity(), "", getString(R.string.successfully_updated), getString(R.string.ok), "", positiveClicked -> {
                    if (positiveClicked) {
                        if (isAdded())
                            NavHostFragment.findNavController(FirmwareFragment.this).navigateUp();
                    }
                });

                //remove ota reference
                if (!TextUtils.isEmpty(viewModel.getMacAddress())) {
                    sharedHelper.removeOTAReference(viewModel.getMacAddress());
                }
            }
        }));

        autoDispose(viewModel.getHWVersion().subscribe(data->{
            if (firmwareUtil != null) {
                firmwareUtil.setCurrentHWVersion(data);
                firmwareUtil.init();
                binding.currentHardwareVersion.setText(String.valueOf(data));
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
        binding.start.setEnabled(false);
        DialogUtils.showAlertDialog(requireActivity(),"", getString(R.string.wrong_file), getString(R.string.ok), "", null);
    }

    @Override
    public void onHWNotSupport() {
        binding.start.setEnabled(false);
        DialogUtils.showAlertDialog(requireActivity(),"", getString(R.string.hw_version_error), getString(R.string.ok), "", null);
    }

    @Override
    public void onReady() {
        //allow downgrade for now
        binding.start.setEnabled(BuildConfig.DEBUG || firmwareUtil.getBundledFWVersion() > firmwareUtil.getCurrentFWVersion());
    }

    private void startOAD() {
        dismissDialog();
        showDialog();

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

    private void showDialog() {
        if (progressDialog == null) {
            progressDialog = new ProgressDialog(requireActivity());
            progressDialog.setTitle(getString(R.string.please_wait));
            progressDialog.setCancelable(false);
        }

        progressDialog.setMessage(String.format(getString(R.string.firmware_wait_alert)));
        progressDialog.show();
    }

    private void dismissDialog() {
        if (progressDialog != null) {
            progressDialog.dismiss();
            progressDialog = null;
        }
    }


}
