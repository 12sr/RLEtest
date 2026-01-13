package com.americanproducts.f4dualcontrol.dagger.modules;

import com.americanproducts.f4dualcontrol.ui.base.BaseInjectDialogFragment;
import com.americanproducts.f4dualcontrol.ui.base.BaseInjectFragment;
import com.americanproducts.f4dualcontrol.ui.main.auxport.AuxFragment;
import com.americanproducts.f4dualcontrol.ui.main.config.ConfigFragment;
import com.americanproducts.f4dualcontrol.ui.main.data.DataFragment;
import com.americanproducts.f4dualcontrol.ui.main.device.DeviceFragment;
import com.americanproducts.f4dualcontrol.ui.main.debug.DebugFragment;
import com.americanproducts.f4dualcontrol.ui.main.fault.FaultFragment;
import com.americanproducts.f4dualcontrol.ui.main.firmware.FirmwareFragment;
import com.americanproducts.f4dualcontrol.ui.main.firmware.FirmwareUpdateDialogFragment;
import com.americanproducts.f4dualcontrol.ui.main.home.HomeFragment;
import com.americanproducts.f4dualcontrol.ui.main.memory.MemoryFragment;
import com.americanproducts.f4dualcontrol.ui.main.status.DiagnosticsFragment;
import com.americanproducts.f4dualcontrol.ui.main.tankmode.TankPressureFragment;


import dagger.Module;
import dagger.android.ContributesAndroidInjector;

@Module
public abstract class FragmentModule {

    @ContributesAndroidInjector()
    abstract BaseInjectFragment baseInjectFragment();

    @ContributesAndroidInjector()
    abstract BaseInjectDialogFragment baseInjectDialogFragment();

    @ContributesAndroidInjector()
    abstract DeviceFragment deviceFragment();

    @ContributesAndroidInjector()
    abstract FaultFragment faultFragment();

    @ContributesAndroidInjector()
    abstract DiagnosticsFragment statusFragment();

    @ContributesAndroidInjector()
    abstract DebugFragment debugFragment();

    @ContributesAndroidInjector()
    abstract HomeFragment homeFragment();

    @ContributesAndroidInjector()
    abstract AuxFragment auxFragment();

    @ContributesAndroidInjector()
    abstract TankPressureFragment tankPressureFragment();

    @ContributesAndroidInjector()
    abstract DataFragment dataFragment();

    @ContributesAndroidInjector()
    abstract ConfigFragment configFragment();

    @ContributesAndroidInjector()
    abstract FirmwareFragment firmwareFragment();

    @ContributesAndroidInjector()
    abstract MemoryFragment memoryFragment();

    @ContributesAndroidInjector()
    abstract FirmwareUpdateDialogFragment firmwareUpdateDialogFragment();
}