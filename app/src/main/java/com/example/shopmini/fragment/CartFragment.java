package com.example.shopmini.fragment;

import android.app.AlertDialog;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.shopmini.R;
import com.example.shopmini.adapter.CartAdapter;
import com.example.shopmini.db.DatabaseHelper;
import com.example.shopmini.model.CartItem;
import com.google.android.material.button.MaterialButton;

import java.util.List;
import java.util.Locale;

public class CartFragment extends Fragment {
    private RecyclerView rvCart;
    private TextView tvEmptyCart, tvTotalPrice;
    private LinearLayout layoutCheckoutBar;
    private MaterialButton btnCheckout;
    private CartAdapter cartAdapter;
    private DatabaseHelper dbHelper;
    private double currentTotal = 0.0;
    private int currentTotalQty = 0;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_cart, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        rvCart = view.findViewById(R.id.rvCart);
        tvEmptyCart = view.findViewById(R.id.tvEmptyCart);
        tvTotalPrice = view.findViewById(R.id.tvTotalPrice);
        layoutCheckoutBar = view.findViewById(R.id.layoutCheckoutBar);
        btnCheckout = view.findViewById(R.id.btnCheckout);

        dbHelper = new DatabaseHelper(requireContext());
        cartAdapter = new CartAdapter(new CartAdapter.OnCartActionListener() {
            @Override
            public void onIncrease(CartItem item) {
                if (item.getQuantity() >= item.getStock()){
                    Toast.makeText(requireContext(), "Stock maksimal tercapai", Toast.LENGTH_SHORT).show();
                    return;
                }
                dbHelper.updateCartQuantity(item.getProductId(), item.getQuantity() + 1);
                loadCart();
            }
            @Override
            public void onDecrease(CartItem item) {
                if (item.getQuantity() <= 1){
                    confirmDelete(item);
                }else{
                    dbHelper.updateCartQuantity(item.getProductId(), item.getQuantity() - 1);
                    loadCart();
                }
            }
            @Override
            public void onDelete(CartItem item) {
                confirmDelete(item);
            }
        });
        rvCart.setLayoutManager(new LinearLayoutManager(requireContext()));
        rvCart.setAdapter(cartAdapter);
        btnCheckout.setOnClickListener(v -> showCheckoutDialog());
    }

    @Override
    public void onResume() {
        super.onResume();
        loadCart();
    }

    private void loadCart(){
        List<CartItem> items = dbHelper.getCartItems();
        currentTotal = 0.0;
        currentTotalQty = 0;

        for (CartItem item: items) {
            currentTotal += item.getSubtotal();
            currentTotalQty += item.getQuantity();
        }
        if (items.isEmpty()){
            rvCart.setVisibility(View.GONE);
            tvEmptyCart.setVisibility(View.VISIBLE);
            layoutCheckoutBar.setVisibility(View.GONE);
        }else{
            rvCart.setVisibility(View.VISIBLE);
            tvEmptyCart.setVisibility(View.GONE);
            layoutCheckoutBar.setVisibility(View.VISIBLE);
            cartAdapter.setItems(items);
            tvTotalPrice.setText(String.format(Locale.US, "$%.2f", currentTotal));
        }
    }
    private void confirmDelete(CartItem item){
        new AlertDialog.Builder(requireContext())
                .setTitle("Hapus Produk")
                .setMessage("Hapus \"" + item.getTitle() + "\" dari keranjang?")
                .setPositiveButton("Hapus", (dialog, which) -> {
                    dbHelper.removeFromCart(item.getProductId());
                    loadCart();
                })
                .setNegativeButton("Batal", null)
                .show();
    }
    private void showCheckoutDialog(){
        new AlertDialog.Builder(requireContext())
                .setTitle("Konfirmasi Checkout")
                .setMessage(String.format(Locale.US, "Total %d barang dengan total harga $%.2f.\n\nProses pesanan sekarang?", currentTotalQty, currentTotal))
                .setPositiveButton("Bayar Sekarang", (dialog, which) -> {
                    dbHelper.clearCart();
                    loadCart();
                    new AlertDialog.Builder(requireContext())
                            .setTitle("Pesanan Berhasil!")
                            .setMessage("Terima kasih sudah berbelanja di ShopMini.")
                            .setPositiveButton("OK", null)
                            .show();
                })
                .setNegativeButton("Batal", null)
                .show();
    }
}
