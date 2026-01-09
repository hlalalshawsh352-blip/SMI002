package com.example.smi002;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageButton;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import java.util.List;

public class InvoiceItemAdapter extends RecyclerView.Adapter<InvoiceItemAdapter.VH> {

    public interface OnItemChangeListener {
        void onItemRemoved(int position);
    }

    private List<InvoiceItem> items;
    private OnItemChangeListener listener;

    public InvoiceItemAdapter(List<InvoiceItem> items, OnItemChangeListener listener) {
        this.items = items;
        this.listener = listener;
    }

    @NonNull
    @Override
    public VH onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View v = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_row_invoice, parent, false);
        return new VH(v);
    }

    @Override
    public void onBindViewHolder(@NonNull VH holder, int position) {
        InvoiceItem it = items.get(position);
        holder.tvName.setText(it.itemName);
        holder.tvQty.setText(String.valueOf(it.quantity));
        holder.tvPrice.setText(String.format("%.2f", it.price));
        holder.tvTotal.setText(String.format("%.2f", it.getTotal()));

        holder.btnDelete.setOnClickListener(v -> {
            if (listener != null) listener.onItemRemoved(position);
        });
    }

    @Override
    public int getItemCount() {
        return items.size();
    }

    public static class VH extends RecyclerView.ViewHolder {
        TextView tvName, tvQty, tvPrice, tvTotal;
        ImageButton btnDelete;

        public VH(@NonNull View itemView) {
            super(itemView);
            tvName = itemView.findViewById(R.id.tvItemName);
            tvQty = itemView.findViewById(R.id.tvQty);
            tvPrice = itemView.findViewById(R.id.tvPrice);
            tvTotal = itemView.findViewById(R.id.tvLineTotal);
            btnDelete = itemView.findViewById(R.id.btnDeleteLine);
        }
    }
}
