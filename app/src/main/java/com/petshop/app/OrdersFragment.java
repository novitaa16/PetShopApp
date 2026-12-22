package com.petshop.app;

import android.content.Context;
import android.content.Intent;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.LinearLayout;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;

public class OrdersFragment extends Fragment {
    private static final String[] STATUS = {"Semua", "Menunggu bayar", "Dikemas", "Dikirim", "Selesai", "Dibatalkan"};
    private LinearLayout listBox;
    private int selected = 0;
    private boolean admin;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        Context c = requireContext();
        admin = Session.isAdmin(c);
        View v = inflater.inflate(R.layout.fragment_page, container, false);
        LinearLayout box = v.findViewById(R.id.box);
        Ui.title(c, box, admin ? "Kelola Pesanan" : "Pesanan Saya");
        Ui.note(c, box, admin ? "Verifikasi, kemas, dan kirim" : "Lacak dan lihat riwayat belanja");
        Ui.chips(c, box, STATUS, selected, idx -> {
            selected = idx;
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
        String uid = admin ? null : Session.userId(c);
        java.util.List<Models.Order> list = DbHelper.get(c).orders(uid, selected == 0 ? null : STATUS[selected]);
        if (list.isEmpty()) {
            Ui.note(c, listBox, "Belum ada pesanan");
            return;
        }
        for (Models.Order o : list) {
            Ui.orderCard(c, listBox, o, admin, x -> {
                Intent i = new Intent(c, OrderDetailActivity.class);
                i.putExtra("id", o.id);
                startActivity(i);
            });
        }
    }
}
