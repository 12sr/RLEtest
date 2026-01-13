package com.americanproducts.f4dualcontrol.ui;

import android.content.Intent;
import android.graphics.PixelFormat;
import android.os.Bundle;
import android.os.Handler;
import android.view.LayoutInflater;
import android.view.WindowManager;

import com.americanproducts.f4dualcontrol.databinding.ActivitySplashBinding;
import com.americanproducts.f4dualcontrol.ui.base.BaseActivity;
import com.americanproducts.f4dualcontrol.ui.main.MainActivity;
import com.americanproducts.f4dualcontrol.ui.passkey.PasskeyActivity;

public class SplashActivity extends BaseActivity<ActivitySplashBinding> {

    private int SPLASH_TIME = 1000;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        getWindow().setFormat(PixelFormat.TRANSLUCENT);
        getWindow().setFlags(WindowManager.LayoutParams.FLAG_FULLSCREEN, WindowManager.LayoutParams.FLAG_FULLSCREEN);
    }

    @Override
    protected ActivitySplashBinding inflateBinding(LayoutInflater layoutInflater) {
        return ActivitySplashBinding.inflate(layoutInflater);
    }

    @Override
    protected void initializeVM() {
    }

    @Override
    protected void observeViewModel() {
    }

    @Override
    protected void initializeUI() {
        new Handler().postDelayed(new Runnable() {
            @Override
            public void run() {
                goToMain();
            }
        }, SPLASH_TIME);
    }

    private void goToPassKey() {
        startActivity(new Intent(this, PasskeyActivity.class));
        finish();
    }

    private void goToMain() {
        startActivity(new Intent(this, MainActivity.class));
        finish();
    }

}
