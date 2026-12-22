package com.petshop.app;

import android.os.Bundle;
import android.text.InputType;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

public class RegisterActivity extends AppCompatActivity {
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_scroll);
        LinearLayout box = findViewById(R.id.box);
        Ui.title(this, box, "Daftar Akun Pelanggan");
        Ui.note(this, box, "Isi data diri untuk mulai berbelanja.");
        EditText nama = Ui.edit(this, box, "Nama lengkap", InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_FLAG_CAP_WORDS);
        EditText email = Ui.edit(this, box, "Email", InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_VARIATION_EMAIL_ADDRESS);
        EditText telp = Ui.edit(this, box, "Nomor telepon", InputType.TYPE_CLASS_PHONE);
        EditText pass = Ui.edit(this, box, "Kata sandi (minimal 6 karakter)", InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_VARIATION_PASSWORD);
        Ui.button(this, box, "Daftar", null, v -> {
            String n = nama.getText().toString().trim();
            String e = email.getText().toString().trim();
            String t = telp.getText().toString().trim();
            String p = pass.getText().toString();
            if (n.isEmpty() || e.isEmpty() || t.isEmpty() || p.isEmpty()) {
                Toast.makeText(this, "Semua kolom wajib diisi", Toast.LENGTH_SHORT).show();
                return;
            }
            if (!android.util.Patterns.EMAIL_ADDRESS.matcher(e).matches()) {
                Toast.makeText(this, "Format email tidak valid", Toast.LENGTH_SHORT).show();
                return;
            }
            if (p.length() < 6) {
                Toast.makeText(this, "Kata sandi minimal 6 karakter", Toast.LENGTH_SHORT).show();
                return;
            }
            String err = DbHelper.get(this).register(n, e, t, p);
            if (err != null) {
                Toast.makeText(this, err, Toast.LENGTH_SHORT).show();
                return;
            }
            Toast.makeText(this, "Pendaftaran berhasil, silakan masuk", Toast.LENGTH_LONG).show();
            startActivity(new android.content.Intent(this, LoginActivity.class));
            finish();
        });
    }
}
