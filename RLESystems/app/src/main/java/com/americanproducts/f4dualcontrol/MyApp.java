package com.americanproducts.f4dualcontrol;

import androidx.multidex.MultiDexApplication;

import com.orhanobut.hawk.Hawk;
import com.americanproducts.f4dualcontrol.core.utils.CommonUtils;
import com.americanproducts.f4dualcontrol.dagger.components.DaggerDiComponent;

import javax.inject.Inject;

import dagger.android.AndroidInjector;
import dagger.android.DispatchingAndroidInjector;
import dagger.android.HasAndroidInjector;

public class MyApp extends MultiDexApplication implements HasAndroidInjector {

    @Inject
    DispatchingAndroidInjector<Object> dispatchingAndroidInjector;

    @Override
    public void onCreate() {
        super.onCreate();

        Hawk.init(this).build();
        CommonUtils.init(this);

        DaggerDiComponent.builder()
                .application(this)
                .build()
                .inject(this);
    }

    @Override
    public AndroidInjector<Object> androidInjector() {
        return dispatchingAndroidInjector;
    }
}
