package com.americanproducts.f4dualcontrol.ui.main.device;

import android.Manifest;
import android.annotation.SuppressLint;
import android.app.Activity;
import android.bluetooth.BluetoothAdapter;
import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.content.IntentFilter;
import android.net.Uri;
import android.os.Handler;
import android.provider.Settings;
import android.text.TextUtils;
import android.view.LayoutInflater;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.annotation.RequiresApi;
import androidx.lifecycle.ViewModelProviders;
import androidx.localbroadcastmanager.content.LocalBroadcastManager;
import androidx.navigation.fragment.NavHostFragment;
import androidx.recyclerview.widget.LinearLayoutManager;

import com.americanproducts.f4dualcontrol.data.AppConst;
import com.americanproducts.f4dualcontrol.ui.main.firmware.FirmwareUpdateDialogFragment;
import com.blemate.blemaster.data.BleDevice;
import com.americanproducts.f4dualcontrol.R;
import com.americanproducts.f4dualcontrol.core.interfaces.DialogButtonCallback;
import com.americanproducts.f4dualcontrol.core.utils.BleUtil;
import com.americanproducts.f4dualcontrol.core.utils.CommonUtils;
import com.americanproducts.f4dualcontrol.core.utils.DialogUtils;
import com.americanproducts.f4dualcontrol.core.utils.PermissionUtil;
import com.americanproducts.f4dualcontrol.databinding.FragmentDeviceBinding;
import com.americanproducts.f4dualcontrol.ui.base.BaseActivity;
import com.americanproducts.f4dualcontrol.ui.base.BaseFragment;
import com.americanproducts.f4dualcontrol.ui.main.MainViewModel;

import java.util.ArrayList;

import javax.inject.Inject;

public class DeviceFragment extends BaseFragment<FragmentDeviceBinding> implements DeviceListAdapter.DeviceClickCallback {

    private static final String TAG = DeviceFragment.class.getSimpleName();

    private String[] locationPermission = new String[]{Manifest.permission.ACCESS_FINE_LOCATION, Manifest.permission.ACCESS_COARSE_LOCATION};
    private String[] bluetoothPermission = new String[]{Manifest.permission.BLUETOOTH_SCAN, Manifest.permission.BLUETOOTH_CONNECT};

    private MainViewModel viewModel;
    private DeviceListAdapter adapter;
    private ArrayList<BleDevice> devices = new ArrayList<>();

    private boolean isRemote = false;

    @Inject
    BleUtil bleUtil;

    private BroadcastReceiver disconnectCMDReceiver = new BroadcastReceiver() {
        @Override
        public void onReceive(Context context, Intent intent) {
            viewModel.disconnectAll();

            //perform scan again after 3 seconds.
            new Handler().postDelayed(() -> checkPermission(), 3000);
        }
    };

    @Override
    public FragmentDeviceBinding inflateBinding(LayoutInflater layoutInflater) {
        return FragmentDeviceBinding.inflate(layoutInflater);
    }

    @Override
    public void initializeUI() {

        adapter = new DeviceListAdapter(bleUtil, this);
        binding.listview.setLayoutManager(new LinearLayoutManager(requireActivity()));
        binding.listview.setAdapter(adapter);
        adapter.submitList(devices);

        binding.next.setOnClickListener(v -> next());
        binding.scan.setOnClickListener(v -> checkPermission());

        LocalBroadcastManager.getInstance(requireActivity()).registerReceiver(disconnectCMDReceiver, new IntentFilter(AppConst.BROADCAST_DISCONNECT));
    }

    @Override
    public void initializeVM() {
        viewModel = ViewModelProviders.of(requireActivity(), viewModelFactory).get(MainViewModel.class);
        checkPermission();
    }

    @Override
    protected void observeViewModel() {

        autoDispose(viewModel.showProgressDialog().subscribe(data->{
            ((BaseActivity)(requireActivity())).showProgressDialog(data);
        }));

        autoDispose(viewModel.getScanResult().subscribe(
                data->{
                    devices.clear();
                    devices.addAll(data);
                    adapter.notifyDataSetChanged();
                }
        ));

        autoDispose(viewModel.deviceConnected().subscribe(data->{
            if (data != null) {
                if (!checkDeviceExist(data.getMac())) {
                    devices.add(data);
                }

                adapter.notifyDataSetChanged();
            }
        }));

        autoDispose(viewModel.deviceDisconnected().subscribe(data->{
            if (data) {
                adapter.notifyDataSetChanged();
                sendDisconnectBroadcast();
            }
        }));

        autoDispose(viewModel.connectFailed().subscribe(data->{
            if (data) {
                viewModel.scan();
            }
        }));

        autoDispose(viewModel.isRemote().subscribe(data->{
            if (data) {
                //connected device is remote, perform firmware update
                showOTADialog();
            }
        }));
    }

