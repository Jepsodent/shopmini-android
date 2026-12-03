package com.example.shopmini.fragment;

import android.content.Intent;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.GridLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.shopmini.ProductDetailActivity;
import com.example.shopmini.R;
import com.example.shopmini.adapter.ProductAdapter;
import com.example.shopmini.db.DatabaseHelper;
import com.example.shopmini.model.Product;

import java.util.List;

public class WishlistFragment extends Fragment {
    private RecyclerView rvWishlist;
    private TextView tvEmptyWishlist;
    private ProductAdapter productAdapter;
    private DatabaseHelper dbHelper;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_wishlist, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        rvWishlist = view.findViewById(R.id.rvWishlist);
        tvEmptyWishlist = view.findViewById(R.id.tvEmptyWishlist);
        dbHelper = new DatabaseHelper(requireContext());
        productAdapter = new ProductAdapter(product -> {
            Intent intent = new Intent(requireContext(), ProductDetailActivity.class);
            intent.putExtra("product", product);
            startActivity(intent);
        });
        rvWishlist.setLayoutManager(new GridLayoutManager(requireContext(), 2));
        rvWishlist.setAdapter(productAdapter);
    }
    @Override
    public void onResume() {
        super.onResume();
        loadWishlist();
    }

    private void loadWishlist(){
        List<Product> wishlist = dbHelper.getWishlistProducts();
        if (wishlist.isEmpty()) {
            rvWishlist.setVisibility(View.GONE);
            tvEmptyWishlist.setVisibility(View.VISIBLE);
        } else {
            rvWishlist.setVisibility(View.VISIBLE);
            tvEmptyWishlist.setVisibility(View.GONE);
            productAdapter.setProducts(wishlist);
        }
    }
}
