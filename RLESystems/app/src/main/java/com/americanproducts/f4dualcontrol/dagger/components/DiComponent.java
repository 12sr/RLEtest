package com.americanproducts.f4dualcontrol.dagger.components;

import android.app.Application;

import com.americanproducts.f4dualcontrol.MyApp;
import com.americanproducts.f4dualcontrol.dagger.modules.ActivityModule;
import com.americanproducts.f4dualcontrol.dagger.modules.ExecutorModule;
import com.americanproducts.f4dualcontrol.dagger.modules.FragmentModule;
import com.americanproducts.f4dualcontrol.dagger.modules.UtilModule;
import com.americanproducts.f4dualcontrol.dagger.modules.ViewModelModule;

import javax.inject.Singleton;

import dagger.BindsInstance;
import dagger.Component;
import dagger.android.support.AndroidSupportInjectionModule;

@Singleton
@Component(modules = {UtilModule.class, ViewModelModule.class,
                        ActivityModule.class, FragmentModule.class, AndroidSupportInjectionModule.class, ExecutorModule.class})
public interface DiComponent {
    @Component.Builder
    interface Builder {

        @BindsInstance
        Builder application(Application application);

        DiComponent build();
    }


    /*
     * This is our custom Application class
     * */
    void inject(MyApp app);
}
