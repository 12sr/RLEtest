package com.americanproducts.f4dualcontrol.dagger.modules;


import com.americanproducts.f4dualcontrol.ui.SplashActivity;
import com.americanproducts.f4dualcontrol.ui.base.BaseInjectActivity;
import com.americanproducts.f4dualcontrol.ui.demo.DemoActivity;
import com.americanproducts.f4dualcontrol.ui.main.MainActivity;
import com.americanproducts.f4dualcontrol.ui.main.WebViewActivity;
import com.americanproducts.f4dualcontrol.ui.passkey.PasskeyActivity;

import dagger.Module;
import dagger.android.ContributesAndroidInjector;

@Module
public abstract class ActivityModule {

    @ContributesAndroidInjector()
    abstract BaseInjectActivity baseActivity();

    @ContributesAndroidInjector()
    abstract SplashActivity splashActivity();

    @ContributesAndroidInjector()
    abstract PasskeyActivity passkeyActivity();

    @ContributesAndroidInjector()
    abstract MainActivity mainActivity();

    @ContributesAndroidInjector()
    abstract WebViewActivity webViewActivity();

    @ContributesAndroidInjector()
    abstract DemoActivity demoActivity();
}