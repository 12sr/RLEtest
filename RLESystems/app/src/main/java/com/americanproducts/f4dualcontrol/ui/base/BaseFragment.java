package com.americanproducts.f4dualcontrol.ui.base;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.viewbinding.ViewBinding;

import dagger.android.support.AndroidSupportInjection;
import io.reactivex.disposables.CompositeDisposable;
import io.reactivex.disposables.Disposable;

public abstract class BaseFragment<Binding extends ViewBinding> extends BaseInjectFragment {

    public Binding binding = null;

    private CompositeDisposable compositeDisposable = new CompositeDisposable();

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        super.onCreateView(inflater, container, savedInstanceState);

        if (binding == null) {
            binding = inflateBinding(inflater);
            AndroidSupportInjection.inject(this);

            initializeUI();
            initializeVM();
            observeViewModel();
        }

        return binding.getRoot();
    }

    public abstract Binding inflateBinding(LayoutInflater layoutInflater);

    public abstract void initializeUI();

    public abstract void initializeVM();

    protected abstract void observeViewModel();

    @Override
    public void onDestroy() {
        super.onDestroy();

        compositeDisposable.dispose();
    }

    public void autoDispose(Disposable disposable) {
        compositeDisposable.add(disposable);
    }
}
