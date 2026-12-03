package com.example.shopmini.adapter;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageButton;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.bumptech.glide.Glide;
import com.example.shopmini.R;
import com.example.shopmini.model.CartItem;
import com.google.android.material.card.MaterialCardView;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

public class CartAdapter extends RecyclerView.Adapter<CartAdapter.ViewHolder> {
    public interface OnCartActionListener {
        void onIncrease(CartItem item);
        void onDecrease(CartItem item);
        void onDelete(CartItem item);
    }

    private List<CartItem> items = new ArrayList<>();
    private final OnCartActionListener listener;

    public CartAdapter(OnCartActionListener listener) {
        this.listener = listener;
    }
    public void setItems(List<CartItem> items) {
        this.items = items;
        notifyDataSetChanged();
    }
    public static class ViewHolder extends RecyclerView.ViewHolder{
        ImageView ivCartThumbnail;
        TextView tvCartTitle, tvCartPrice, tvCartSubtotal, tvCartQuantity;
        MaterialCardView btnDecrease, btnIncrease;
        ImageButton btnDelete;
        ViewHolder(@NonNull View itemView) {
            super(itemView);
            ivCartThumbnail = itemView.findViewById(R.id.ivCartThumbnail);
            tvCartTitle = itemView.findViewById(R.id.tvCartTitle);
            tvCartPrice = itemView.findViewById(R.id.tvCartPrice);
            tvCartSubtotal = itemView.findViewById(R.id.tvCartSubtotal);
            tvCartQuantity = itemView.findViewById(R.id.tvCartQuantity);
            btnDecrease = itemView.findViewById(R.id.btnDecrease);
            btnIncrease = itemView.findViewById(R.id.btnIncrease);
            btnDelete = itemView.findViewById(R.id.btnDelete);
        }
    }

    @NonNull
    @Override
    public CartAdapter.ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_cart, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull CartAdapter.ViewHolder holder, int position) {
        CartItem item = items.get(position);

        holder.tvCartTitle.setText(item.getTitle());
        holder.tvCartPrice.setText(String.format(Locale.US, "$%.2f / pcs", item.getPrice()));
        holder.tvCartSubtotal.setText(String.format(Locale.US, "$%.2f", item.getSubtotal()));
        holder.tvCartQuantity.setText(String.valueOf(item.getQuantity()));
        Glide.with(holder.itemView.getContext())
                .load(item.getThumbnail())
                .placeholder(android.R.drawable.ic_menu_gallery)
                .into(holder.ivCartThumbnail);
        holder.btnIncrease.setOnClickListener(v -> listener.onIncrease(item));
        holder.btnDecrease.setOnClickListener(v -> listener.onDecrease(item));
        holder.btnDelete.setOnClickListener(v -> listener.onDelete(item));
    }

    @Override
    public int getItemCount() {
        return items.size();
    }


}
