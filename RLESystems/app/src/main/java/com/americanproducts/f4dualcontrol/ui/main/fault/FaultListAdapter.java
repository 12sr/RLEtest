package com.americanproducts.f4dualcontrol.ui.main.fault;

import android.annotation.SuppressLint;
import android.content.Context;
import android.view.LayoutInflater;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.DiffUtil;
import androidx.recyclerview.widget.ListAdapter;
import androidx.recyclerview.widget.RecyclerView;

import com.americanproducts.f4dualcontrol.core.utils.BindingUtils;
import com.americanproducts.f4dualcontrol.data.other.FaultEntity;
import com.americanproducts.f4dualcontrol.databinding.ItemFaultListBinding;

public class FaultListAdapter extends ListAdapter<FaultEntity, FaultListAdapter.ItemViewHolder> {

    private Context context;
    private ClearCallback callback;
    public FaultListAdapter(ClearCallback callback) {
        super(DIFF_CALLBACK);
        this.callback = callback;
    }

    @NonNull
    @Override
    public ItemViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        if (context == null)
            context = parent.getContext();

        ItemFaultListBinding binding = ItemFaultListBinding.inflate(LayoutInflater.from(parent.getContext()), parent, false);
        return new ItemViewHolder(binding);
    }

    @Override
    public void onBindViewHolder(@NonNull ItemViewHolder holder, int position) {
        holder.bind(getItem(position));
    }

    public class ItemViewHolder extends RecyclerView.ViewHolder{

        ItemFaultListBinding binding;

        public ItemViewHolder(ItemFaultListBinding binding) {
            super(binding.getRoot());

            this.binding = binding;
        }

        public void bind(FaultEntity item) {
            BindingUtils.setFaultImage(binding.icon, item.isError());
            binding.label.setText(item.getFaultType().getType());

            binding.clear.setOnClickListener(view -> {
                if (callback != null) {
                    callback.onClear(item.getFaultType().ordinal());
                }
            });
        }
    }

    public static final DiffUtil.ItemCallback<FaultEntity> DIFF_CALLBACK =
            new DiffUtil.ItemCallback<FaultEntity>() {
                @Override
                public boolean areItemsTheSame(
                        @NonNull FaultEntity oldItem, @NonNull FaultEntity newItem) {
                    return oldItem.getFaultType() == newItem.getFaultType();
                }
                @SuppressLint("DiffUtilEquals")
                @Override
                public boolean areContentsTheSame(
                        @NonNull FaultEntity oldItem, @NonNull FaultEntity newItem) {
                    return oldItem.equals(newItem);
                }
            };

    public interface ClearCallback {
        void onClear(int index);
    }
}
