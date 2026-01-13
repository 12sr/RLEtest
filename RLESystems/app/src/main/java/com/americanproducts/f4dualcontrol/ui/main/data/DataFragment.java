package com.americanproducts.f4dualcontrol.ui.main.data;

import android.Manifest;
import android.app.ProgressDialog;
import android.content.BroadcastReceiver;
import android.content.ContentValues;
import android.content.Context;
import android.content.Intent;
import android.content.IntentFilter;
import android.net.Uri;
import android.os.Build;
import android.os.Environment;
import android.os.Handler;
import android.provider.MediaStore;
import android.view.LayoutInflater;
import android.view.View;

import androidx.annotation.NonNull;
import androidx.lifecycle.ViewModelProviders;
import androidx.localbroadcastmanager.content.LocalBroadcastManager;
import androidx.navigation.fragment.NavHostFragment;

import com.opencsv.CSVWriter;
import com.americanproducts.f4dualcontrol.R;
import com.americanproducts.f4dualcontrol.core.enums.UUIDType;
import com.americanproducts.f4dualcontrol.core.utils.ByteUtil;
import com.americanproducts.f4dualcontrol.core.utils.CommonUtils;
import com.americanproducts.f4dualcontrol.core.utils.DateUtil;
import com.americanproducts.f4dualcontrol.core.utils.PermissionUtil;
import com.americanproducts.f4dualcontrol.data.AppConst;
import com.americanproducts.f4dualcontrol.data.device.WriteObject;
import com.americanproducts.f4dualcontrol.databinding.FragmentDataBinding;
import com.americanproducts.f4dualcontrol.ui.base.BaseFragment;

import org.jetbrains.annotations.NotNull;

import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.FileWriter;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;

public class DataFragment extends BaseFragment<FragmentDataBinding> {

    private String[] storagePermission = new String[]{Manifest.permission.WRITE_EXTERNAL_STORAGE, Manifest.permission.READ_EXTERNAL_STORAGE};
    private static final int STORAGE_PERMISSION_CODE = 101;
    private String folderName = "Firestone F4";

    private DataLogViewModel viewModel;
    private boolean downloadStarted = false;
    private Handler mHandler = new Handler();
    private String parsedStr = "";

    private File csvFile = null;
    private CSVWriter writer = null;

    static char TAB_CHARACTER = '\u002c';
    private String lastData = "";

    private ProgressDialog progressDialog;

    private BroadcastReceiver disconnectedReceiver = new BroadcastReceiver() {
        @Override
        public void onReceive(Context context, Intent intent) {
            NavHostFragment.findNavController(DataFragment.this).navigateUp();
        }
    };

    @Override
    public FragmentDataBinding inflateBinding(LayoutInflater layoutInflater) {
        return FragmentDataBinding.inflate(layoutInflater);
    }

    @Override
    public void initializeUI() {
        binding.titlebar.title.setText(getString(R.string.data_log));
        binding.titlebar.back.setOnClickListener(v -> NavHostFragment.findNavController(this).navigateUp());

        binding.download.setOnClickListener(v -> {
            startDownload();
        });

        binding.clear.setOnClickListener(v -> viewModel.addWriteData(new WriteObject(UUIDType.DIAGNOSTIC_DATA_LOG, ByteUtil.intToByteArray(10, 1))));

        binding.fastLog.setOnClickListener(v -> viewModel.addWriteData(new WriteObject(UUIDType.DIAGNOSTIC_FAST_LOG, ByteUtil.intToByteArray(binding.fastLog.isChecked() ? 1 : 0, 1))));
        binding.fastLog.setVisibility(View.GONE);

        binding.abnormalLog.setOnClickListener(v -> viewModel.addWriteData(new WriteObject(UUIDType.DIAGNOSTIC_ABNORMAL_LOG, ByteUtil.intToByteArray(binding.abnormalLog.isChecked() ? 1 : 0, 1))));
        binding.abnormalLog.setVisibility(View.GONE);

        LocalBroadcastManager.getInstance(requireActivity()).registerReceiver(disconnectedReceiver, new IntentFilter(AppConst.BROADCAST_DEVICE_DISCONNECTED));
    }

    @Override
    public void initializeVM() {
        viewModel = ViewModelProviders.of(this, viewModelFactory).get(DataLogViewModel.class);
    }

    @Override
    protected void observeViewModel() {
        autoDispose(viewModel.getDataLog().subscribe(data->{
            if (downloadStarted) {
                parseLogData(data);
                stopDownload();
            }
        }));

        autoDispose(viewModel.fastLogChanged().subscribe(data->{
            binding.fastLog.setChecked(data);
        }));

        autoDispose(viewModel.abNormalChanged().subscribe(data->{
            binding.abnormalLog.setChecked(data);
        }));
    }

    @Override
    public void onDestroy() {
        super.onDestroy();
        viewModel.stopIndicate();
        LocalBroadcastManager.getInstance(requireActivity()).unregisterReceiver(disconnectedReceiver);
    }

