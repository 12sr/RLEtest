package com.americanproducts.f4dualcontrol.ui.main.debug;

import android.view.LayoutInflater;

import androidx.lifecycle.ViewModelProviders;
import androidx.navigation.fragment.NavHostFragment;

import com.americanproducts.f4dualcontrol.R;
import com.americanproducts.f4dualcontrol.databinding.FragmentDebugBinding;
import com.americanproducts.f4dualcontrol.ui.base.BaseFragment;
import com.americanproducts.f4dualcontrol.ui.main.MainViewModel;

public class DebugFragment extends BaseFragment<FragmentDebugBinding> {

    private MainViewModel viewModel;

    @Override
    public FragmentDebugBinding inflateBinding(LayoutInflater layoutInflater) {
        return FragmentDebugBinding.inflate(layoutInflater);
    }


    @Override
    public void initializeUI() {
        binding.titlebar.title.setText(getString(R.string.debug));
        binding.titlebar.back.setOnClickListener(v -> NavHostFragment.findNavController(this).navigateUp());
    }

    @Override
    public void initializeVM() {
        viewModel = ViewModelProviders.of(this, viewModelFactory).get(MainViewModel.class);
    }

    @Override
    protected void observeViewModel() {
        autoDispose(viewModel.deviceDisconnected().subscribe(data->{
            if (data) {
                NavHostFragment.findNavController(this).navigateUp();
            }
        }));
    }
}
