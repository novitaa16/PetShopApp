package com.petshop.app;

import android.content.Context;

import org.json.JSONArray;
import org.json.JSONObject;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Akses data aplikasi. Semua data disimpan di MySQL (XAMPP) lewat API PHP.
 * Nama kelas dan metodenya sama seperti versi SQLite sebelumnya, sehingga layar tidak perlu diubah.
 */
public class DbHelper {
    private static DbHelper inst;

    public static synchronized DbHelper get(Context c) {
        if (inst == null) inst = new DbHelper(c.getApplicationContext());
        return inst;
    }

    private final Context ctx;
    private JSONObject statsCache;
    private long statsAt;
    private final Map<String, JSONObject> userStatsCache = new HashMap<>();
    private final Map<String, Long> userStatsAt = new HashMap<>();

    private DbHelper(Context c) {
        ctx = c;
    }

    private String me() {
        String u = Session.userId(ctx);
        return u == null ? "" : u;
    }

    /** Memanggil API. quiet=true berarti pesan kesalahan server ditangani pemanggil. */
    private JSONObject req(boolean quiet, String action, String... kv) {
        String[] all = new String[kv.length + 2];
        all[0] = "uid";
        all[1] = me();
        System.arraycopy(kv, 0, all, 2, kv.length);
        JSONObject r = Api.call(ctx, action, all);
        if (!quiet && !r.optBoolean("ok") && !r.optBoolean("net")) Api.toast(ctx, r.optString("error", "Terjadi kesalahan"));
        return r;
    }

    private JSONArray arr(JSONObject r) {
        JSONArray a = r.optJSONArray("data");
        return a == null ? new JSONArray() : a;
    }

    private void dirty() {
        statsCache = null;
        userStatsCache.clear();
    }

    // ---------------------------------------------------------------- pemetaan JSON ke model
    private static Models.Product mapProd(JSONObject o) {
        Models.Product p = new Models.Product();
        p.id = o.optInt("id");
        p.categoryId = o.optInt("categoryId");
        p.kategori = o.optString("kategori");
        p.nama = o.optString("nama");
        p.deskripsi = o.optString("deskripsi");
        p.harga = o.optDouble("harga");
        p.stok = o.optInt("stok");
        p.foto = o.optString("foto");
        return p;
    }

    private static Models.Order mapOrder(JSONObject o) {
        Models.Order r = new Models.Order();
        r.id = o.optInt("id");
        r.userId = o.optString("userId");
        r.pelanggan = o.optString("pelanggan");
        r.tanggal = o.optString("tanggal");
        r.ekspedisi = o.optString("ekspedisi");
        r.ongkir = o.optDouble("ongkir");
        r.total = o.optDouble("total");
        r.status = o.optString("status");
        r.noResi = o.optString("noResi");
        r.itemCount = o.optInt("itemCount");
        r.penerima = o.optString("penerima");
        r.telepon = o.optString("telepon");
        r.alamat = o.optString("alamat");
        r.metode = o.optString("metode");
        r.bukti = o.optString("bukti");
        r.statusBayar = o.optString("statusBayar");
        return r;
    }

    // ---------------------------------------------------------------- pengguna
    /** Mengembalikan pesan kesalahan, atau null jika berhasil. */
    public String register(String nama, String email, String telepon, String pass) {
        JSONObject r = req(true, "register", "nama", nama, "email", email, "telepon", telepon, "password", pass);
        return r.optBoolean("ok") ? null : r.optString("error", "Gagal mendaftar");
    }

    /** Mengembalikan {user_id, nama, peran} atau null bila gagal. */
    public String[] login(String email, String pass) {
        JSONObject r = req(true, "login", "email", email, "password", pass);
        if (!r.optBoolean("ok")) return null;
        JSONObject d = r.optJSONObject("data");
        if (d == null) return null;
        return new String[]{d.optString("user_id"), d.optString("nama"), d.optString("peran")};
    }

    /** Mengembalikan {nama, email, telepon}. */
    public String[] user(String userId) {
        JSONObject d = req(false, "user").optJSONObject("data");
        if (d == null) return new String[]{"", "", ""};
        return new String[]{d.optString("nama"), d.optString("email"), d.optString("telepon")};
    }

    // ---------------------------------------------------------------- produk
    public List<Models.Category> categories() {
        List<Models.Category> out = new ArrayList<>();
        JSONArray a = arr(req(false, "categories"));
        for (int i = 0; i < a.length(); i++) {
            Models.Category k = new Models.Category();
            k.id = a.optJSONObject(i).optInt("id");
            k.nama = a.optJSONObject(i).optString("nama");
            out.add(k);
        }
        return out;
    }

