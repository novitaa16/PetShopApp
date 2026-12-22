# PetShop Online (Android)

Tema warna: ungu muda (aksen #7A5AD8, latar #F7F3FF), mengikuti mockup deck.

Aplikasi toko online perlengkapan hewan peliharaan. Pelanggan berbelanja lewat aplikasi, admin mengelola produk, stok, dan pesanan.
Dibuat dengan Java, XML, dan SQLite sesuai laporan "Perancangan ERD dan Database Aplikasi PetShop".

## Cara menjalankan
1. Buka **Android Studio** (Hedgehog 2023.1 atau lebih baru, JDK 17).
2. Siapkan server XAMPP dulu (lihat `PANDUAN_XAMPP.md`).
3. File > Open, pilih folder `PetShopApp`, tunggu Gradle sync selesai (butuh internet pada sync pertama).
4. Pilih emulator atau HP Android (minimal Android 7.0 / API 24), lalu tekan Run.

Catatan: folder ini tidak menyertakan `gradlew`. Android Studio akan memakai Gradle bawaan, atau mengunduh Gradle 8.2 sesuai `gradle-wrapper.properties`.

## Akun
- **Admin (demo):** `admin@petshop.com` / `admin123`
- **Pelanggan:** daftar sendiri lewat tombol "Daftar" di layar login.

## Fitur (tampilan mengikuti mockup)
Pelanggan:
- Layar sambutan, registrasi, dan login dengan pilihan tab Pelanggan / Admin
- Beranda: sapaan, kolom cari, grid 6 kategori, banner promo, produk terlaris
- Katalog: chip kategori, pencarian, kartu produk dua kolom dengan tombol + Keranjang
- Detail produk: stok, rating, ulasan, pengatur jumlah, tombol + Keranjang dan Beli Sekarang
- Keranjang dengan pengatur jumlah (dibatasi stok) dan ringkasan
- Checkout: alamat, pilihan ekspedisi, metode bayar (kartu pilihan)
- Pesanan saya: chip status, kirim bukti pembayaran, batalkan, konfirmasi diterima, beri ulasan

Admin:
- Dashboard (kartu penjualan hari ini, pesanan baru, stok menipis, pesanan perlu diproses)
- Kelola produk (tambah, ubah, hapus, stok)
- Kelola pesanan (verifikasi pembayaran, input nomor resi, tandai selesai, batalkan)
- Laporan penjualan (grafik batang 5 bulan, produk terlaris, ekspor CSV lewat menu bagikan)

## Aturan bisnis
- Stok berkurang saat admin memverifikasi pembayaran, bukan saat pesanan dibuat.
- Status pesanan: Menunggu bayar > Dikemas > Dikirim > Selesai (atau Dibatalkan).
- Pesanan hanya bisa dibatalkan saat masih Menunggu bayar.
- Produk yang sudah dipakai pada pesanan tidak bisa dihapus (ubah stok menjadi 0).
- Produk dengan stok 5 atau kurang ditandai merah (menipis).

## Database
Data sekarang disimpan di **MySQL (XAMPP)** lewat API PHP di folder `petshop_api` (satu folder di atas proyek ini).
Lihat `PANDUAN_XAMPP.md` untuk langkah pemasangan. Tabelnya sama dengan laporan:
users, categories, products, cart_items, addresses, orders, order_items, payments, reviews.

## Perbedaan dengan rancangan laporan
- **Firebase belum dipakai.** Login memakai tabel `users` di MySQL dengan password bcrypt (PHP `password_hash`).
- **Bukti pembayaran** berupa teks (nomor referensi atau catatan), bukan unggah foto.
- **Foto produk** memakai emoji sesuai kategori.
- **Banner promo** di beranda hanya tampilan; diskon 20% belum dihitung di checkout. Kolom voucher, pilihan ukuran produk, dan ekspor PDF pada mockup belum ada.
- Aplikasi memanggil server secara langsung dari layar, jadi layar bisa terasa berhenti sebentar saat memuat data (cukup untuk jaringan lokal / demo).
- Koneksi memakai HTTP biasa (tanpa HTTPS) hanya untuk keperluan demo di jaringan lokal.

## Struktur kode (`app/src/main/java/com/petshop/app`)
- `WelcomeActivity` (peluncur), `LoginActivity`, `RegisterActivity`, `MainActivity` (menu bawah pelanggan atau admin)
- `HomeFragment`, `CatalogFragment` (+ `CatalogActivity`), `CartFragment`, `OrdersFragment`, `AdminProductsFragment`, `InfoFragment` (profil, dashboard, laporan)
- `ProductDetailActivity`, `CheckoutActivity`, `OrderDetailActivity`, `ProductFormActivity`
- `Api` (klien HTTP), `DbHelper` (memanggil API untuk semua data), `Models`, `Session`, `Fmt`, `Ui` (pembuat tampilan)