    @Override
    public void deviceClicked(BleDevice device) {
        BleDevice connected = bleUtil.getConnectedDevice();

        if (connected != null) {
            viewModel.disconnect(connected);

            if (!connected.getMac().equalsIgnoreCase(device.getMac())) {
                //disconnect
                viewModel.connect(device.getMac());
            }
        }else {
            viewModel.connect(device.getMac());
        }
    }

    @Override
    public void onDestroy() {
        super.onDestroy();

        LocalBroadcastManager.getInstance(requireActivity()).unregisterReceiver(disconnectCMDReceiver);

    }

    private void sendDisconnectBroadcast() {
        Intent intent = new Intent(AppConst.BROADCAST_DEVICE_DISCONNECTED);
        LocalBroadcastManager.getInstance(requireActivity()).sendBroadcast(intent);
    }

    private void showOTADialog() {
        FirmwareUpdateDialogFragment fragment = new FirmwareUpdateDialogFragment();
        fragment.show(getChildFragmentManager(), "firmware_update");
    }

    private boolean checkDeviceExist(String mac) {
        for (BleDevice device : devices) {
            if (device.getMac().equals(mac))
                return true;
        }

        return false;
    }

    private void next() {
        if (viewModel.isDeviceConnected()) {
            if (viewModel.getRemoteValue()) {
                CommonUtils.showToast(getString(R.string.alert_remote));
            }else {
                viewModel.resetPin();
                NavHostFragment.findNavController(this).navigate(R.id.homeFragment);
            }
        }else {
            CommonUtils.showToast(getString(R.string.connect_device));
        }
    }

    /************** Check permission ********************/
    private void checkPermission() {
        if (CommonUtils.isAndroidS()) {
            checkBluetoothPermission();
        }else {
            checkGPSEnabled();
        }
    }

    /********************  Permission Check    ******************/
    private void checkGPSEnabled(){
        if (!PermissionUtil.isGPSEnabled(requireActivity())){
            showGPSEnableDialog();
            return;
        }

        checkLocationPermission();
    }

    /**
     * check if bluetooth permission is granted in android 12
     */
    @RequiresApi(api = 31)
    private void checkBluetoothPermission(){
        if (!PermissionUtil.noneGrantedPermissions(bluetoothPermission, requireActivity()).isEmpty()) {
            if (sharedHelper.isBluetoothPermissionAsked()){
                if (PermissionUtil.permissionDeniedPermanently(requireActivity(), Manifest.permission.BLUETOOTH_SCAN)){
                    showBluetoothPermissionDialog();
                }else {
                    requestBluetoothPermissionLauncher.launch(bluetoothPermission);
                }
            }else {
                requestBluetoothPermissionLauncher.launch(bluetoothPermission);
            }

            return;
        }

        checkBluetoothEnabled();
    }

    /**
     * check if location permission is granted
     */
    private void checkLocationPermission(){
        if (!PermissionUtil.noneGrantedPermissions(locationPermission, requireActivity()).isEmpty()) {
            if (sharedHelper.isLocationPermissionAsked()){
                if (PermissionUtil.permissionDeniedPermanently(requireActivity(), Manifest.permission.ACCESS_FINE_LOCATION)){
                    showLocationPermissionDialog();
                }else {
                    requestLocationPermissionLauncher.launch(locationPermission);
                }
            }else {
                requestLocationPermissionLauncher.launch(locationPermission);
            }

            return;
        }

        checkBluetoothEnabled();
    }

    /**
     * check phone bluetooth is enabled, if not request
     */
    private void checkBluetoothEnabled(){
        if (!CommonUtils.checkBluetoothIsEnabled()) {
            //enable bluetooth request
            Intent enableBtIntent = new Intent(BluetoothAdapter.ACTION_REQUEST_ENABLE);
            activityBluetoothEnableLauncher.launch(enableBtIntent);

            return;
        }

        scan();
    }

