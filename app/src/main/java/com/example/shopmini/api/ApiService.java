package com.example.shopmini.api;

import com.example.shopmini.model.Category;
import com.example.shopmini.model.ProductResponse;

import java.util.List;

import retrofit2.Call;
import retrofit2.http.GET;
import retrofit2.http.Path;
import retrofit2.http.Query;

public interface ApiService {

    // Ambil smua daftar produk (cth: ?limit=30&skip=0)
    @GET("products")
    Call<ProductResponse> getProducts(
            @Query("limit") int limit,
            @Query("skip") int skip
    );

//    Search produk (cth: /products/search?q=phone)
    @GET("products/search")
    Call<ProductResponse> searchProduct(@Query("q") String query);

    @GET("products/categories")
    Call<List<Category>> getCategories();

//    /products/category/beauty
    @GET("products/category/{slug}")
    Call<ProductResponse> getProductsByCategory(@Path("slug") String slug);


}
