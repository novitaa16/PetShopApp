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

import java.util.List;

/** Halaman informasi: profil pelanggan, dashboard admin, dan laporan penjualan. */
public class InfoFragment extends Fragment {
    public static InfoFragment of(String mode) {
        InfoFragment f = new InfoFragment();
        Bundle b = new Bundle();
        b.putString("mode", mode);
        f.setArguments(b);
        return f;
    }

    private LinearLayout box;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        View v = inflater.inflate(R.layout.fragment_info, container, false);
        box = v.findViewById(R.id.box);
        return v;
    }

    @Override
    public void onResume() {
        super.onResume();
        box.removeAllViews();
        String mode = getArguments() == null ? "profile" : getArguments().getString("mode", "profile");
        if ("dashboard".equals(mode)) dashboard();
        else if ("report".equals(mode)) report();
        else profile();
    }

    private void logoutButton(Context c) {
        Ui.button(c, box, "Keluar", "#B3261E", v -> {
            Session.clear(c);
            Intent i = new Intent(c, WelcomeActivity.class);
            i.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
            startActivity(i);
        });
    }

    private void profile() {
        Context c = requireContext();
        DbHelper db = DbHelper.get(c);
        String uid = Session.userId(c);
        String[] u = db.user(uid);
        Ui.title(c, box, "Profil");
        LinearLayout card = Ui.card(c, box);
        Ui.row(c, card, "Nama", u[0]);
        Ui.row(c, card, "Email", u[1]);
        Ui.row(c, card, "Telepon", u[2]);
        Ui.section(c, box, "Aktivitas");
        LinearLayout act = Ui.card(c, box);
        Ui.row(c, act, "Jumlah pesanan", String.valueOf(db.jumlahPesanan(uid)));
        Ui.row(c, act, "Total belanja", Fmt.rp(db.totalBelanja(uid)));
        Ui.section(c, box, "Tentang Aplikasi");
        LinearLayout about = Ui.card(c, box);
        Ui.row(c, about, "Aplikasi", "PetShop Online");
        Ui.row(c, about, "Versi", "1.0");
        logoutButton(c);
    }

    private void dashboard() {
        Context c = requireContext();
        DbHelper db = DbHelper.get(c);
        box.addView(Ui.text(c, "Halo, " + Session.nama(c), 14, false, R.color.gray));
        Ui.title(c, box, "PetShop Ceria");
        LinearLayout banner = Ui.banner(c, box);
        banner.addView(Ui.text(c, "Penjualan hari ini", 13, false, R.color.white));
        banner.addView(Ui.text(c, Fmt.rp(db.penjualanHariIni()), 28, true, R.color.white));
        banner.addView(Ui.text(c, "dari " + db.countPesananHariIni() + " pesanan", 13, false, R.color.white));
        LinearLayout stats = Ui.hrow(c, box);
        Ui.stat(c, stats, "Pesanan baru", String.valueOf(db.countStatus("Menunggu bayar")), R.color.ink);
        Ui.stat(c, stats, "Stok menipis", String.valueOf(db.countStokMenipis()), R.color.orange);
        Ui.section(c, box, "Perlu diproses");
        int shown = 0;
        for (Models.Order o : db.orders(null, null)) {
            boolean perlu = ("Menunggu bayar".equals(o.status) && "Menunggu verifikasi".equals(o.statusBayar)) || "Dikemas".equals(o.status);
            if (!perlu || shown >= 5) continue;
            shown++;
            Ui.orderCard(c, box, o, true, v -> {
                Intent i = new Intent(c, OrderDetailActivity.class);
                i.putExtra("id", o.id);
                startActivity(i);
            });
        }
        if (shown == 0) Ui.note(c, box, "Tidak ada pesanan yang perlu diproses.");
        logoutButton(c);
    }

    private void report() {
        Context c = requireContext();
        DbHelper db = DbHelper.get(c);
        Ui.title(c, box, "Laporan Penjualan");
        Ui.note(c, box, "Dihitung dari pesanan yang sudah dibayar (Dikemas, Dikirim, Selesai).");
        LinearLayout stats = Ui.hrow(c, box);
        Ui.stat(c, stats, "Penjualan", Fmt.rp(db.totalPenjualan()), R.color.teal);
        Ui.stat(c, stats, "Pesanan", String.valueOf(db.jumlahPesananValid()), R.color.ink);
        LinearLayout chart = Ui.card(c, box);
        chart.addView(Ui.text(c, "Penjualan 5 bulan terakhir (juta Rp)", 14, true, R.color.ink));
        Ui.bars(c, chart, db.penjualanBulanan());
        Ui.section(c, box, "Produk terlaris");
        List<String[]> top = db.produkTerlaris();
        if (top.isEmpty()) {
            Ui.note(c, box, "Belum ada penjualan.");
        } else {
            LinearLayout t = Ui.card(c, box);
            for (String[] r : top) Ui.row(c, t, r[0], r[1]);
        }
        Ui.button(c, box, "Ekspor laporan (CSV)", null, v -> {
            StringBuilder sb = new StringBuilder("No Pesanan,Tanggal,Pelanggan,Status,Total\n");
            for (Models.Order o : db.orders(null, null)) {
                sb.append(Fmt.inv(o.id)).append(',').append(o.tanggal).append(',')
                        .append(o.pelanggan.replace(",", " ")).append(',').append(o.status).append(',')
                        .append(Math.round(o.total)).append('\n');
            }
            Intent send = new Intent(Intent.ACTION_SEND);
            send.setType("text/plain");
            send.putExtra(Intent.EXTRA_SUBJECT, "Laporan Penjualan PetShop");
            send.putExtra(Intent.EXTRA_TEXT, sb.toString());
            startActivity(Intent.createChooser(send, "Bagikan laporan"));
        });
    }
}
