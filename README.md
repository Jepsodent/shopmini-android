# ShopMini — Mini E-Commerce Android App (Java)

Aplikasi ini menggunakan **Public REST API (DummyJSON)** untuk katalog produk online dan **SQLite (`SQLiteOpenHelper`)** untuk penyimpanan lokal (Wishlist & Keranjang Belanja).

---

## Fitur Utama

### 1. Halaman Home / Katalog Produk (`HomeFragment`)
* **Grid Produk 2 Kolom:** Menampilkan foto produk (`thumbnail`), badge diskon, judul, harga, dan rating bintang.
* **Filter Kategori Horizontal:** Mengambil daftar kategori dari API dan memfilter produk berdasarkan kategori yang dipilih (`All`, `Beauty`, `Fragrances`, `Furniture`, `Groceries`, dll).
* **Pencarian Produk (Search):** Mencari produk berdasarkan kata kunci langsung melalui endpoint search API.
* **State Handling:** Dilengkapi tampilan *Loading* (`ProgressBar`), *Empty State* saat hasil pencarian kosong, dan *Error State* dengan tombol **Coba Lagi** saat koneksi bermasalah.

### 2. Halaman Detail Produk (`ProductDetailActivity`)
* **Image Slider (`ViewPager2`):** Galeri foto produk yang bisa digeser (*swipe*) lengkap dengan indikator halaman (`1 / N`).
* **Informasi Produk Lengkap:** Menampilkan kategori, brand, judul, harga, persentase diskon, rating, sisa stok, dan deskripsi produk.
* **Aksi Simpan:** Tombol toggle **Wishlist** (indikator berubah otomatis jika sudah tersimpan) dan tombol **+ Keranjang**.

### 3. Halaman Wishlist (`WishlistFragment` — SQLite)
* Menyimpan daftar produk favorit ke database lokal **SQLite** sehingga tetap bisa dilihat meskipun perangkat **offline**.
* Klik item di Wishlist akan langsung membuka halaman Detail Produk lengkap beserta gambarnya.
* Daftar otomatis diperbarui saat kembali ke tab Wishlist (`onResume`).

### 4. Halaman Keranjang Belanja (`CartFragment` — SQLite CRUD)
* Menampilkan daftar produk di keranjang lengkap dengan harga satuan dan subtotal per item.
* **Update Quantity (`+` / `-`):** Mengubah jumlah barang dengan validasi batas maksimal stok produk.
* **Hapus Item:** Konfirmasi dialog sebelum menghapus produk dari keranjang.
* **Total Harga Otomatis:** Menghitung total harga seluruh item di keranjang secara real-time.
* **Simulasi Checkout:** Dialog konfirmasi pesanan dan pengosongan keranjang setelah pembayaran berhasil.

---

## Teknologi & Library

* **Bahasa:** Java (compileOptions Java 11)
* **UI:** XML Layout, Material Components, `RecyclerView`, `BottomNavigationView`, `ViewPager2`
* **REST API Client:** Retrofit `2.11.0` + Gson Converter `2.11.0`
* **Image Loader:** Glide `4.16.0`
* **Database Lokal:** SQLite (`SQLiteOpenHelper`)
* **Minimum SDK:** API 24 (Android 7.0) | **Target SDK:** API 37

---

## Public API yang Digunakan

Data produk diambil dari **[DummyJSON](https://dummyjson.com/)** (tanpa API key):
* `GET /products?limit=30&skip=0` — Mengambil daftar produk
* `GET /products/search?q={query}` — Pencarian produk
* `GET /products/categories` — Daftar kategori produk
* `GET /products/category/{slug}` — Produk berdasarkan kategori

---

## Database Lokal (SQLite: `shopmini.db`)

1. **Tabel `cart`**  
   Menyimpan `product_id`, `title`, `price`, `discount_percentage`, `thumbnail`, `stock`, dan `quantity`.
2. **Tabel `wishlist`**  
   Menyimpan data produk lengkap termasuk daftar URL gambar (`images_json` dalam format JSON menggunakan Gson) agar halaman detail tetap dapat dibuka secara offline.

---

## Struktur Package (`com.example.shopmini`)

```text
├── MainActivity.java              # Wadah BottomNavigationView (Home, Wishlist, Cart)
├── ProductDetailActivity.java     # Halaman detail produk & image slider
├── api/
│   ├── ApiService.java            # Daftar endpoint Retrofit
│   └── RetrofitClient.java        # Singleton instance Retrofit
├── model/
│   ├── Product.java               # Model data produk (Serializable)
│   ├── ProductResponse.java       # Wrapper response API produk
│   ├── Category.java              # Model kategori produk
│   └── CartItem.java              # Model item keranjang
├── db/
│   └── DatabaseHelper.java        # SQLiteOpenHelper (CRUD Cart & Wishlist)
├── adapter/
│   ├── ProductAdapter.java        # Adapter grid produk (Home & Wishlist)
│   ├── CategoryAdapter.java       # Adapter chip kategori horizontal
│   ├── ImageSliderAdapter.java    # Adapter ViewPager2 slider gambar
│   └── CartAdapter.java           # Adapter list keranjang belanja
└── fragment/
    ├── HomeFragment.java          # Tab Home (katalog, kategori, search)
    ├── WishlistFragment.java      # Tab Wishlist
    └── CartFragment.java          # Tab Keranjang & checkout
```

---

## Cara Menjalankan Project

1. Clone repository ini:
   ```bash
   git clone <URL_REPO_KAMU>
   ```
2. Buka folder project menggunakan **Android Studio** (support AGP `9.4.1`).
3. Tunggu proses **Gradle Sync** selesai (file `local.properties` akan dibuat otomatis oleh Android Studio).
4. Pastikan emulator atau HP fisik (minimal Android 7.0 / API 24) terhubung ke internet, lalu klik **Run**.