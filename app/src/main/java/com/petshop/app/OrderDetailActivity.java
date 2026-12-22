package com.petshop.app;

import android.os.Bundle;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;

import java.util.List;

public class OrderDetailActivity extends AppCompatActivity {
    private LinearLayout box;
    private int orderId;
    private boolean admin;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_scroll);
        box = findViewById(R.id.box);
        orderId = getIntent().getIntExtra("id", 0);
        admin = Session.isAdmin(this);
    }

    @Override
    protected void onResume() {
        super.onResume();
        render();
    }

    private void render() {
        box.removeAllViews();
        DbHelper db = DbHelper.get(this);
        Models.Order o = db.order(orderId);
        if (o == null) {
            finish();
            return;
        }
        Ui.title(this, box, "Pesanan " + Fmt.inv(o.id));
        TextView st = new TextView(this);
        st.setPadding(Ui.dp(this, 10), Ui.dp(this, 6), Ui.dp(this, 10), Ui.dp(this, 6));
        st.setTextSize(13);
        Ui.statusTag(st, o.status);
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(LinearLayout.LayoutParams.WRAP_CONTENT, LinearLayout.LayoutParams.WRAP_CONTENT);
        lp.setMargins(0, 0, 0, Ui.dp(this, 10));
        box.addView(st, lp);

        LinearLayout info = Ui.card(this, box);
        Ui.row(this, info, "Tanggal", o.tanggal);
        if (admin) Ui.row(this, info, "Pelanggan", o.pelanggan);
        Ui.row(this, info, "Penerima", o.penerima + " (" + o.telepon + ")");
        Ui.row(this, info, "Alamat", o.alamat);
        Ui.row(this, info, "Ekspedisi", o.ekspedisi);
        Ui.row(this, info, "No. resi", o.noResi == null || o.noResi.isEmpty() ? "-" : o.noResi);

        Ui.section(this, box, "Produk");
        List<Models.OrderItem> items = db.orderItems(o.id);
        boolean bisaUlas = !admin && "Selesai".equals(o.status);
        for (Models.OrderItem it : items) {
            LinearLayout c = Ui.card(this, box);
            Ui.row(this, c, it.nama + " x" + it.jumlah, Fmt.rp(it.harga * it.jumlah));
            if (bisaUlas) {
                c.setOnClickListener(v -> Ui.reviewDialog(this, "Ulasan " + it.nama, (rating, komentar) -> {
                    db.addReview(Session.userId(this), it.productId, rating, komentar);
                    Toast.makeText(this, "Terima kasih atas ulasanmu", Toast.LENGTH_SHORT).show();
                }));
            }
        }
        if (bisaUlas) Ui.note(this, box, "Ketuk produk untuk memberi ulasan.");
        LinearLayout tot = Ui.card(this, box);
        Ui.row(this, tot, "Ongkir", Fmt.rp(o.ongkir));
        Ui.row(this, tot, "Total", Fmt.rp(o.total));

        Ui.section(this, box, "Pembayaran");
        LinearLayout pay = Ui.card(this, box);
        Ui.row(this, pay, "Metode", o.metode);
        Ui.row(this, pay, "Status", o.statusBayar);
        Ui.row(this, pay, "Bukti", o.bukti == null || o.bukti.isEmpty() ? "-" : o.bukti);
        if ("Menunggu bayar".equals(o.status) && !admin) {
            String ins = "Transfer bank".equals(o.metode) ? "Transfer ke BCA 1234567890 a.n. PetShop (contoh)"
                    : "QRIS".equals(o.metode) ? "Scan QRIS toko saat membayar (contoh)" : "Kirim ke e-wallet 0812-0000-0000 (contoh)";
            Ui.note(this, pay, ins);
        }

        if (admin) adminActions(db, o);
        else customerActions(db, o);
    }

    private void customerActions(DbHelper db, Models.Order o) {
        if ("Menunggu bayar".equals(o.status)) {
            if ("Menunggu verifikasi".equals(o.statusBayar)) {
                Ui.note(this, box, "Bukti pembayaran sudah dikirim. Menunggu verifikasi admin.");
            } else {
                Ui.button(this, box, "Kirim bukti pembayaran", null, v ->
                        Ui.prompt(this, "Bukti pembayaran", "Nomor referensi / catatan transfer", t -> {
                            db.submitProof(o.id, t);
                            render();
                        }));
            }
            Ui.button(this, box, "Batalkan pesanan", "#B3261E", v -> confirm("Batalkan pesanan ini?", () -> {
                db.setStatus(o.id, "Dibatalkan");
                render();
            }));
        } else if ("Dikirim".equals(o.status)) {
            Ui.button(this, box, "Pesanan diterima", null, v -> {
                db.setStatus(o.id, "Selesai");
                render();
            });
        }
    }

    private void adminActions(DbHelper db, Models.Order o) {
        if ("Menunggu bayar".equals(o.status)) {
            if (o.bukti != null && !o.bukti.isEmpty()) {
                Ui.button(this, box, "Verifikasi pembayaran", null, v -> {
                    int r = db.verifyPayment(o.id);
                    if (r == -3) {
                        render();
                        return;
                    }
                    if (r == -1) Toast.makeText(this, "Stok produk tidak mencukupi untuk pesanan ini", Toast.LENGTH_LONG).show();
                    else if (r == -2) Toast.makeText(this, "Bukti pembayaran belum ada", Toast.LENGTH_SHORT).show();
                    else Toast.makeText(this, "Pembayaran terverifikasi, stok diperbarui", Toast.LENGTH_SHORT).show();
                    render();
                });
            } else {
                Ui.note(this, box, "Menunggu pelanggan mengirim bukti pembayaran.");
            }
            Ui.button(this, box, "Batalkan pesanan", "#B3261E", v -> confirm("Batalkan pesanan ini?", () -> {
                db.setStatus(o.id, "Dibatalkan");
                render();
            }));
        } else if ("Dikemas".equals(o.status)) {
            Ui.button(this, box, "Input nomor resi dan kirim", null, v ->
                    Ui.prompt(this, "Nomor resi", "Nomor resi pengiriman", t -> {
                        db.setResi(o.id, t);
                        render();
                    }));
        } else if ("Dikirim".equals(o.status)) {
            Ui.button(this, box, "Tandai selesai", null, v -> {
                db.setStatus(o.id, "Selesai");
                render();
            });
        }
    }

    private void confirm(String msg, Runnable yes) {
        new AlertDialog.Builder(this).setMessage(msg)
                .setPositiveButton("Ya", (d, w) -> yes.run())
                .setNegativeButton("Tidak", null).show();
    }
}
