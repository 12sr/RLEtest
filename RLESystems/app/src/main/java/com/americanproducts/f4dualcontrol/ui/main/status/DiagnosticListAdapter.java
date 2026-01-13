package com.americanproducts.f4dualcontrol.ui.main.status;

import android.annotation.SuppressLint;
import android.content.Context;
import android.view.LayoutInflater;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.DiffUtil;
import androidx.recyclerview.widget.ListAdapter;
import androidx.recyclerview.widget.RecyclerView;

import com.americanproducts.f4dualcontrol.core.enums.StatusType;
import com.americanproducts.f4dualcontrol.core.utils.BindingUtils;
import com.americanproducts.f4dualcontrol.data.other.DiagnosticEntity;
import com.americanproducts.f4dualcontrol.databinding.ItemDiagnosticListBinding;


public class DiagnosticListAdapter extends ListAdapter<DiagnosticEntity, DiagnosticListAdapter.ItemViewHolder> {

    private Context context;
    private ResetClickListener callback;

    public DiagnosticListAdapter(ResetClickListener callback) {
        super(DIFF_CALLBACK);
        this.callback = callback;
    }

    @NonNull
    @Override
    public ItemViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        if (context == null)
            context = parent.getContext();

        ItemDiagnosticListBinding binding = ItemDiagnosticListBinding.inflate(LayoutInflater.from(parent.getContext()), parent, false);
        return new ItemViewHolder(binding);
    }

    @Override
    public void onBindViewHolder(@NonNull ItemViewHolder holder, int position) {
        holder.bind(getItem(position));
    }

    public class ItemViewHolder extends RecyclerView.ViewHolder{

        ItemDiagnosticListBinding binding;

        public ItemViewHolder(ItemDiagnosticListBinding binding) {
            super(binding.getRoot());

            this.binding = binding;
        }

        public void bind(DiagnosticEntity item) {
            BindingUtils.setStatusImage(binding.icon, item);
            BindingUtils.setStatusLabel(binding.status, item);
            BindingUtils.setHourLabel(binding.hourMeter, item);

            binding.hourMeter.setOnClickListener(view -> {
                if (item.getType() == StatusType.COMPRESSOR) {
                    if (callback != null) {
                        callback.onHourReset(item.getType());
                    }
                }
            });
        }
    }

    public static final DiffUtil.ItemCallback<DiagnosticEntity> DIFF_CALLBACK =
            new DiffUtil.ItemCallback<DiagnosticEntity>() {
                @Override
                public boolean areItemsTheSame(
                        @NonNull DiagnosticEntity oldItem, @NonNull DiagnosticEntity newItem) {
                    return oldItem.toString().equals(newItem.toString());
                }
                @SuppressLint("DiffUtilEquals")
                @Override
                public boolean areContentsTheSame(
                        @NonNull DiagnosticEntity oldItem, @NonNull DiagnosticEntity newItem) {
                    return oldItem.equals(newItem);
                }
            };

    public interface ResetClickListener {
        void onHourReset(StatusType type);
    }
}