    public List<Models.Product> products(String q, int categoryId) {
        List<Models.Product> out = new ArrayList<>();
        JSONArray a = arr(req(false, "products", "q", q == null ? "" : q, "cat", String.valueOf(categoryId)));
        for (int i = 0; i < a.length(); i++) out.add(mapProd(a.optJSONObject(i)));
        return out;
    }

    public List<Models.Product> topProducts(int n) {
        List<Models.Product> out = new ArrayList<>();
        JSONArray a = arr(req(false, "top_products", "n", String.valueOf(n)));
        for (int i = 0; i < a.length(); i++) out.add(mapProd(a.optJSONObject(i)));
        return out;
    }

    public Models.Product product(int id) {
        JSONObject d = req(false, "product", "id", String.valueOf(id)).optJSONObject("data");
        return d == null ? null : mapProd(d);
    }

    public void saveProduct(Models.Product p) {
        req(false, "save_product", "id", String.valueOf(p.id), "categoryId", String.valueOf(p.categoryId), "nama", p.nama,
                "deskripsi", p.deskripsi == null ? "" : p.deskripsi, "harga", String.valueOf(p.harga),
                "stok", String.valueOf(p.stok), "foto", p.foto == null ? "" : p.foto);
        dirty();
    }

    /** Menghapus produk. Gagal (false) bila produk sudah dipakai pada pesanan. */
    public boolean deleteProduct(int id) {
        JSONObject r = req(true, "delete_product", "id", String.valueOf(id));
        dirty();
        return r.optBoolean("ok");
    }

    // ---------------------------------------------------------------- keranjang
    public List<Models.CartLine> cartLines(String userId) {
        List<Models.CartLine> out = new ArrayList<>();
        JSONArray a = arr(req(false, "cart_lines"));
        for (int i = 0; i < a.length(); i++) {
            JSONObject o = a.optJSONObject(i);
            Models.CartLine l = new Models.CartLine();
            l.cartId = o.optInt("cartId");
            l.productId = o.optInt("productId");
            l.nama = o.optString("nama");
            l.kategori = o.optString("kategori");
            l.harga = o.optDouble("harga");
            l.jumlah = o.optInt("jumlah");
            l.stok = o.optInt("stok");
            out.add(l);
        }
        return out;
    }

    public void addToCart(String userId, int productId, int qty) {
        req(false, "add_to_cart", "productId", String.valueOf(productId), "qty", String.valueOf(qty));
    }

    public void setQty(int cartId, int qty) {
        req(false, "set_qty", "cartId", String.valueOf(cartId), "qty", String.valueOf(qty));
    }

    // ---------------------------------------------------------------- pesanan
    /** Mengembalikan order_id, -1 (keranjang kosong), -2 (stok tidak cukup), atau -3 (gagal / tidak terhubung). */
    public int checkout(String userId, String nama, String tel, String alamat, String kota, String ekspedisi, double ongkir, String metode) {
        JSONObject r = req(true, "checkout", "nama", nama, "telepon", tel, "alamat", alamat, "kota", kota,
                "ekspedisi", ekspedisi, "ongkir", String.valueOf(ongkir), "metode", metode);
        dirty();
        if (r.optBoolean("ok")) {
            JSONObject d = r.optJSONObject("data");
            return d == null ? -3 : d.optInt("orderId", -3);
        }
        if (r.optBoolean("net")) return -3;
        String e = r.optString("error");
        if (e.contains("Stok")) return -2;
        if (e.contains("kosong")) return -1;
        Api.toast(ctx, e);
        return -3;
    }

    public List<Models.Order> orders(String userId, String status) {
        List<Models.Order> out = new ArrayList<>();
        JSONArray a = arr(req(false, "orders", "filterUser", userId == null ? "" : userId, "status", status == null ? "" : status));
        for (int i = 0; i < a.length(); i++) out.add(mapOrder(a.optJSONObject(i)));
        return out;
    }

    public Models.Order order(int id) {
        JSONObject d = req(false, "order", "id", String.valueOf(id)).optJSONObject("data");
        return d == null ? null : mapOrder(d);
    }

    public List<Models.OrderItem> orderItems(int orderId) {
        List<Models.OrderItem> out = new ArrayList<>();
        JSONArray a = arr(req(false, "order_items", "id", String.valueOf(orderId)));
        for (int i = 0; i < a.length(); i++) {
            JSONObject o = a.optJSONObject(i);
            Models.OrderItem it = new Models.OrderItem();
            it.productId = o.optInt("productId");
            it.nama = o.optString("nama");
            it.jumlah = o.optInt("jumlah");
            it.harga = o.optDouble("harga");
            out.add(it);
        }
        return out;
    }

