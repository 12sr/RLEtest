package com.americanproducts.f4dualcontrol.ui.base;

import android.app.Dialog;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.view.Window;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.viewbinding.ViewBinding;

import com.americanproducts.f4dualcontrol.R;

import dagger.android.support.AndroidSupportInjection;
import io.reactivex.disposables.CompositeDisposable;
import io.reactivex.disposables.Disposable;


public abstract class BaseDialogFragment<Binding extends ViewBinding> extends BaseInjectDialogFragment {

    public Binding binding;

    private CompositeDisposable compositeDisposable = new CompositeDisposable();

    @Override
    public void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
    }

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        super.onCreateView(inflater, container, savedInstanceState);

        binding = inflateBinding(inflater);
        View view = binding.getRoot();
        AndroidSupportInjection.inject(this);


        getDialog().requestWindowFeature(Window.FEATURE_NO_TITLE);
        setCancelable(false);
        initializeUI();
        initializeVM();
        observeViewModel();

        return view;
    }

    @Override
    public void onViewCreated(View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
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
