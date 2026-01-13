package com.americanproducts.f4dualcontrol.dagger.modules;

import com.americanproducts.f4dualcontrol.core.CoreMobileExecutors;

import javax.inject.Singleton;

import dagger.Module;
import dagger.Provides;

@Module
public class ExecutorModule {
    @Provides
    @Singleton
    public CoreMobileExecutors provideExecutor(){
        return new CoreMobileExecutors();
    }

}
