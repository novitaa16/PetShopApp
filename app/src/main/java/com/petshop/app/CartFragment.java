package com.petshop.app;

import android.content.Context;
import android.content.Intent;
import android.os.Bundle;
import android.view.Gravity;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;

import com.google.android.material.button.MaterialButton;

import java.util.List;

public class CartFragment extends Fragment {
    private LinearLayout box;
    private MaterialButton btn;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        View v = inflater.inflate(R.layout.fragment_page, container, false);
        box = v.findViewById(R.id.box);
        btn = v.findViewById(R.id.btnBottom);
        btn.setText("Lanjut ke Checkout");
        btn.setOnClickListener(b -> startActivity(new Intent(requireContext(), CheckoutActivity.class)));
        return v;
    }

    @Override
    public void onResume() {
        super.onResume();
        build();
    }

    private void build() {
        Context c = requireContext();
        DbHelper db = DbHelper.get(c);
        box.removeAllViews();
        List<Models.CartLine> lines = db.cartLines(Session.userId(c));
        Ui.title(c, box, "Keranjang");
        if (lines.isEmpty()) {
            Ui.note(c, box, "Keranjang masih kosong. Pilih produk dari katalog.");
            btn.setVisibility(View.GONE);
            return;
        }
        btn.setVisibility(View.VISIBLE);
        Ui.note(c, box, lines.size() + " produk");
        double total = 0;
        for (Models.CartLine l : lines) {
            total += l.subtotal();
            LinearLayout card = Ui.card(c, box);
            card.setOrientation(LinearLayout.HORIZONTAL);
            card.setGravity(Gravity.CENTER_VERTICAL);
            TextView thumb = Ui.text(c, Fmt.emoji(l.kategori), 26, false, R.color.ink);
            thumb.setGravity(Gravity.CENTER);
            thumb.setBackgroundResource(R.drawable.bg_emoji);
            card.addView(thumb, new LinearLayout.LayoutParams(Ui.dp(c, 60), Ui.dp(c, 60)));
            LinearLayout info = new LinearLayout(c);
            info.setOrientation(LinearLayout.VERTICAL);
            LinearLayout.LayoutParams ip = new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f);
            ip.setMargins(Ui.dp(c, 12), 0, 0, 0);
            card.addView(info, ip);
            info.addView(Ui.text(c, l.nama, 14, true, R.color.ink));
            info.addView(Ui.text(c, Fmt.rp(l.harga), 14, true, R.color.teal));
            Ui.stepper(c, info, l.jumlah, 0, l.stok, q -> {
                db.setQty(l.cartId, q);
                build();
            });
        }
        Ui.section(c, box, "Ringkasan");
        LinearLayout sum = Ui.card(c, box);
        Ui.row(c, sum, "Subtotal", Fmt.rp(total));
        Ui.row(c, sum, "Ongkir", "dihitung saat checkout");
        Ui.row(c, sum, "Total sementara", Fmt.rp(total));
    }
}
