package com.example.shopmini;

import android.content.res.ColorStateList;
import android.graphics.Color;
import android.os.Bundle;
import android.view.View;
import android.widget.ImageButton;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.viewpager2.widget.ViewPager2;

import com.example.shopmini.adapter.ImageSliderAdapter;
import com.example.shopmini.db.DatabaseHelper;
import com.example.shopmini.model.Product;
import com.google.android.material.button.MaterialButton;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

public class ProductDetailActivity extends AppCompatActivity {
    private  Product product;
    private DatabaseHelper dbHelper;
    private MaterialButton btnWishlist;
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_product_detail);

        product = (Product) getIntent().getSerializableExtra("product");
        if (product == null) {
            Toast.makeText(this, "Produk tidak ditemukan", Toast.LENGTH_SHORT).show();
            finish();
            return;
        }
        dbHelper = new DatabaseHelper(this);
        initViews();
    }
    private void initViews(){
        ImageButton btnBack = findViewById(R.id.btnBack);
        ViewPager2 viewPagerImages = findViewById(R.id.viewPagerImages);
        TextView tvImageIndicator = findViewById(R.id.tvImageIndicator);
        TextView tvBrandCategory = findViewById(R.id.tvBrandCategory);
        TextView tvDetailTitle = findViewById(R.id.tvDetailTitle);
        TextView tvDetailPrice = findViewById(R.id.tvDetailPrice);
        TextView tvDetailDiscount = findViewById(R.id.tvDetailDiscount);
        TextView tvDetailRatingStock = findViewById(R.id.tvDetailRatingStock);
        TextView tvDetailDescription = findViewById(R.id.tvDetailDescription);
        btnWishlist = findViewById(R.id.btnWishlist);
        MaterialButton btnAddToCart = findViewById(R.id.btnAddToCart);
        btnBack.setOnClickListener(v -> finish());
        updateWishlistButton();

//        Fallback
        List<String> imageList = new ArrayList<>();
        if (product.getImages() != null && !product.getImages().isEmpty()){
            imageList.addAll(product.getImages());
        } else if (product.getThumbnail() != null) {
            imageList.add(product.getThumbnail());
        }

        ImageSliderAdapter sliderAdapter = new ImageSliderAdapter(imageList);
        viewPagerImages.setAdapter(sliderAdapter);
        tvImageIndicator.setText("1 / " + imageList.size());

        viewPagerImages.registerOnPageChangeCallback(new ViewPager2.OnPageChangeCallback() {
            @Override
            public void onPageSelected(int position) {
                tvImageIndicator.setText((position + 1) + " / "+imageList.size());
            }
        });

        String categoryText = product.getCategory() != null ? product.getCategory().toUpperCase(Locale.US) : "";
        if (product.getBrand() != null && !product.getBrand().isEmpty()){
            tvBrandCategory.setText(categoryText + " • " + product.getBrand().toUpperCase(Locale.US));
        }else {
            tvBrandCategory.setText(categoryText);
        }
        tvDetailTitle.setText(product.getTitle());
        tvDetailPrice.setText(String.format(Locale.US, "$%.2f", product.getPrice()));

        if(product.getDiscountPercentage() > 0){
            tvDetailDiscount.setVisibility(View.VISIBLE);
            tvDetailDiscount.setText(String.format(Locale.US, "-%.0f%%", product.getDiscountPercentage()));
        }else {
            tvDetailDiscount.setVisibility(View.GONE);
        }

        tvDetailRatingStock.setText(String.format(Locale.US,
                "★ %.1f  •  Stok: %d", product.getRating(), product.getStock()));
        tvDetailDescription.setText(product.getDescription());

        btnWishlist.setOnClickListener(v -> {
            if(dbHelper.isInWishlist(product.getId())){
                dbHelper.removeFromWishlist(product.getId());
                Toast.makeText(this, "Dihapus dari Wishlist", Toast.LENGTH_SHORT).show();
            }else{
                dbHelper.addToWishlist(product);
                Toast.makeText(this, "Disimpan ke Wishlist", Toast.LENGTH_SHORT).show();
            }
            updateWishlistButton();
        });

        btnAddToCart.setOnClickListener(v -> {
            if(product.getStock() <= 0){
                Toast.makeText(this, "Maaf, stok habis", Toast.LENGTH_SHORT).show();
                return;
            }
            dbHelper.addToCart(product);
            Toast.makeText(this, "Ditambahkan ke Keranjang", Toast.LENGTH_SHORT).show();
        });
    }


    private  void updateWishlistButton(){
        if(dbHelper.isInWishlist(product.getId())) {
            btnWishlist.setText("Di Wishlist");
            btnWishlist.setBackgroundTintList(ColorStateList.valueOf(Color.parseColor("#D32F2F")));
            btnWishlist.setTextColor(Color.WHITE);
            btnWishlist.setIconTint(ColorStateList.valueOf(Color.WHITE));
        }else {
            btnWishlist.setText("Wishlist");
            btnWishlist.setBackgroundTintList(ColorStateList.valueOf(Color.parseColor("#FFF5F5")));
            btnWishlist.setTextColor(Color.parseColor("#D32F2F"));
            btnWishlist.setIconTint(ColorStateList.valueOf(Color.parseColor("#D32F2F")));
        }
    }
}