    public void submitProof(int orderId, String bukti) {
        req(false, "submit_proof", "orderId", String.valueOf(orderId), "bukti", bukti);
        dirty();
    }

    /** 0 = berhasil, -1 = stok tidak cukup, -2 = bukti pembayaran belum ada, -3 = gagal / tidak terhubung. */
    public int verifyPayment(int orderId) {
        JSONObject r = req(false, "verify_payment", "orderId", String.valueOf(orderId));
        dirty();
        if (!r.optBoolean("ok")) return -3;
        JSONObject d = r.optJSONObject("data");
        return d == null ? -3 : d.optInt("code", -3);
    }

    public void setResi(int orderId, String resi) {
        req(false, "set_resi", "orderId", String.valueOf(orderId), "resi", resi);
        dirty();
    }

    public void setStatus(int orderId, String status) {
        req(false, "set_status", "orderId", String.valueOf(orderId), "status", status);
        dirty();
    }

    // ---------------------------------------------------------------- ulasan
    public void addReview(String userId, int productId, int rating, String komentar) {
        req(false, "add_review", "productId", String.valueOf(productId), "rating", String.valueOf(rating), "komentar", komentar);
    }

    public List<Models.Review> reviews(int productId) {
        List<Models.Review> out = new ArrayList<>();
        JSONArray a = arr(req(false, "reviews", "productId", String.valueOf(productId)));
        for (int i = 0; i < a.length(); i++) {
            JSONObject o = a.optJSONObject(i);
            Models.Review r = new Models.Review();
            r.user = o.optString("user");
            r.rating = o.optInt("rating");
            r.komentar = o.optString("komentar");
            r.tanggal = o.optString("tanggal");
            out.add(r);
        }
        return out;
    }

    // ---------------------------------------------------------------- statistik admin
    private JSONObject stats() {
        long now = System.currentTimeMillis();
        if (statsCache != null && now - statsAt < 3000) return statsCache;
        JSONObject d = req(false, "stats").optJSONObject("data");
        statsCache = d == null ? new JSONObject() : d;
        statsAt = now;
        return statsCache;
    }

    private JSONObject userStats(String userId) {
        long now = System.currentTimeMillis();
        Long at = userStatsAt.get(userId);
        if (at != null && now - at < 3000 && userStatsCache.containsKey(userId)) return userStatsCache.get(userId);
        JSONObject d = req(false, "user_stats").optJSONObject("data");
        JSONObject v = d == null ? new JSONObject() : d;
        userStatsCache.put(userId, v);
        userStatsAt.put(userId, now);
        return v;
    }

    public double penjualanHariIni() {
        return stats().optDouble("penjualanHariIni", 0);
    }

    public int countStatus(String status) {
        JSONObject c = stats().optJSONObject("statusCounts");
        return c == null ? 0 : c.optInt(status, 0);
    }

    public int countMenungguVerifikasi() {
        return stats().optInt("menungguVerifikasi", 0);
    }

    public int countStokMenipis() {
        return stats().optInt("stokMenipis", 0);
    }

    public int countProduk() {
        return stats().optInt("totalProduk", 0);
    }

    public double totalPenjualan() {
        return stats().optDouble("totalPenjualan", 0);
    }

    public int jumlahPesananValid() {
        return stats().optInt("pesananValid", 0);
    }

    public int countPesananHariIni() {
        return stats().optInt("pesananHariIni", 0);
    }

    public double totalBelanja(String userId) {
        return userStats(userId).optDouble("totalBelanja", 0);
    }

    public int jumlahPesanan(String userId) {
        return userStats(userId).optInt("jumlahPesanan", 0);
    }

    /** Penjualan 5 bulan terakhir: setiap elemen {label bulan (String), total (Double)}. */
    public List<Object[]> penjualanBulanan() {
        List<Object[]> out = new ArrayList<>();
        JSONArray a = stats().optJSONArray("bulanan");
        if (a == null) return out;
        for (int i = 0; i < a.length(); i++) {
            JSONObject o = a.optJSONObject(i);
            out.add(new Object[]{o.optString("label"), o.optDouble("total", 0)});
        }
        return out;
    }

    /** Produk terlaris: setiap elemen {nama, jumlah terjual}. */
    public List<String[]> produkTerlaris() {
        List<String[]> out = new ArrayList<>();
        JSONArray a = stats().optJSONArray("terlaris");
        if (a == null) return out;
        for (int i = 0; i < a.length(); i++) {
            JSONObject o = a.optJSONObject(i);
            out.add(new String[]{o.optString("nama"), o.optInt("qty") + " terjual"});
        }
        return out;
    }
}
