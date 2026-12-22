package com.petshop.app;

import android.content.Context;
import android.content.Intent;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.core.content.ContextCompat;
import androidx.fragment.app.Fragment;

import com.google.android.material.button.MaterialButton;

import java.util.ArrayList;
import java.util.List;

public class HomeFragment extends Fragment {
    private LinearLayout box;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        View v = inflater.inflate(R.layout.fragment_page, container, false);
        box = v.findViewById(R.id.box);
        return v;
    }

    @Override
    public void onResume() {
        super.onResume();
        build();
    }

    private void openCatalog(int cat) {
        Intent i = new Intent(requireContext(), CatalogActivity.class);
        i.putExtra("cat", cat);
        startActivity(i);
    }

    private void build() {
        Context c = requireContext();
        DbHelper db = DbHelper.get(c);
        box.removeAllViews();
        box.addView(Ui.text(c, "Selamat datang", 14, false, R.color.gray));
        Ui.title(c, box, "Halo, " + Session.nama(c));

        LinearLayout search = Ui.card(c, box);
        search.addView(Ui.text(c, "Cari makanan, vitamin, mainan…", 14, false, R.color.gray));
        search.setOnClickListener(x -> openCatalog(0));

        List<Models.Category> cats = db.categories();
        for (int i = 0; i < cats.size(); i += 3) {
            LinearLayout row = Ui.hrow(c, box);
            for (int k = i; k < Math.min(i + 3, cats.size()); k++) {
                Models.Category cat = cats.get(k);
                Ui.catTile(c, row, cat.nama, x -> openCatalog(cat.id));
            }
        }

        LinearLayout banner = Ui.banner(c, box);
        banner.addView(Ui.text(c, "Promo minggu ini", 13, false, R.color.white));
        TextView promo = Ui.text(c, "Diskon 20% Makanan Kucing", 22, true, R.color.white);
        LinearLayout.LayoutParams pp = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        pp.setMargins(0, Ui.dp(c, 6), 0, Ui.dp(c, 12));
        banner.addView(promo, pp);
        MaterialButton go = new MaterialButton(c);
        go.setText("Belanja Sekarang");
        go.setAllCaps(false);
        go.setTextColor(ContextCompat.getColor(c, R.color.ink));
        go.setBackgroundTintList(android.content.res.ColorStateList.valueOf(android.graphics.Color.parseColor("#F28C38")));
        go.setOnClickListener(x -> openCatalog(1));
        banner.addView(go, new LinearLayout.LayoutParams(ViewGroup.LayoutParams.WRAP_CONTENT, Ui.dp(c, 48)));

        Ui.section(c, box, "Produk Terlaris");
        List<View> cards = new ArrayList<>();
        for (Models.Product p : db.topProducts(4)) {
            cards.add(Ui.productCard(c, p, x -> {
                Intent i = new Intent(c, ProductDetailActivity.class);
                i.putExtra("id", p.id);
                startActivity(i);
            }, null));
        }
        Ui.grid(c, box, cards);
    }
}
