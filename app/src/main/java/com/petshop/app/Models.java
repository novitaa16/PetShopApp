package com.petshop.app;

public final class Models {
    private Models() { }

    public static class Category {
        public int id;
        public String nama;

        @Override
        public String toString() {
            return nama;
        }
    }

    public static class Product {
        public int id;
        public int categoryId;
        public String kategori;
        public String nama;
        public String deskripsi;
        public double harga;
        public int stok;
        public String foto;
    }

    public static class CartLine {
        public int cartId;
        public int productId;
        public String nama;
        public String kategori;
        public double harga;
        public int jumlah;
        public int stok;

        public double subtotal() {
            return harga * jumlah;
        }
    }

    public static class Order {
        public int id;
        public String userId;
        public String pelanggan;
        public String tanggal;
        public String ekspedisi;
        public double ongkir;
        public double total;
        public String status;
        public String noResi;
        public int itemCount;
        public String penerima;
        public String telepon;
        public String alamat;
        public String metode;
        public String bukti;
        public String statusBayar;
    }

    public static class OrderItem {
        public int productId;
        public String nama;
        public int jumlah;
        public double harga;
    }

    public static class Review {
        public String user;
        public int rating;
        public String komentar;
        public String tanggal;
    }
}
