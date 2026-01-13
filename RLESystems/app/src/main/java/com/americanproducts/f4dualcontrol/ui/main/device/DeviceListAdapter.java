package com.americanproducts.f4dualcontrol.ui.main.device;

import android.annotation.SuppressLint;
import android.content.Context;
import android.view.LayoutInflater;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.DiffUtil;
import androidx.recyclerview.widget.ListAdapter;
import androidx.recyclerview.widget.RecyclerView;

import com.blemate.blemaster.data.BleDevice;
import com.americanproducts.f4dualcontrol.R;
import com.americanproducts.f4dualcontrol.core.utils.BleUtil;
import com.americanproducts.f4dualcontrol.databinding.ItemDeviceBinding;

public class DeviceListAdapter extends ListAdapter<BleDevice, DeviceListAdapter.ItemViewHolder> {

    private Context context;
    private DeviceClickCallback callback;
    private BleUtil bleUtil;

    public DeviceListAdapter(BleUtil bleUtil,DeviceClickCallback clickCallback) {
        super(DIFF_CALLBACK);
        this.callback = clickCallback;
        this.bleUtil = bleUtil;

    }

    @NonNull
    @Override
    public ItemViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        if (context == null)
            context = parent.getContext();

        ItemDeviceBinding binding = ItemDeviceBinding.inflate(LayoutInflater.from(parent.getContext()), parent, false);
        return new ItemViewHolder(binding);
    }

    @Override
    public void onBindViewHolder(@NonNull ItemViewHolder holder, int position) {
        holder.bind(getItem(position));
    }

    public class ItemViewHolder extends RecyclerView.ViewHolder{

        ItemDeviceBinding binding;

        public ItemViewHolder(ItemDeviceBinding binding) {
            super(binding.getRoot());

            this.binding = binding;
        }

        public void bind(BleDevice item) {
            binding.name.setText(item.getName());
            binding.mac.setText(item.getMac());
            binding.connectStatus.setText(bleUtil.isConnected(item.getMac()) ? R.string.connected : R.string.disconnected);

            binding.getRoot().setOnClickListener(v -> {
                if (callback != null) {
                    callback.deviceClicked(item);
                }
            });
        }
    }

    public static final DiffUtil.ItemCallback<BleDevice> DIFF_CALLBACK =
            new DiffUtil.ItemCallback<BleDevice>() {
                @Override
                public boolean areItemsTheSame(
                        @NonNull BleDevice oldItem, @NonNull BleDevice newItem) {
                    return oldItem.getMac().equals(newItem.getMac());
                }
                @SuppressLint("DiffUtilEquals")
                @Override
                public boolean areContentsTheSame(
                        @NonNull BleDevice oldItem, @NonNull BleDevice newItem) {
                    return oldItem.equals(newItem);
                }
            };

    public interface DeviceClickCallback {
        void deviceClicked(BleDevice device);
    }
}
