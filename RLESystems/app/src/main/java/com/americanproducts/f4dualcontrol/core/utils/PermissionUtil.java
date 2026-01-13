package com.americanproducts.f4dualcontrol.core.utils;

import static android.content.Context.LOCATION_SERVICE;

import android.app.Activity;
import android.content.ContentResolver;
import android.content.Context;
import android.content.pm.PackageManager;
import android.location.LocationManager;
import android.provider.Settings;

import androidx.core.app.ActivityCompat;

import java.util.ArrayList;
import java.util.List;

public class PermissionUtil {
    public static List<String> noneGrantedPermissions (String[]  permissions, Context context){
        List<String> missingPermissions = new ArrayList<>();

        for (String permission : permissions){
            if (ActivityCompat.checkSelfPermission(context, permission) != PackageManager.PERMISSION_GRANTED) {
                missingPermissions.add(permission);
            }
        }

        return missingPermissions;
    }

    public static boolean permissionDeniedPermanently(Activity activity, String permission){
        return !activity.shouldShowRequestPermissionRationale(permission);
    }

    public static boolean isGPSEnabled(Context context) {
        LocationManager locationManager = (LocationManager)context.getSystemService(LOCATION_SERVICE);
        return isLocationProviderEnabled(context, locationManager);
    }

    private static boolean isLocationProviderEnabled(Context context, LocationManager locationManager) {

        ContentResolver contentResolver = context.getContentResolver();
        try {
            return Settings.Secure.getInt(contentResolver, Settings.Secure.LOCATION_MODE) != Settings.Secure.LOCATION_MODE_OFF;
        } catch (Settings.SettingNotFoundException e) {
            e.printStackTrace();
        }

        return locationManager.isProviderEnabled(LocationManager.NETWORK_PROVIDER)
                || locationManager.isProviderEnabled(LocationManager.GPS_PROVIDER);
    }
}
