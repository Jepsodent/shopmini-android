package com.example.shopmini.adapter;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.bumptech.glide.Glide;
import com.example.shopmini.R;
import com.example.shopmini.model.Product;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

public class ProductAdapter extends RecyclerView.Adapter<ProductAdapter.ViewHolder> {
    public interface OnProductClickListener {
        void onProductClick(Product product);
    }
    private List<Product> products = new ArrayList<>();
    private final OnProductClickListener listener;

    public ProductAdapter(OnProductClickListener listener){
        this.listener = listener;
    }
    public void setProducts(List<Product> products) {
        this.products = products;
        notifyDataSetChanged();
    }

    public static class ViewHolder extends RecyclerView.ViewHolder{
        ImageView ivThumbnail;
        TextView tvDiscount, tvTitle, tvPrice, tvRating;

        public ViewHolder(@NonNull View itemView) {
            super(itemView);
            ivThumbnail= itemView.findViewById(R.id.ivThumbnail);
            tvDiscount= itemView.findViewById(R.id.tvDiscount);
            tvTitle= itemView.findViewById(R.id.tvTitle);
            tvPrice= itemView.findViewById(R.id.tvPrice);
            tvRating= itemView.findViewById(R.id.tvRating);
        }
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_product, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        Product product = products.get(position);
        holder.tvTitle.setText(product.getTitle());
        holder.tvPrice.setText(String.format(Locale.US, "$%.2f", product.getPrice()));
        holder.tvRating.setText(String.format(Locale.US, "★ %.1f", product.getRating()));
        if (product.getDiscountPercentage() > 0){
            holder.tvDiscount.setVisibility(View.VISIBLE);
            holder.tvDiscount.setText(String.format(Locale.US, "-%.0f%%", product.getDiscountPercentage()));
        }else{
            holder.tvDiscount.setVisibility(View.GONE);
        }

        Glide.with(holder.itemView.getContext())
                .load(product.getThumbnail())
                .placeholder(android.R.drawable.ic_menu_gallery)
                .into(holder.ivThumbnail);

        holder.itemView.setOnClickListener(v -> {
            listener.onProductClick(product);
        });
    }

    @Override
    public int getItemCount() {
        return products.size();
    }
}
