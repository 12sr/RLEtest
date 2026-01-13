package com.americanproducts.f4dualcontrol.ui.passkey;

import android.content.Intent;
import android.view.LayoutInflater;
import com.americanproducts.f4dualcontrol.databinding.ActivityPasskeyBinding;
import com.americanproducts.f4dualcontrol.ui.base.BaseActivity;
import com.americanproducts.f4dualcontrol.ui.main.MainActivity;

public class PasskeyActivity extends BaseActivity<ActivityPasskeyBinding> {

    @Override
    protected ActivityPasskeyBinding inflateBinding(LayoutInflater layoutInflater) {
        return ActivityPasskeyBinding.inflate(layoutInflater);
    }

    @Override
    protected void initializeUI() {
        binding.titlebar.back.setOnClickListener(v -> finish());

        binding.submit.setOnClickListener(v -> submit());

    }

    @Override
    protected void initializeVM() {

    }

    @Override
    protected void observeViewModel() {

    }

    private void submit() {
        startActivity(new Intent(this, MainActivity.class));
        finish();
    }
}
