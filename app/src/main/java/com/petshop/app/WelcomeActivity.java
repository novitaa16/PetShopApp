package com.petshop.app;

import android.content.Intent;
import android.os.Bundle;
import android.view.Gravity;
import android.view.ViewGroup;
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.ContextCompat;

public class WelcomeActivity extends AppCompatActivity {
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        if (Session.userId(this) != null) {
            startActivity(new Intent(this, MainActivity.class));
            finish();
            return;
        }
        setContentView(R.layout.activity_welcome);
        LinearLayout points = findViewById(R.id.points);
        String[] teks = {"Makanan, vitamin, kandang, dan mainan lengkap", "Keranjang dan checkout yang mudah", "Bayar lewat transfer, QRIS, atau e-wallet"};
        for (int i = 0; i < teks.length; i++) {
            LinearLayout row = new LinearLayout(this);
            row.setOrientation(LinearLayout.HORIZONTAL);
            row.setGravity(Gravity.CENTER_VERTICAL);
            TextView n = Ui.text(this, String.valueOf(i + 1), 16, true, R.color.teal_dark);
            n.setGravity(Gravity.CENTER);
            n.setBackgroundResource(R.drawable.bg_ok);
            LinearLayout.LayoutParams np = new LinearLayout.LayoutParams(Ui.dp(this, 36), Ui.dp(this, 36));
            row.addView(n, np);
            TextView t = Ui.text(this, teks[i], 15, false, R.color.ink);
            LinearLayout.LayoutParams tp = new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f);
            tp.setMargins(Ui.dp(this, 12), 0, 0, 0);
            row.addView(t, tp);
            LinearLayout.LayoutParams rp = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
            rp.setMargins(0, 0, 0, Ui.dp(this, 14));
            points.addView(row, rp);
        }
        findViewById(R.id.btnStart).setOnClickListener(v -> startActivity(new Intent(this, RegisterActivity.class)));
        findViewById(R.id.tvServer).setOnClickListener(v -> Ui.serverDialog(this));
        findViewById(R.id.btnHave).setOnClickListener(v -> startActivity(new Intent(this, LoginActivity.class)));
    }
}
