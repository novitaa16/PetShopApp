package com.petshop.app;

import android.os.Bundle;
import android.text.InputType;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.Spinner;
import android.widget.Toast;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;

import java.util.List;

public class ProductFormActivity extends AppCompatActivity {
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_scroll);
        LinearLayout box = findViewById(R.id.box);
        DbHelper db = DbHelper.get(this);
        int id = getIntent().getIntExtra("id", 0);
        Models.Product old = id == 0 ? null : db.product(id);
        Ui.title(this, box, old == null ? "Tambah Produk" : "Ubah Produk");

        Ui.label(this, box, "Nama produk");
        EditText nama = Ui.edit(this, box, "Nama produk", InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_FLAG_CAP_WORDS);
        Ui.label(this, box, "Deskripsi");
        EditText desk = Ui.edit(this, box, "Deskripsi", InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_FLAG_MULTI_LINE);
        Ui.label(this, box, "Harga (Rp)");
        EditText harga = Ui.edit(this, box, "Harga (Rp)", InputType.TYPE_CLASS_NUMBER | InputType.TYPE_NUMBER_FLAG_DECIMAL);
        Ui.label(this, box, "Stok");
        EditText stok = Ui.edit(this, box, "Stok", InputType.TYPE_CLASS_NUMBER);
        Ui.label(this, box, "Kategori");
        List<Models.Category> cats = db.categories();
        Spinner sp = Ui.spinner(this, box, cats.toArray());
        if (old != null) {
            nama.setText(old.nama);
            desk.setText(old.deskripsi);
            harga.setText(String.valueOf((long) old.harga));
            stok.setText(String.valueOf(old.stok));
            for (int i = 0; i < cats.size(); i++) if (cats.get(i).id == old.categoryId) sp.setSelection(i);
        }

        Ui.button(this, box, "Simpan produk", null, v -> {
            String n = nama.getText().toString().trim();
            if (n.isEmpty() || harga.getText().toString().trim().isEmpty() || stok.getText().toString().trim().isEmpty()) {
                Toast.makeText(this, "Nama, harga, dan stok wajib diisi", Toast.LENGTH_SHORT).show();
                return;
            }
            double h;
            int s;
            try {
                h = Double.parseDouble(harga.getText().toString().trim());
                s = Integer.parseInt(stok.getText().toString().trim());
            } catch (NumberFormatException e) {
                Toast.makeText(this, "Harga atau stok tidak valid", Toast.LENGTH_SHORT).show();
                return;
            }
            if (h <= 0 || s < 0) {
                Toast.makeText(this, "Harga harus lebih dari 0 dan stok tidak boleh negatif", Toast.LENGTH_SHORT).show();
                return;
            }
            Models.Product p = old == null ? new Models.Product() : old;
            p.nama = n;
            p.deskripsi = desk.getText().toString().trim();
            p.harga = h;
            p.stok = s;
            p.categoryId = cats.get(sp.getSelectedItemPosition()).id;
            db.saveProduct(p);
            Toast.makeText(this, "Produk disimpan", Toast.LENGTH_SHORT).show();
            finish();
        });

        if (old != null) {
            Ui.button(this, box, "Hapus produk", "#B3261E", v -> new AlertDialog.Builder(this)
                    .setMessage("Hapus produk " + old.nama + "?")
                    .setPositiveButton("Hapus", (d, w) -> {
                        if (db.deleteProduct(old.id)) {
                            Toast.makeText(this, "Produk dihapus", Toast.LENGTH_SHORT).show();
                            finish();
                        } else {
                            Toast.makeText(this, "Produk sudah dipakai pada pesanan. Ubah stok menjadi 0 sebagai gantinya.", Toast.LENGTH_LONG).show();
                        }
                    })
                    .setNegativeButton("Batal", null).show());
        }
    }
}
