package com.americanproducts.f4dualcontrol.dagger.modules;

import androidx.lifecycle.ViewModel;
import androidx.lifecycle.ViewModelProvider;

import com.americanproducts.f4dualcontrol.dagger.ViewModelKey;
import com.americanproducts.f4dualcontrol.core.factory.ViewModelFactory;

import com.americanproducts.f4dualcontrol.ui.main.MainViewModel;
import com.americanproducts.f4dualcontrol.ui.main.auxport.AuxViewModel;
import com.americanproducts.f4dualcontrol.ui.main.config.ConfigViewModel;
import com.americanproducts.f4dualcontrol.ui.main.data.DataLogViewModel;
import com.americanproducts.f4dualcontrol.ui.main.firmware.FirmwareViewModel;
import com.americanproducts.f4dualcontrol.ui.main.status.DiagnosticViewModel;
import com.americanproducts.f4dualcontrol.ui.main.tankmode.TankPressureViewModel;

import dagger.Binds;
import dagger.Module;
import dagger.multibindings.IntoMap;

@Module
public abstract class ViewModelModule {

    @Binds
    abstract ViewModelProvider.Factory bindViewModelFactory(ViewModelFactory factory);

    /*
     * This method basically says
     * inject this object into a Map using the @IntoMap annotation,
     * with the  MovieListViewModel.class as key,
     * and a Provider that will build a MovieListViewModel
     * object.
     *
     * */

    @Binds
    @IntoMap
    @ViewModelKey(MainViewModel.class)
    protected abstract ViewModel deviceViewModel(MainViewModel deviceViewModel);

    @Binds
    @IntoMap
    @ViewModelKey(DiagnosticViewModel.class)
    protected abstract ViewModel diagnosticViewModel(DiagnosticViewModel diagnosticViewModel);

    @Binds
    @IntoMap
    @ViewModelKey(FirmwareViewModel.class)
    protected abstract ViewModel firmwareViewModel(FirmwareViewModel firmwareViewModel);

    @Binds
    @IntoMap
    @ViewModelKey(DataLogViewModel.class)
    protected abstract ViewModel dataLogViewModel(DataLogViewModel dataLogViewModel);

    @Binds
    @IntoMap
    @ViewModelKey(TankPressureViewModel.class)
    protected abstract ViewModel tankPressureViewModel(TankPressureViewModel tankPressureViewModel);

    @Binds
    @IntoMap
    @ViewModelKey(ConfigViewModel.class)
    protected abstract ViewModel configViewModel(ConfigViewModel configViewModel);

    @Binds
    @IntoMap
    @ViewModelKey(AuxViewModel.class)
    protected abstract ViewModel auxViewModel(AuxViewModel auxViewModel);
}