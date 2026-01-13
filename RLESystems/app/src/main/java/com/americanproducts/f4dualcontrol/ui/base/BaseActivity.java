package com.americanproducts.f4dualcontrol.ui.base;

import android.app.ProgressDialog;
import android.os.Bundle;
import android.view.LayoutInflater;

import androidx.activity.EdgeToEdge;
import androidx.annotation.Nullable;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.viewbinding.ViewBinding;

import com.americanproducts.f4dualcontrol.R;

import java.util.concurrent.atomic.AtomicInteger;

import io.reactivex.disposables.CompositeDisposable;
import io.reactivex.disposables.Disposable;

public abstract class BaseActivity<Binding extends ViewBinding> extends BaseInjectActivity {

    private static ProgressDialog mDialog;
    private static AtomicInteger count = new AtomicInteger();
    private CompositeDisposable compositeDisposable = new CompositeDisposable();

    public Binding binding;

    @Override
    protected void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        binding = inflateBinding(getLayoutInflater());
        EdgeToEdge.enable(this);
        setContentView(binding.getRoot());

    // Handle SDK 35+ edge-to-edge default
        ViewCompat.setOnApplyWindowInsetsListener( binding.getRoot(), (view, windowInsets) -> {
            androidx.core.graphics.Insets insets = windowInsets.getInsets(WindowInsetsCompat.Type.systemBars());

            // Apply top, bottom adjustment
            view.setPadding(
                    view.getPaddingLeft(),
                    insets.top,
                    view.getPaddingRight(),
                    insets.bottom
            );

            return windowInsets;
        });


        initializeUI();

        initializeVM();

        observeViewModel();
    }

    protected abstract Binding inflateBinding(LayoutInflater layoutInflater);

    protected abstract void initializeUI();

    protected abstract void initializeVM();

    protected abstract void observeViewModel();

    @Override
    public void onDestroy() {
        super.onDestroy();
        compositeDisposable.dispose();
    }

    @Override
    public void finish() {
        super.finish();

        overridePendingTransition(R.anim.fade_in, R.anim.fade_out);
    }

    public void showProgressDialog(boolean show) {

        int current;

        if (show){
            current = count.getAndIncrement();
            if (current < 0){
                current = 0;
                count.set(0);
            }

            if (current == 0){
                showDialog();
            }
        } else {
            current = count.decrementAndGet();

            if (current < 0){
                current = 0;
                count.set(0);
            }

            if (current == 0)
                dismissDialog();
        }
    }

    private void showDialog(){
        if (mDialog == null) {
            mDialog = new ProgressDialog(this, R.style.ProgressTheme);
            mDialog.setCancelable(false);
            mDialog.setProgressStyle(android.R.style.Widget_ProgressBar_Small);
            mDialog.setCancelable(false);

            try {
                mDialog.show();
            } catch (Exception e) {}
        }
    }

    private void dismissDialog(){
        if (mDialog != null) {
            try {
                mDialog.dismiss();
            } catch (Exception e) {}
            mDialog = null;
        }
    }

    public void autoDispose(Disposable disposable) {
        compositeDisposable.add(disposable);
    }
}
