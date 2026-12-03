package com.example.shopmini;

import android.os.Bundle;
import android.util.Log;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.fragment.app.Fragment;
import androidx.fragment.app.FragmentActivity;

import com.example.shopmini.api.RetrofitClient;
import com.example.shopmini.fragment.CartFragment;
import com.example.shopmini.fragment.HomeFragment;
import com.example.shopmini.fragment.WishlistFragment;
import com.example.shopmini.model.ProductResponse;
import com.google.android.material.bottomnavigation.BottomNavigationView;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class MainActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systembars = insets.getInsets(WindowInsetsCompat.Type.systemBars());

            v.setPadding(systembars.left, systembars.top, systembars.right, 0);
            return  insets;
        });

        BottomNavigationView bottomNav = findViewById(R.id.bottomNavigation);
        if (savedInstanceState == null){
            loadFragment(new HomeFragment());
        }
        bottomNav.setOnItemSelectedListener(item -> {
            int id = item.getItemId();
            if (id == R.id.nav_home){
                loadFragment(new HomeFragment());
                return true;
            } else if (id == R.id.nav_wishlist) {
                loadFragment(new WishlistFragment());
                return true;
            } else if (id == R.id.nav_cart) {
                loadFragment(new CartFragment());
                return true;
            }
            return false;
        });
    }

    private void loadFragment(Fragment fragment){
        getSupportFragmentManager()
                .beginTransaction()
                .replace(R.id.fragmentContainer, fragment)
                .commit();
    }

}