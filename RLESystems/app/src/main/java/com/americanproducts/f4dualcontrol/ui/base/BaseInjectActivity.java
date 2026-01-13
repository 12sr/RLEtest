package com.americanproducts.f4dualcontrol.ui.base;

import android.os.Bundle;

import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;

import com.americanproducts.f4dualcontrol.core.factory.ViewModelFactory;
import com.americanproducts.f4dualcontrol.core.utils.SharedHelper;

import javax.inject.Inject;

import dagger.android.AndroidInjection;

public abstract class BaseInjectActivity extends AppCompatActivity {

    @Inject
    public ViewModelFactory viewModelFactory;

    @Inject
    public SharedHelper sharedHelper;

    @Override
    protected void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        AndroidInjection.inject(this);
    }
}
