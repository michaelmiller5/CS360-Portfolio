package com.example.inventoryappmiller.ui;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.DiffUtil;
import androidx.recyclerview.widget.ListAdapter;
import androidx.recyclerview.widget.RecyclerView;

import com.example.inventoryappmiller.R;
import com.example.inventoryappmiller.data.InventoryItem;

// Shows each inventory item as a row. The adapter only displays data and
// reports button presses to a listener; it no longer writes to the database.
// ListAdapter compares old and new lists so only changed rows are redrawn.
public class InventoryAdapter extends ListAdapter<InventoryItem, InventoryAdapter.ViewHolder> {

    // Receives the row button presses. Implemented by InventoryActivity.
    public interface ItemActionListener {
        void onIncrease(InventoryItem item);

        void onDecrease(InventoryItem item);

        void onDelete(InventoryItem item);
    }

    private static final DiffUtil.ItemCallback<InventoryItem> DIFF_CALLBACK =
            new DiffUtil.ItemCallback<InventoryItem>() {
                @Override
                public boolean areItemsTheSame(@NonNull InventoryItem oldItem,
                                               @NonNull InventoryItem newItem) {
                    return oldItem.getId() == newItem.getId();
                }

                @Override
                public boolean areContentsTheSame(@NonNull InventoryItem oldItem,
                                                  @NonNull InventoryItem newItem) {
                    return oldItem.equals(newItem);
                }
            };

    private final ItemActionListener listener;

    public InventoryAdapter(ItemActionListener listener) {
        super(DIFF_CALLBACK);
        this.listener = listener;
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_inventory_row, parent, false);
        ViewHolder holder = new ViewHolder(view);

        // Listeners are set once per row view. Each one looks up the item at
        // the row's current position, which handles rows that have moved.
        holder.buttonPlus.setOnClickListener(v -> withItem(holder, listener::onIncrease));
        holder.buttonMinus.setOnClickListener(v -> withItem(holder, listener::onDecrease));
        holder.buttonDelete.setOnClickListener(v -> withItem(holder, listener::onDelete));
        return holder;
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        InventoryItem item = getItem(position);
        holder.textItemName.setText(item.getName());
        holder.textItemQty.setText(String.valueOf(item.getQuantity()));
        holder.buttonMinus.setEnabled(item.getQuantity() > 0);
    }

    // Passes the row's current item to the action, skipping rows being removed.
    private void withItem(ViewHolder holder, ItemAction action) {
        int position = holder.getBindingAdapterPosition();
        if (position != RecyclerView.NO_POSITION) {
            action.run(getItem(position));
        }
    }

    private interface ItemAction {
        void run(InventoryItem item);
    }

    static class ViewHolder extends RecyclerView.ViewHolder {
        final TextView textItemName;
        final TextView textItemQty;
        final Button buttonMinus;
        final Button buttonPlus;
        final Button buttonDelete;

        ViewHolder(@NonNull View itemView) {
            super(itemView);
            textItemName = itemView.findViewById(R.id.textItemName);
            textItemQty = itemView.findViewById(R.id.textItemQty);
            buttonMinus = itemView.findViewById(R.id.buttonMinus);
            buttonPlus = itemView.findViewById(R.id.buttonPlus);
            buttonDelete = itemView.findViewById(R.id.buttonDelete);
        }
    }
}
