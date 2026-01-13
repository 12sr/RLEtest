package com.americanproducts.f4dualcontrol.ui.main;

import android.content.Intent;
import android.view.LayoutInflater;
import android.view.View;

import androidx.lifecycle.ViewModelProviders;

import com.americanproducts.f4dualcontrol.R;
import com.americanproducts.f4dualcontrol.data.AppConst;
import com.americanproducts.f4dualcontrol.databinding.ActivityMainBinding;
import com.americanproducts.f4dualcontrol.ui.base.BaseActivity;
import com.americanproducts.f4dualcontrol.ui.demo.DemoActivity;

public class MainActivity extends BaseActivity<ActivityMainBinding> {

    private MainViewModel viewModel;

    @Override
    protected ActivityMainBinding inflateBinding(LayoutInflater layoutInflater) {
        return ActivityMainBinding.inflate(layoutInflater);
    }

    @Override
    protected void initializeUI() {
        binding.topTitleBar.labelDemo.setVisibility(AppConst.SHOW_DEMO ? View.VISIBLE : View.GONE);
        binding.topTitleBar.labelDemo.setOnClickListener(v -> goDemo());
    }

    @Override
    protected void initializeVM() {
        viewModel = ViewModelProviders.of(this, viewModelFactory).get(MainViewModel.class);
    }

    @Override
    protected void observeViewModel() {
    }

    @Override
    public void onDestroy() {
        super.onDestroy();

        viewModel.disconnectAll();
    }

    private void goDemo() {
        startActivity(new Intent(this, DemoActivity.class));
        overridePendingTransition(R.anim.fade_in, R.anim.fade_out);
    }
}
