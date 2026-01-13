package com.americanproducts.f4dualcontrol.ui.base;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.DialogFragment;

import com.americanproducts.f4dualcontrol.core.factory.ViewModelFactory;
import com.americanproducts.f4dualcontrol.core.utils.SharedHelper;
import com.google.android.material.bottomsheet.BottomSheetDialogFragment;

import javax.inject.Inject;

import dagger.android.support.AndroidSupportInjection;

public abstract class BaseInjectDialogFragment extends DialogFragment {

    @Inject
    public ViewModelFactory viewModelFactory;

    @Inject
    public SharedHelper sharedHelper;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {

        AndroidSupportInjection.inject(this);

        return null;
    }
}
