

Aplikasi toko online perlengkapan hewan peliharaan. Pelanggan berbelanja lewat aplikasi, admin mengelola produk, stok, dan pesanan.
Dibuat dengan Java, XML, PHP, dan MySQL (XAMPP). sesuai laporan "Perancangan ERD dan Database Aplikasi PetShop".


## Fitur 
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

## Cara menjalankan
1. Salin folder `petshop_api` ke `htdocs` XAMPP.
2. Nyalakan Apache dan MySQL, lalu import `petshop.sql`.
3. Jalankan aplikasi, lalu atur alamat server ke `http://IP-laptop/petshop_api/`.