    private Runnable stopRunnable = new Runnable() {
        @Override
        public void run() {
            requireActivity().runOnUiThread(new Runnable() {
                @Override
                public void run() {
                    downloadStarted = false;
                    dismissDialog();

                    if (writer != null) {
                        try {
                            writer.close();
                        } catch (IOException e) {
                            e.printStackTrace();
                        }
                    }

                    if (csvFile.exists()) {
                        saveToPublic();
                    }
                }
            });
        }
    };

    private void startDownload() {
        if (!CommonUtils.isAndroidR()) {
            if (!PermissionUtil.noneGrantedPermissions(storagePermission, requireActivity()).isEmpty()) {
                requestPermissions(storagePermission, 101);
                return;
            }
        }

        if (downloadStarted)
            return;

        downloadStarted = true;
        createCSVFile();

        showDialog();

        stopDownload();
        viewModel.addWriteData(new WriteObject(UUIDType.DIAGNOSTIC_DATA_LOG, ByteUtil.intToByteArray(1, 1)));
    }

    private void stopDownload() {
        mHandler.removeCallbacks(stopRunnable);

        mHandler.postDelayed(stopRunnable, 5000);
    }

    private void parseLogData(String data) {
        String finalData = lastData + data;
        String[] lines = finalData.split("\r\n");
        int length = lines.length;
        lastData = "";

        if (!finalData.endsWith("\r\n")) {
            length = lines.length - 1;
            lastData = lines[length];
        }

        if (length > 0) {
            for (int i = 0; i < length; i++) {
                String[] appended = lines[i].split(",");
                if (writer != null) {
                    writer.writeNext(appended, false);
                }
            }
        }
    }

    private void createCSVFile() {

        String fileName = "Firestone_" + DateUtil.convertMilliToDate(DateUtil.DATE_FORMAT_YYMMDD, System.currentTimeMillis()) + ".csv";
        csvFile = new File(requireActivity().getExternalFilesDir("csv"), fileName);

        try {
            FileWriter outputfile = new FileWriter(csvFile, true);
            writer = new CSVWriter(outputfile, TAB_CHARACTER);
        }catch (Exception e) {
        }
    }

    @Override
    public void onRequestPermissionsResult(int requestCode, @NonNull @NotNull String[] permissions, @NonNull @NotNull int[] grantResults) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults);

        if (requestCode == STORAGE_PERMISSION_CODE) {
            startDownload();
        }
    }

    private void saveToPublic () {
        if (csvFile == null || !csvFile.exists())
            return;

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            Uri contentUri;
            contentUri = MediaStore.Files.getContentUri(MediaStore.VOLUME_EXTERNAL);
            String fileName = csvFile.getName();

            ContentValues values = new ContentValues();
            values.put(MediaStore.Files.FileColumns.DISPLAY_NAME, fileName);
            values.put(MediaStore.Files.FileColumns.RELATIVE_PATH, Environment.DIRECTORY_DOWNLOADS + File.separator + folderName);
            values.put(MediaStore.Files.FileColumns.MIME_TYPE, "application/text");
            values.put(MediaStore.Video.Media.IS_PENDING, 1);

            Uri uri = requireActivity().getContentResolver().insert(contentUri, values);

            try {
                InputStream in = new FileInputStream(csvFile);
                OutputStream out = requireActivity().getContentResolver().openOutputStream(uri);

                byte[] buf = new byte[1024];
                int len;

                while ((len = in.read(buf)) > 0) {
                    out.write(buf, 0, len);
                }

                out.close();
                in.close();

                values.clear();
                values.put(MediaStore.Video.Media.IS_PENDING, 0);
                requireActivity().getContentResolver().update(uri, values, null, null);

            }catch (Exception e) {

            }

        }else {
            //store with public storage
            File file = new File(Environment.getExternalStoragePublicDirectory(Environment.DIRECTORY_DOWNLOADS), folderName);

            if (!file.exists())
                file.mkdirs();

            File finalFile = new File(file.getAbsolutePath() + File.separator + csvFile.getName());

            try {
                InputStream in = new FileInputStream(csvFile);
                OutputStream out = new FileOutputStream(finalFile);

                byte[] buf = new byte[1024];
                int len;

                while ((len = in.read(buf)) > 0) {
                    out.write(buf, 0, len);
                }

                out.close();
                in.close();
            }catch (Exception e){

            }
        }

        csvFile.delete();
    }

    private void showDialog() {
        if (progressDialog == null) {
            progressDialog = new ProgressDialog(requireActivity());
            progressDialog.setTitle(getString(R.string.please_wait));
            progressDialog.setCancelable(false);
        }

        progressDialog.setMessage(String.format(getString(R.string.download_wait_alert)));
        progressDialog.show();
    }

    private void dismissDialog() {
        if (progressDialog != null) {
            progressDialog.dismiss();
            progressDialog = null;
        }
    }
}
