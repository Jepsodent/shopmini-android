package com.example.shopmini.db;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;

import androidx.annotation.Nullable;

import com.example.shopmini.model.CartItem;
import com.example.shopmini.model.Product;
import com.example.shopmini.model.ProductResponse;
import com.google.gson.Gson;
import com.google.gson.reflect.TypeToken;

import java.lang.reflect.Array;
import java.lang.reflect.Type;
import java.util.ArrayList;
import java.util.List;

public class DatabaseHelper extends SQLiteOpenHelper {

    private static final String DATABASE_NAME = "shopmini.db";
    private static final int DATABASE_VERSION = 1;
    private static final String TABLE_CART = "cart";
    private static final String TABLE_WISHLIST = "wishlist";
    private final Gson gson = new Gson();

    public DatabaseHelper(Context context) {
        super(context, DATABASE_NAME, null, DATABASE_VERSION);
    }

    @Override
    public void onCreate(SQLiteDatabase db) {
        String createCartTable = "CREATE TABLE " + TABLE_CART + " ("
                + "product_id INTEGER PRIMARY KEY, "
                + "title TEXT, "
                + "price REAL, "
                + "discount_percentage REAL, "
                + "thumbnail TEXT, "
                + "stock INTEGER, "
                + "quantity INTEGER)";
        String createWishlistTable = "CREATE TABLE " + TABLE_WISHLIST + " ("
                + "product_id INTEGER PRIMARY KEY, "
                + "title TEXT, "
                + "description TEXT, "
                + "category TEXT, "
                + "price REAL, "
                + "discount_percentage REAL, "
                + "rating REAL, "
                + "stock INTEGER, "
                + "brand TEXT, "
                + "thumbnail TEXT, "
                + "images_json TEXT)";

        db.execSQL(createCartTable);
        db.execSQL(createWishlistTable);
    }

    @Override
    public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {
        db.execSQL("DROP TABLE IF EXISTS " + TABLE_CART);
        db.execSQL("DROP TABLE IF EXISTS " + TABLE_WISHLIST);
        onCreate(db);
    }
//    CRUD CART
    public void addToCart(Product product){
        SQLiteDatabase db = getWritableDatabase();
        Cursor cursor = db.rawQuery(
                "SELECT quantity FROM " + TABLE_CART + " WHERE product_id = ?", new String[]{String.valueOf(product.getId())});
        try {
//            kalo barisnya ada , update qty nya aja
            if(cursor.moveToFirst()){
                int currentQty = cursor.getInt(cursor.getColumnIndexOrThrow("quantity"));
                updateCartQuantity(product.getId(), currentQty + 1);
            }else {
                ContentValues values = new ContentValues();
                values.put("product_id", product.getId());
                values.put("title", product.getTitle());
                values.put("price", product.getPrice());
                values.put("discount_percentage", product.getDiscountPercentage());
                values.put("thumbnail", product.getThumbnail());
                values.put("stock", product.getStock());
                values.put("quantity", 1);
                db.insert(TABLE_CART, null, values);
            }
        }finally {
            cursor.close();
        }
    }

    public List<CartItem> getCartItems(){
        List<CartItem> items = new ArrayList<>();
        SQLiteDatabase db = getReadableDatabase();
        Cursor cursor = db.rawQuery("SELECT * FROM " + TABLE_CART + " ORDER BY rowid DESC", null);

        try {
            if (cursor.moveToFirst()) {
                do {
                    CartItem item = new CartItem();
                    item.setProductId(cursor.getInt(cursor.getColumnIndexOrThrow("product_id")));
                    item.setTitle(cursor.getString(cursor.getColumnIndexOrThrow("title")));
                    item.setPrice(cursor.getDouble(cursor.getColumnIndexOrThrow("price")));
                    item.setDiscountPercentage(cursor.getDouble(cursor.getColumnIndexOrThrow("discount_percentage")));
                    item.setThumbnail(cursor.getString(cursor.getColumnIndexOrThrow("thumbnail")));
                    item.setStock(cursor.getInt(cursor.getColumnIndexOrThrow("stock")));
                    item.setQuantity(cursor.getInt(cursor.getColumnIndexOrThrow("quantity")));
                    items.add(item);
                } while (cursor.moveToNext());
            }
        } finally {
            cursor.close();
        }
        return items;
    }

