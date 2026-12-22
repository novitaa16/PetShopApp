package com.petshop.app;

import android.content.Intent;
import android.graphics.Color;
import android.os.Bundle;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

public class LoginActivity extends AppCompatActivity {
    private boolean asAdmin = false;
    private TextView tvPel;
    private TextView tvAdm;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        if (Session.userId(this) != null) {
            goMain();
            return;
        }
        setContentView(R.layout.activity_login);
        tvPel = findViewById(R.id.tvRolePel);
        tvAdm = findViewById(R.id.tvRoleAdm);
        styleRole();
        tvPel.setOnClickListener(v -> {
            asAdmin = false;
            styleRole();
        });
        tvAdm.setOnClickListener(v -> {
            asAdmin = true;
            styleRole();
        });
        EditText etEmail = findViewById(R.id.etEmail);
        EditText etPass = findViewById(R.id.etPass);
        findViewById(R.id.btnLogin).setOnClickListener(v -> {
            String email = etEmail.getText().toString().trim();
            String pass = etPass.getText().toString();
            if (email.isEmpty() || pass.isEmpty()) {
                Toast.makeText(this, "Email dan kata sandi wajib diisi", Toast.LENGTH_SHORT).show();
                return;
            }
            String[] u = DbHelper.get(this).login(email, pass);
            if (u == null) {
                Toast.makeText(this, "Email atau kata sandi salah", Toast.LENGTH_SHORT).show();
                return;
            }
            boolean akunAdmin = "admin".equals(u[2]);
            if (asAdmin != akunAdmin) {
                Toast.makeText(this, akunAdmin ? "Ini akun Admin, pilih tab Admin" : "Ini akun Pelanggan, pilih tab Pelanggan", Toast.LENGTH_LONG).show();
                return;
            }
            Session.save(this, u[0], u[1], u[2]);
            goMain();
        });
        findViewById(R.id.tvServer).setOnClickListener(v -> Ui.serverDialog(this));
        findViewById(R.id.tvRegister).setOnClickListener(v -> startActivity(new Intent(this, RegisterActivity.class)));
    }

    private void styleRole() {
        tvPel.setBackgroundResource(asAdmin ? R.drawable.bg_chip : R.drawable.bg_chip_sel);
        tvPel.setTextColor(asAdmin ? Color.parseColor("#2B2140") : Color.WHITE);
        tvAdm.setBackgroundResource(asAdmin ? R.drawable.bg_chip_sel : R.drawable.bg_chip);
        tvAdm.setTextColor(asAdmin ? Color.WHITE : Color.parseColor("#2B2140"));
    }

    private void goMain() {
        startActivity(new Intent(this, MainActivity.class).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK));
        finish();
    }
}
