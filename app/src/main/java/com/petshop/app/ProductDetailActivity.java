package com.petshop.app;

import android.content.Intent;
import android.os.Bundle;
import android.view.Gravity;
import android.view.ViewGroup;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.google.android.material.button.MaterialButton;

import java.util.List;
import java.util.Locale;

public class ProductDetailActivity extends AppCompatActivity {
    private LinearLayout box;
    private MaterialButton btnAdd;
    private MaterialButton btnBuy;
    private int productId;
    private int qty = 1;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_detail);
        box = findViewById(R.id.box);
        btnAdd = findViewById(R.id.btnAdd);
        btnBuy = findViewById(R.id.btnBuy);
        productId = getIntent().getIntExtra("id", 0);
    }

    @Override
    protected void onResume() {
        super.onResume();
        render();
    }

    private void render() {
        box.removeAllViews();
        DbHelper db = DbHelper.get(this);
        Models.Product p = db.product(productId);
        if (p == null) {
            finish();
            return;
        }
        TextView emoji = Ui.text(this, Fmt.emoji(p.kategori), 72, false, R.color.ink);
        emoji.setGravity(Gravity.CENTER);
        emoji.setBackgroundResource(R.drawable.bg_emoji);
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, Ui.dp(this, 200));
        lp.setMargins(0, 0, 0, Ui.dp(this, 14));
        box.addView(emoji, lp);
        Ui.title(this, box, p.nama);

        LinearLayout priceRow = new LinearLayout(this);
        priceRow.setOrientation(LinearLayout.HORIZONTAL);
        priceRow.setGravity(Gravity.CENTER_VERTICAL);
        priceRow.addView(Ui.text(this, Fmt.rp(p.harga), 22, true, R.color.teal), new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
        TextView tag = new TextView(this);
        tag.setTextSize(12);
        tag.setTypeface(null, android.graphics.Typeface.BOLD);
        tag.setPadding(Ui.dp(this, 8), Ui.dp(this, 4), Ui.dp(this, 8), Ui.dp(this, 4));
        if (p.stok <= 0) {
            tag.setText("Habis");
            tag.setBackgroundResource(R.drawable.bg_low);
            tag.setTextColor(android.graphics.Color.parseColor("#B3261E"));
        } else {
            tag.setText("Stok " + p.stok);
            tag.setBackgroundResource(p.stok <= 5 ? R.drawable.bg_low : R.drawable.bg_ok);
            tag.setTextColor(android.graphics.Color.parseColor(p.stok <= 5 ? "#B3261E" : "#4A2FA0"));
        }
        priceRow.addView(tag);
        box.addView(priceRow);

        List<Models.Review> rv = db.reviews(productId);
        TextView rating;
        if (rv.isEmpty()) {
            rating = Ui.text(this, p.kategori + " · Belum ada ulasan", 13, false, R.color.gray);
        } else {
            double sum = 0;
            for (Models.Review r : rv) sum += r.rating;
            rating = Ui.text(this, "★ " + String.format(Locale.US, "%.1f", sum / rv.size()) + " · " + rv.size() + " ulasan · " + p.kategori, 13, false, R.color.gray);
        }
        LinearLayout.LayoutParams rp = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        rp.setMargins(0, Ui.dp(this, 6), 0, Ui.dp(this, 6));
        box.addView(rating, rp);

        LinearLayout desc = Ui.card(this, box);
        desc.addView(Ui.text(this, p.deskripsi, 14, false, R.color.ink));

        boolean ada = p.stok > 0;
        btnAdd.setEnabled(ada);
        btnBuy.setEnabled(ada);
        if (qty > p.stok) qty = Math.max(1, p.stok);
        if (ada) {
            Ui.section(this, box, "Jumlah");
            Ui.stepper(this, box, qty, 1, Math.min(p.stok, 99), q -> qty = q);
        }
        btnAdd.setOnClickListener(v -> {
            db.addToCart(Session.userId(this), productId, qty);
            Toast.makeText(this, "Ditambahkan ke keranjang", Toast.LENGTH_SHORT).show();
        });
        btnBuy.setOnClickListener(v -> {
            db.addToCart(Session.userId(this), productId, qty);
            startActivity(new Intent(this, CheckoutActivity.class));
        });

        Ui.section(this, box, "Ulasan pelanggan");
        if (rv.isEmpty()) Ui.note(this, box, "Belum ada ulasan. Ulasan bisa ditulis setelah pesanan selesai.");
        for (Models.Review r : rv) {
            LinearLayout c = Ui.card(this, box);
            Ui.row(this, c, r.user + " · " + r.tanggal, "★ " + r.rating);
            if (r.komentar != null && !r.komentar.isEmpty()) Ui.note(this, c, r.komentar);
        }
    }
}