    private void scan() {
        if (!TextUtils.isEmpty(sharedHelper.getDeviceMac())) {
            viewModel.connect(sharedHelper.getDeviceMac());
        }else {
            viewModel.scan();
        }
//        viewModel.scan();
    }

    /**
     * GPS enable dialog
     */
    private void showGPSEnableDialog(){
        String message = getResources().getString(R.string.enable_gps);
        String positive = getResources().getString(R.string.settings);

        DialogUtils.showAlertDialog(requireActivity(), "", message, positive, "", gpsSettingCallback);
    }

    /**
     *  in case when user denied permission permanently, we provide option to enable it in Settings
     */
    private void showLocationPermissionDialog(){
        String message = getResources().getString(R.string.location_permission);
        String positive = getResources().getString(R.string.settings);

        DialogUtils.showAlertDialog(requireActivity(),"",  message, positive, "", locationPermissionDialogCallback);
    }

    /**
     *  in case when user denied permission permanently, we provide option to enable it in Settings
     */
    private void showBluetoothPermissionDialog(){
        String message = getResources().getString(R.string.bluetooth_permission);
        String positive = getResources().getString(R.string.settings);

        DialogUtils.showAlertDialog(requireActivity(),"",  message, positive, "", bluetoothPermissionDialogCallback);
    }

    private ActivityResultLauncher<String[]> requestLocationPermissionLauncher = registerForActivityResult(new ActivityResultContracts.RequestMultiplePermissions(), permissions -> {
       if (permissions.containsValue(false)) {
           if (!sharedHelper.isLocationPermissionAsked()){
               sharedHelper.setLocationPermissionAsked(true);
           }
           checkLocationPermission();
       }else {
           checkBluetoothEnabled();
       }
    });

    @SuppressLint("NewApi")
    private ActivityResultLauncher<String[]> requestBluetoothPermissionLauncher = registerForActivityResult(new ActivityResultContracts.RequestMultiplePermissions(), permissions-> {
        if (permissions.containsValue(false)) {
            if (!sharedHelper.isBluetoothPermissionAsked()) {
                sharedHelper.setBluetoothPermissionAsked(true);
            }

            checkBluetoothPermission();
        }else  {
            checkBluetoothEnabled();
        }
    });

    private ActivityResultLauncher<Intent> activityBluetoothEnableLauncher = registerForActivityResult(new ActivityResultContracts.StartActivityForResult(), result -> {
        if (result.getResultCode() != Activity.RESULT_OK) {
            CommonUtils.showToast(getString(R.string.enable_bluetooth));
        }
        checkBluetoothEnabled();
    });

    private ActivityResultLauncher<Intent> activityGPSEnableLauncher = registerForActivityResult(new ActivityResultContracts.StartActivityForResult(), result -> {
        checkGPSEnabled();
    });

    @SuppressLint("NewApi")
    private ActivityResultLauncher<Intent> activityBluetoothSettingsLauncher = registerForActivityResult(new ActivityResultContracts.StartActivityForResult(), result -> {
        checkBluetoothPermission();
    });

    private ActivityResultLauncher<Intent> activityLocationSettingsLauncher = registerForActivityResult(new ActivityResultContracts.StartActivityForResult(), result -> {
        checkLocationPermission();
    });

    private DialogButtonCallback gpsSettingCallback = (positiveClicked -> {
        Intent intent = new Intent(Settings.ACTION_LOCATION_SOURCE_SETTINGS);
        activityGPSEnableLauncher.launch(intent);
    });

    private DialogButtonCallback locationPermissionDialogCallback = (positiveClicked -> {
        Intent intent = new Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS);
        Uri uri = Uri.fromParts("package", requireActivity().getPackageName(), null);
        intent.setData(uri);

        activityLocationSettingsLauncher.launch(intent);
    });

    private DialogButtonCallback bluetoothPermissionDialogCallback = (positiveClicked -> {
        Intent intent = new Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS);
        Uri uri = Uri.fromParts("package", requireActivity().getPackageName(), null);
        intent.setData(uri);

        activityBluetoothSettingsLauncher.launch(intent);
    });
}