    public void updateCartQuantity(int productId, int newQuantity){
        if (newQuantity <= 0){
            removeFromCart(productId);
            return;
        }
        SQLiteDatabase db = getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put("quantity", newQuantity);
        db.update(TABLE_CART, values, "product_id = ?", new String[]{String.valueOf(productId)});
    }

    public void removeFromCart(int productId){
        SQLiteDatabase db = getWritableDatabase();
        db.delete(TABLE_CART, "product_id = ?", new String[]{String.valueOf(productId)});
    }

    public void clearCart(){
        SQLiteDatabase db = getWritableDatabase();
        db.delete(TABLE_CART, null, null);
    }
//    CRUD WISHLIST

    public void addToWishlist(Product product){
        SQLiteDatabase db = getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put("product_id", product.getId());
        values.put("title", product.getTitle());
        values.put("description", product.getDescription());
        values.put("category", product.getCategory());
        values.put("price", product.getPrice());
        values.put("discount_percentage", product.getDiscountPercentage());
        values.put("rating", product.getRating());
        values.put("stock", product.getStock());
        values.put("brand", product.getBrand());
        values.put("thumbnail", product.getThumbnail());
        String imagesJson = gson.toJson(
                product.getImages() != null ? product.getImages() : new ArrayList<String>()
        );
        values.put("images_json", imagesJson);
        db.insertWithOnConflict(TABLE_WISHLIST, null, values, SQLiteDatabase.CONFLICT_REPLACE);
    }

    public void removeFromWishlist(int productId){
        SQLiteDatabase db = getWritableDatabase();
        db.delete(TABLE_WISHLIST, "product_id =  ?", new String[]{String.valueOf(productId)});
    }

    public boolean isInWishlist(int productId){
        SQLiteDatabase db = getReadableDatabase();
        Cursor cursor = db.rawQuery("SELECT 1 FROM " + TABLE_WISHLIST + " WHERE product_id = ? LIMIT 1",
                new String[]{String.valueOf(productId)});
        try {
            return cursor.moveToFirst();
        }finally {
            cursor.close();
        }
    }
    public List<Product> getWishlistProducts(){
        List<Product> list = new ArrayList<>();
        SQLiteDatabase db = getReadableDatabase();
        Cursor cursor = db.rawQuery("SELECT * FROM " + TABLE_WISHLIST+ " ORDER BY rowid DESC", null);
        Type listType = new TypeToken<ArrayList<String>>(){}.getType();
        try {
            if(cursor.moveToFirst()){
                do {
                    Product p = new Product();
                    p.setId(cursor.getInt(cursor.getColumnIndexOrThrow("product_id")));
                    p.setTitle(cursor.getString(cursor.getColumnIndexOrThrow("title")));
                    p.setDescription(cursor.getString(cursor.getColumnIndexOrThrow("description")));
                    p.setCategory(cursor.getString(cursor.getColumnIndexOrThrow("category")));
                    p.setPrice(cursor.getDouble(cursor.getColumnIndexOrThrow("price")));
                    p.setDiscountPercentage(cursor.getDouble(cursor.getColumnIndexOrThrow("discount_percentage")));
                    p.setRating(cursor.getDouble(cursor.getColumnIndexOrThrow("rating")));
                    p.setStock(cursor.getInt(cursor.getColumnIndexOrThrow("stock")));
                    p.setBrand(cursor.getString(cursor.getColumnIndexOrThrow("brand")));
                    p.setThumbnail(cursor.getString(cursor.getColumnIndexOrThrow("thumbnail")));

                    String imagesJson = cursor.getString(cursor.getColumnIndexOrThrow("images_json"));
                    ArrayList<String> images = gson.fromJson(imagesJson, listType);
                    p.setImages(images != null ? images : new ArrayList<>());
                    list.add(p);
                } while (cursor.moveToNext());
            }
        }finally {
            cursor.close();
        }
        return list;
    }
}
