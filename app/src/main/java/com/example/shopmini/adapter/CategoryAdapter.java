package com.example.shopmini.adapter;

import android.graphics.Color;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.example.shopmini.R;
import com.example.shopmini.model.Category;
import com.google.android.material.card.MaterialCardView;

import java.util.ArrayList;
import java.util.List;

public class CategoryAdapter extends RecyclerView.Adapter<CategoryAdapter.ViewHolder> {
    public interface OnCategoryClickListener {
        void onCategoryClick(Category category);
    }
    private List<Category> categories = new ArrayList<>();
    private int selectedPosition = 0;
    private final OnCategoryClickListener listener;
    public  CategoryAdapter(OnCategoryClickListener listener){
        this.listener = listener;
    }
    public void setCategories(List<Category> categories) {
        this.categories = categories;
        notifyDataSetChanged();
    }

    public void resetSelection() {
        selectedPosition = 0;
        notifyDataSetChanged();
    }
    public static class ViewHolder extends RecyclerView.ViewHolder {
        MaterialCardView cardCategory;
        TextView tvCategoryName;
        public ViewHolder(@NonNull View itemView){
            super(itemView);
            cardCategory = itemView.findViewById(R.id.cardCategory);
            tvCategoryName = itemView.findViewById(R.id.tvCategoryName);
        }
    }
    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_category, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull CategoryAdapter.ViewHolder holder, int position) {
        Category category = categories.get(position);
        holder.tvCategoryName.setText(category.getName());

        if(position == selectedPosition){
            holder.cardCategory.setCardBackgroundColor(Color.parseColor("#1565C0"));
            holder.tvCategoryName.setTextColor(Color.WHITE);
        }else {
            holder.cardCategory.setCardBackgroundColor(Color.WHITE);
            holder.tvCategoryName.setTextColor((Color.parseColor("#333333")));
        }

        holder.itemView.setOnClickListener(v -> {
            int pos = holder.getBindingAdapterPosition();
            if (pos != RecyclerView.NO_POSITION){
                selectedPosition = pos;
                notifyDataSetChanged();
                listener.onCategoryClick(categories.get(pos));
            }
        });
    }

    @Override
    public int getItemCount() {
        return categories.size();
    }





}
