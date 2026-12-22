package com.petshop.app;

import android.content.Context;
import android.content.Intent;
import android.os.Bundle;
import android.text.Editable;
import android.text.InputType;
import android.text.TextWatcher;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;

import com.google.android.material.button.MaterialButton;

import java.util.ArrayList;
import java.util.List;

public class AdminProductsFragment extends Fragment {
    private LinearLayout listBox;
    private TextView tvCount;
    private List<Models.Category> cats = new ArrayList<>();
    private int catId = 0;
    private String query = "";

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        Context c = requireContext();
        View v = inflater.inflate(R.layout.fragment_page, container, false);
        LinearLayout box = v.findViewById(R.id.box);
        MaterialButton btn = v.findViewById(R.id.btnBottom);
        btn.setVisibility(View.VISIBLE);
        btn.setText("+ Tambah Produk");
        btn.setOnClickListener(b -> startActivity(new Intent(c, ProductFormActivity.class)));
        cats = DbHelper.get(c).categories();
        Ui.title(c, box, "Kelola Produk");
        tvCount = Ui.note(c, box, "");
        EditText et = Ui.edit(c, box, "Cari produk…", InputType.TYPE_CLASS_TEXT);
        et.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) { }

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) { }

            @Override
            public void afterTextChanged(Editable s) {
                query = s.toString();
                reload();
            }
        });
        String[] labels = new String[cats.size() + 1];
        labels[0] = "Semua";
        for (int i = 0; i < cats.size(); i++) labels[i + 1] = cats.get(i).nama;
        Ui.chips(c, box, labels, 0, idx -> {
            catId = idx == 0 ? 0 : cats.get(idx - 1).id;
            reload();
        });
        listBox = new LinearLayout(c);
        listBox.setOrientation(LinearLayout.VERTICAL);
        box.addView(listBox);
        return v;
    }

    @Override
    public void onResume() {
        super.onResume();
        reload();
    }

    private void reload() {
        if (listBox == null) return;
        Context c = requireContext();
        listBox.removeAllViews();
        List<Models.Product> list = DbHelper.get(c).products(query, catId);
        tvCount.setText(list.size() + " produk");
        if (list.isEmpty()) {
            Ui.note(c, listBox, "Produk tidak ditemukan");
            return;
        }
        for (Models.Product p : list) {
            View row = LayoutInflater.from(c).inflate(R.layout.item_product, listBox, false);
            Ui.bindProduct(row, p);
            row.setOnClickListener(x -> {
                Intent i = new Intent(c, ProductFormActivity.class);
                i.putExtra("id", p.id);
                startActivity(i);
            });
            listBox.addView(row);
        }
    }
}
