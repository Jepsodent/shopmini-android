package com.example.shopmini.fragment;

import android.content.Intent;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.ProgressBar;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.widget.SearchView;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.GridLayoutManager;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.shopmini.ProductDetailActivity;
import com.example.shopmini.R;
import com.example.shopmini.adapter.CategoryAdapter;
import com.example.shopmini.adapter.ProductAdapter;
import com.example.shopmini.api.RetrofitClient;
import com.example.shopmini.model.Category;
import com.example.shopmini.model.Product;
import com.example.shopmini.model.ProductResponse;

import java.util.ArrayList;
import java.util.List;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class HomeFragment extends Fragment {
    private RecyclerView rvCategories, rvProducts;
    private ProgressBar progressBar;

    private TextView tvEmpty;
    private LinearLayout layoutError;
    private SearchView searchView;
    private CategoryAdapter categoryAdapter;
    private ProductAdapter productAdapter;

    private String currentCategorySlug = "all";
    private String currentSearchQuery = "";

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_home, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        rvCategories = view.findViewById(R.id.rvCategories);
        rvProducts = view.findViewById(R.id.rvProducts);
        progressBar = view.findViewById(R.id.progressBar);
        tvEmpty = view.findViewById(R.id.tvEmpty);
        layoutError = view.findViewById(R.id.layoutError);
        searchView = view.findViewById(R.id.searchView);
        Button btnRetry = view.findViewById(R.id.btnRetry);

        setupRecyclerViews();
        setupSearch();

        btnRetry.setOnClickListener(v -> {
            if(!currentSearchQuery.isEmpty()){
                searchProducts(currentSearchQuery);
            }else{
                loadProductsByCategory(currentCategorySlug);
            }
        });

        loadCategories();
        loadProductsByCategory("all");

    }

    private void setupRecyclerViews(){
        categoryAdapter = new CategoryAdapter(category -> {
            currentCategorySlug = category.getSlug();
            currentSearchQuery = "";
            searchView.setQuery("", false);
            searchView.clearFocus();
            loadProductsByCategory(currentCategorySlug);
        });

        rvCategories.setLayoutManager(new LinearLayoutManager(getContext(), LinearLayoutManager.HORIZONTAL, false))
        ;
        rvCategories.setAdapter(categoryAdapter);

        productAdapter = new ProductAdapter(product -> {
            Intent intent = new Intent(requireContext(), ProductDetailActivity.class);
            intent.putExtra("product", product);
            startActivity(intent);
        });

        rvProducts.setLayoutManager(new GridLayoutManager(getContext(), 2));
        rvProducts.setAdapter(productAdapter);

    }

    private void setupSearch(){
        searchView.setOnQueryTextListener(new SearchView.OnQueryTextListener() {
            @Override
            public boolean onQueryTextSubmit(String query) {
                String trimmed = query.trim();
                if (!trimmed.isEmpty()){
                    currentSearchQuery = trimmed;
                    categoryAdapter.resetSelection();
                    currentCategorySlug = "all";
                    searchProducts(trimmed);
                    searchView.clearFocus();
                }
                return true;
            }

            @Override
            public boolean onQueryTextChange(String newText) {
                if (newText.trim().isEmpty() && !currentSearchQuery.isEmpty()){
                    currentSearchQuery = "";
                    loadProductsByCategory(currentCategorySlug);
                }
                return true;
            }
        });
    }

    private void loadCategories(){
        RetrofitClient.getApiService().getCategories().enqueue(new Callback<List<Category>>() {
            @Override
            public void onResponse(Call<List<Category>> call, Response<List<Category>> response) {
                if(!isAdded()) return;
                if(response.isSuccessful() && response.body() != null){
                    List<Category> list = new ArrayList<>();
                    list.add(new Category("all", "All"));
                    list.addAll(response.body());
                    categoryAdapter.setCategories(list);
                }
            }

            @Override
            public void onFailure(Call<List<Category>> call, Throwable throwable) {

            }
        });
    }
    private void loadProductsByCategory(String slug){
        showLoading();
        Call<ProductResponse> call = slug.equals("all") ? RetrofitClient.getApiService().getProducts(30, 0)
                : RetrofitClient.getApiService().getProductsByCategory(slug);

        enqueueProductCall(call);

    }

    private void searchProducts(String query){
        showLoading();
        enqueueProductCall(RetrofitClient.getApiService().searchProduct(query));
    }

    private void enqueueProductCall(Call<ProductResponse> call){
        call.enqueue(new Callback<ProductResponse>() {
            @Override
            public void onResponse(Call<ProductResponse> call, Response<ProductResponse> response) {
                if (!isAdded()) return;
                progressBar.setVisibility(View.GONE);

                if(response.isSuccessful() && response.body() != null){
                    List<Product> products = response.body().getProducts();
                    if(products == null || products.isEmpty()){
                        tvEmpty.setVisibility(View.VISIBLE);
                        rvProducts.setVisibility(View.GONE);
                    }
                    else {
                        tvEmpty.setVisibility(View.GONE);
                        rvProducts.setVisibility(View.VISIBLE);
                        productAdapter.setProducts(products);
                    }
                }else{
                    layoutError.setVisibility(View.VISIBLE);
                    rvProducts.setVisibility(View.GONE);
                }
            }

            @Override
            public void onFailure(Call<ProductResponse> call, Throwable throwable) {
                if(!isAdded()) return;
                progressBar.setVisibility(View.GONE);
                layoutError.setVisibility(View.VISIBLE);
                rvProducts.setVisibility(View.GONE);
            }
        });
    }
    private void showLoading(){
        progressBar.setVisibility(View.VISIBLE);
        tvEmpty.setVisibility(View.GONE);
        layoutError.setVisibility(View.GONE);
        rvProducts.setVisibility(View.GONE);
    }

}
