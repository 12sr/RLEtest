package com.americanproducts.f4dualcontrol.core.utils;

import android.bluetooth.BluetoothAdapter;
import android.content.Context;
import android.net.ConnectivityManager;
import android.net.NetworkInfo;
import android.os.Build;
import android.text.SpannableString;
import android.text.Spanned;
import android.text.style.UnderlineSpan;
import android.widget.Toast;

public class CommonUtils {

    private static Context mContext;

    public static void init (Context context){
        mContext = context;
    }


    public static void showToast(String message){
        Toast.makeText(mContext, message, Toast.LENGTH_SHORT).show();
    }


    public static void showToast(String message, int duration){
        Toast.makeText(mContext, message, duration).show();
    }

    public static boolean checkBluetoothIsEnabled() {
        BluetoothAdapter mBluetoothAdapter = BluetoothAdapter.getDefaultAdapter();

        if (mBluetoothAdapter == null) {
            return false;
        } else return mBluetoothAdapter.isEnabled();
    }

    public static boolean isAndroidS() {
        return Build.VERSION.SDK_INT >= Build.VERSION_CODES.S;
    }

    public static boolean isAndroidR() {
        return Build.VERSION.SDK_INT >= Build.VERSION_CODES.R;
    }

    public static boolean isOnline() {
        ConnectivityManager connMgr = (ConnectivityManager) mContext.getSystemService(Context.CONNECTIVITY_SERVICE);
        NetworkInfo networkInfo = connMgr.getActiveNetworkInfo();

        return (networkInfo != null && networkInfo.isConnected());
    }

    public static SpannableString generateTwoLineText(String firstLine, String secondLine) {
        SpannableString string = new SpannableString(firstLine+"\n"+secondLine);
        string.setSpan(new UnderlineSpan(), 0, firstLine.length(), Spanned.SPAN_EXCLUSIVE_EXCLUSIVE);
        return string;
    }
}
