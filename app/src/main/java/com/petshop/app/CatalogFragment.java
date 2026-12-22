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
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;

import java.util.ArrayList;
import java.util.List;

public class CatalogFragment extends Fragment {
    public static CatalogFragment of(int cat) {
        CatalogFragment f = new CatalogFragment();
        Bundle b = new Bundle();
        b.putInt("cat", cat);
        f.setArguments(b);
        return f;
    }

    private LinearLayout listBox;
    private List<Models.Category> cats = new ArrayList<>();
    private int catId = 0;
    private String query = "";

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        View v = inflater.inflate(R.layout.fragment_page, container, false);
        LinearLayout box = v.findViewById(R.id.box);
        Context c = requireContext();
        cats = DbHelper.get(c).categories();
        catId = getArguments() == null ? 0 : getArguments().getInt("cat", 0);
        Ui.title(c, box, "Katalog Produk");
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
        int sel = 0;
        for (int i = 0; i < cats.size(); i++) {
            labels[i + 1] = cats.get(i).nama;
            if (cats.get(i).id == catId) sel = i + 1;
        }
        Ui.chips(c, box, labels, sel, idx -> {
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
        if (list.isEmpty()) {
            Ui.note(c, listBox, "Produk tidak ditemukan");
            return;
        }
        List<View> cards = new ArrayList<>();
        for (Models.Product p : list) {
            cards.add(Ui.productCard(c, p, x -> {
                Intent i = new Intent(c, ProductDetailActivity.class);
                i.putExtra("id", p.id);
                startActivity(i);
            }, x -> {
                DbHelper.get(c).addToCart(Session.userId(c), p.id, 1);
                Toast.makeText(c, "Ditambahkan ke keranjang", Toast.LENGTH_SHORT).show();
            }));
        }
        Ui.grid(c, listBox, cards);
    }
}
