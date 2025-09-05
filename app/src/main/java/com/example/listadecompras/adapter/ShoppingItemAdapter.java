package com.example.listadecompras.adapter;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.CheckBox;
import android.widget.ImageButton;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;
import com.example.listadecompras.R;
import com.example.listadecompras.model.ShoppingItem;

import java.text.SimpleDateFormat;
import java.util.List;
import java.util.Locale;

public class ShoppingItemAdapter extends RecyclerView.Adapter<ShoppingItemAdapter.ViewHolder> {
    private List<ShoppingItem> items;
    private OnItemClickListener listener;
    private SimpleDateFormat dateFormat = new SimpleDateFormat("dd/MM/yyyy", Locale.getDefault());

    public interface OnItemClickListener {
        void onItemClick(ShoppingItem item);
        void onItemStatusChanged(ShoppingItem item, boolean isChecked);
        void onItemLongClick(ShoppingItem item);
    }

    public ShoppingItemAdapter(List<ShoppingItem> items) {
        this.items = items;
    }

    public void setOnItemClickListener(OnItemClickListener listener) {
        this.listener = listener;
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_shopping, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        ShoppingItem item = items.get(position);
        holder.bind(item);
    }

    @Override
    public int getItemCount() {
        return items.size();
    }

    public void updateItems(List<ShoppingItem> newItems) {
        this.items = newItems;
        notifyDataSetChanged();
    }

    public class ViewHolder extends RecyclerView.ViewHolder {
        private TextView textProductName;
        private TextView textDate;
        private CheckBox checkBoxStatus;
        private ImageButton btnDelete;

        public ViewHolder(@NonNull View itemView) {
            super(itemView);
            textProductName = itemView.findViewById(R.id.textProductName);
            textDate = itemView.findViewById(R.id.textDate);
            checkBoxStatus = itemView.findViewById(R.id.checkBoxStatus);
            btnDelete = itemView.findViewById(R.id.btnDelete);
        }

        public void bind(ShoppingItem item) {
            textProductName.setText(item.getProductName());
            textDate.setText(dateFormat.format(item.getDate()));
            checkBoxStatus.setChecked(item.isPurchased());

            // Cambiar estilo según el estado
            if (item.isPurchased()) {
                textProductName.setAlpha(0.6f);
                textDate.setAlpha(0.6f);
            } else {
                textProductName.setAlpha(1.0f);
                textDate.setAlpha(1.0f);
            }

            checkBoxStatus.setOnCheckedChangeListener((buttonView, isChecked) -> {
                if (listener != null) {
                    listener.onItemStatusChanged(item, isChecked);
                }
            });

            // Click listener para el botón de eliminar
            btnDelete.setOnClickListener(v -> {
                if (listener != null) {
                    listener.onItemLongClick(item); // Usar el mismo método que long press
                }
            });

            itemView.setOnClickListener(v -> {
                if (listener != null) {
                    listener.onItemClick(item);
                }
            });

            itemView.setOnLongClickListener(v -> {
                if (listener != null) {
                    listener.onItemLongClick(item);
                }
                return true;
            });
        }
    }
}
