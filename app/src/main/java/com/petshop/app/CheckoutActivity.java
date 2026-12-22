package com.petshop.app;

import android.content.Intent;
import android.os.Bundle;
import android.text.InputType;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import java.util.List;

public class CheckoutActivity extends AppCompatActivity {
    private static final String[] EKSPEDISI = {"JNE Reguler · 2-3 hari", "J&T Express · 2-3 hari", "SiCepat · 1-2 hari"};
    private static final double[] ONGKIR = {10000, 11000, 9000};
    private static final String[] METODE = {"Transfer bank", "QRIS", "E-wallet"};

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_scroll);
        LinearLayout box = findViewById(R.id.box);
        DbHelper db = DbHelper.get(this);
        String uid = Session.userId(this);
        List<Models.CartLine> lines = db.cartLines(uid);
        if (lines.isEmpty()) {
            Toast.makeText(this, "Keranjang kosong", Toast.LENGTH_SHORT).show();
            finish();
            return;
        }
        Ui.title(this, box, "Checkout");
        Ui.note(this, box, "Periksa pesananmu");
        LinearLayout ring = Ui.card(this, box);
        double sub = 0;
        for (Models.CartLine l : lines) {
            Ui.row(this, ring, l.nama + " x" + l.jumlah, Fmt.rp(l.subtotal()));
            sub += l.subtotal();
        }
        final double subtotal = sub;

        Ui.section(this, box, "Alamat pengiriman");
        String[] u = db.user(uid);
        EditText nama = Ui.edit(this, box, "Nama penerima", InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_FLAG_CAP_WORDS);
        nama.setText(u[0]);
        EditText telp = Ui.edit(this, box, "Nomor telepon", InputType.TYPE_CLASS_PHONE);
        telp.setText(u[2]);
        EditText alamat = Ui.edit(this, box, "Alamat lengkap", InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_FLAG_MULTI_LINE);
        EditText kota = Ui.edit(this, box, "Kota", InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_FLAG_CAP_WORDS);

        TextView tvTotal = Ui.text(this, "", 18, true, R.color.teal);
        tvTotal.setText("Total bayar: " + Fmt.rp(subtotal + ONGKIR[0]));
        Ui.section(this, box, "Pengiriman");
        String[] tarif = new String[ONGKIR.length];
        for (int i = 0; i < ONGKIR.length; i++) tarif[i] = Fmt.rp(ONGKIR[i]);
        Ui.Options eks = Ui.options(this, box, EKSPEDISI, tarif, 0, i -> tvTotal.setText("Total bayar: " + Fmt.rp(subtotal + ONGKIR[i])));
        Ui.section(this, box, "Pembayaran");
        Ui.Options met = Ui.options(this, box, METODE, null, 0, i -> { });
        box.addView(tvTotal);

        Ui.button(this, box, "Buat Pesanan", null, v -> {
            String n = nama.getText().toString().trim();
            String t = telp.getText().toString().trim();
            String a = alamat.getText().toString().trim();
            String k = kota.getText().toString().trim();
            if (n.isEmpty() || t.isEmpty() || a.isEmpty() || k.isEmpty()) {
                Toast.makeText(this, "Lengkapi data alamat pengiriman", Toast.LENGTH_SHORT).show();
                return;
            }
            int r = db.checkout(uid, n, t, a, k, EKSPEDISI[eks.selected], ONGKIR[eks.selected], METODE[met.selected]);
            if (r == -2) {
                Toast.makeText(this, "Stok tidak mencukupi, periksa kembali keranjang", Toast.LENGTH_LONG).show();
                return;
            }
            if (r == -3) return;
            if (r < 0) {
                Toast.makeText(this, "Keranjang kosong", Toast.LENGTH_SHORT).show();
                return;
            }
            Toast.makeText(this, "Pesanan dibuat", Toast.LENGTH_SHORT).show();
            Intent i = new Intent(this, OrderDetailActivity.class);
            i.putExtra("id", r);
            startActivity(i);
            finish();
        });
    }
}
