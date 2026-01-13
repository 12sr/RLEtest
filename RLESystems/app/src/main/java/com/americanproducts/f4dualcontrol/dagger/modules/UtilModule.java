package com.americanproducts.f4dualcontrol.dagger.modules;

import android.app.Application;

import androidx.annotation.NonNull;

import com.blemate.blemaster.BleManager;
import com.americanproducts.f4dualcontrol.core.utils.BleUtil;
import com.americanproducts.f4dualcontrol.core.utils.SharedHelper;

import javax.inject.Singleton;

import dagger.Module;
import dagger.Provides;

@Module
public class UtilModule {
    @Provides
    @Singleton
    public SharedHelper provideSharedHelper(){
        return new SharedHelper();
    }

    @Provides
    @Singleton
    BleManager provideBleManager(@NonNull Application application) {
        BleManager bleManager = BleManager.getInstance();
        bleManager.init(application);
        bleManager.setSplitWriteNum(30).setOperateTimeout(30000);

        return bleManager;
    }

    @Provides
    @Singleton
    BleUtil provideBleUtil(@NonNull BleManager bleManager) {
        return new BleUtil(bleManager);
    }

}
