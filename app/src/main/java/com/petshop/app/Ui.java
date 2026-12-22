package com.petshop.app;

import android.content.Context;
import android.content.res.ColorStateList;
import android.graphics.Color;
import android.graphics.Typeface;
import android.text.TextUtils;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ArrayAdapter;
import android.widget.EditText;
import android.widget.FrameLayout;
import android.widget.HorizontalScrollView;
import android.widget.LinearLayout;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AlertDialog;
import androidx.core.content.ContextCompat;

import com.google.android.material.button.MaterialButton;

import java.util.List;
import java.util.Locale;

/** Kumpulan helper pembuat tampilan secara programatik. */
public final class Ui {
    private Ui() { }

    public interface OnText {
        void ok(String text);
    }

    public interface OnReview {
        void ok(int rating, String komentar);
    }

    public static int dp(Context c, int v) {
        return Math.round(v * c.getResources().getDisplayMetrics().density);
    }

    public static TextView text(Context c, String t, int sp, boolean bold, int colorRes) {
        TextView v = new TextView(c);
        v.setText(t);
        v.setTextSize(sp);
        v.setTextColor(ContextCompat.getColor(c, colorRes));
        if (bold) v.setTypeface(null, Typeface.BOLD);
        return v;
    }

    public static TextView title(Context c, LinearLayout parent, String t) {
        TextView v = text(c, t, 22, true, R.color.ink);
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        lp.setMargins(0, 0, 0, dp(c, 8));
        parent.addView(v, lp);
        return v;
    }

    public static TextView section(Context c, LinearLayout parent, String t) {
        TextView v = text(c, t, 16, true, R.color.ink);
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        lp.setMargins(0, dp(c, 12), 0, dp(c, 8));
        parent.addView(v, lp);
        return v;
    }

    public static TextView note(Context c, LinearLayout parent, String t) {
        TextView v = text(c, t, 14, false, R.color.gray);
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        lp.setMargins(0, 0, 0, dp(c, 8));
        parent.addView(v, lp);
        return v;
    }

    public static LinearLayout card(Context c, LinearLayout parent) {
        LinearLayout l = new LinearLayout(c);
        l.setOrientation(LinearLayout.VERTICAL);
        l.setBackgroundResource(R.drawable.bg_card);
        int p = dp(c, 14);
        l.setPadding(p, p, p, p);
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        lp.setMargins(0, 0, 0, dp(c, 10));
        parent.addView(l, lp);
        return l;
    }

    public static void row(Context c, LinearLayout parent, String left, String right) {
        LinearLayout h = new LinearLayout(c);
        h.setOrientation(LinearLayout.HORIZONTAL);
        h.setPadding(0, dp(c, 4), 0, dp(c, 4));
        TextView a = text(c, left, 14, false, R.color.gray);
        TextView b = text(c, right == null ? "" : right, 14, true, R.color.ink);
        b.setGravity(Gravity.END);
        h.addView(a, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
        h.addView(b, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
        parent.addView(h);
    }

    public static MaterialButton button(Context c, LinearLayout parent, String t, String hexColor, View.OnClickListener l) {
        MaterialButton b = new MaterialButton(c);
        b.setText(t);
        b.setAllCaps(false);
        b.setOnClickListener(l);
        if (hexColor != null) b.setBackgroundTintList(ColorStateList.valueOf(Color.parseColor(hexColor)));
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, dp(c, 56));
        lp.setMargins(0, dp(c, 10), 0, 0);
        parent.addView(b, lp);
        return b;
    }

    public static EditText edit(Context c, LinearLayout parent, String hint, int inputType) {
        EditText e = new EditText(c);
        e.setHint(hint);
        e.setInputType(inputType);
        e.setBackgroundResource(R.drawable.bg_card);
        e.setMinHeight(dp(c, 48));
        int p = dp(c, 12);
        e.setPadding(p, p, p, p);
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        lp.setMargins(0, dp(c, 4), 0, dp(c, 8));
        parent.addView(e, lp);
        return e;
    }

    public static Spinner spinner(Context c, LinearLayout parent, Object[] items) {
        Spinner s = new Spinner(c);
        s.setAdapter(new ArrayAdapter<>(c, android.R.layout.simple_spinner_dropdown_item, items));
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, dp(c, 48));
        lp.setMargins(0, dp(c, 4), 0, dp(c, 8));
        parent.addView(s, lp);
        return s;
    }

    public static void prompt(Context c, String title, String hint, OnText cb) {
        EditText et = new EditText(c);
        et.setHint(hint);
        FrameLayout fl = new FrameLayout(c);
        int p = dp(c, 20);
        fl.setPadding(p, dp(c, 8), p, 0);
        fl.addView(et);
        new AlertDialog.Builder(c).setTitle(title).setView(fl)
                .setPositiveButton("Simpan", (d, w) -> {
                    String t = et.getText().toString().trim();
                    if (!t.isEmpty()) cb.ok(t);
                })
                .setNegativeButton("Batal", null).show();
    }

    public static void reviewDialog(Context c, String title, OnReview cb) {
        LinearLayout box = new LinearLayout(c);
        box.setOrientation(LinearLayout.VERTICAL);
        int p = dp(c, 20);
        box.setPadding(p, dp(c, 8), p, 0);
        Spinner sp = spinner(c, box, new String[]{"5 - Sangat baik", "4 - Baik", "3 - Cukup", "2 - Kurang", "1 - Buruk"});
        EditText et = new EditText(c);
        et.setHint("Komentar (opsional)");
        box.addView(et);
        new AlertDialog.Builder(c).setTitle(title).setView(box)
                .setPositiveButton("Kirim", (d, w) -> cb.ok(5 - sp.getSelectedItemPosition(), et.getText().toString().trim()))
                .setNegativeButton("Batal", null).show();
    }

    public static void statusTag(TextView tv, String status) {
        int bg = R.drawable.bg_info;
        String fg = "#2A3E8C";
        if ("Menunggu bayar".equals(status)) {
            bg = R.drawable.bg_warn;
            fg = "#8A4B00";
        } else if ("Selesai".equals(status)) {
            bg = R.drawable.bg_ok;
            fg = "#4A2FA0";
        } else if ("Dibatalkan".equals(status)) {
            bg = R.drawable.bg_low;
            fg = "#B3261E";
        }
        tv.setBackgroundResource(bg);
        tv.setTextColor(Color.parseColor(fg));
        tv.setText(status);
    }

    public static void bindProduct(View row, Models.Product p) {
        ((TextView) row.findViewById(R.id.tvEmoji)).setText(Fmt.emoji(p.kategori));
        ((TextView) row.findViewById(R.id.tvName)).setText(p.nama);
        ((TextView) row.findViewById(R.id.tvKat)).setText(p.kategori);
        ((TextView) row.findViewById(R.id.tvPrice)).setText(Fmt.rp(p.harga));
        TextView st = row.findViewById(R.id.tvStok);
        if (p.stok <= 0) {
            st.setText("Habis");
            st.setBackgroundResource(R.drawable.bg_low);
            st.setTextColor(Color.parseColor("#B3261E"));
        } else if (p.stok <= 5) {
            st.setText("Sisa " + p.stok);
            st.setBackgroundResource(R.drawable.bg_low);
            st.setTextColor(Color.parseColor("#B3261E"));
        } else {
            st.setText("Stok " + p.stok);
            st.setBackgroundResource(R.drawable.bg_ok);
            st.setTextColor(Color.parseColor("#4A2FA0"));
        }
    }

    public interface IntCb {
        void pick(int i);
    }

    private static LinearLayout.LayoutParams lp(int w, int h) {
        return new LinearLayout.LayoutParams(w, h);
    }

    public static void label(Context c, LinearLayout parent, String t) {
        TextView v = text(c, t, 13, false, R.color.gray);
        LinearLayout.LayoutParams p = lp(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        p.setMargins(0, dp(c, 8), 0, 0);
        parent.addView(v, p);
    }

    public static LinearLayout hrow(Context c, LinearLayout parent) {
        LinearLayout h = new LinearLayout(c);
        h.setOrientation(LinearLayout.HORIZONTAL);
        LinearLayout.LayoutParams p = lp(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        p.setMargins(0, 0, 0, dp(c, 10));
        parent.addView(h, p);
        return h;
    }

    private static void styleChips(Context c, TextView[] tvs, int sel) {
        for (int i = 0; i < tvs.length; i++) {
            if (i == sel) {
                tvs[i].setBackgroundResource(R.drawable.bg_chip_sel);
                tvs[i].setTextColor(ContextCompat.getColor(c, R.color.white));
                tvs[i].setTypeface(null, Typeface.BOLD);
            } else {
                tvs[i].setBackgroundResource(R.drawable.bg_chip);
                tvs[i].setTextColor(ContextCompat.getColor(c, R.color.ink));
                tvs[i].setTypeface(null, Typeface.NORMAL);
            }
        }
    }

    public static void chips(Context c, LinearLayout parent, String[] labels, int selected, IntCb cb) {
        HorizontalScrollView hs = new HorizontalScrollView(c);
        hs.setHorizontalScrollBarEnabled(false);
        LinearLayout row = new LinearLayout(c);
        row.setOrientation(LinearLayout.HORIZONTAL);
        hs.addView(row);
        TextView[] tvs = new TextView[labels.length];
        for (int i = 0; i < labels.length; i++) {
            TextView t = new TextView(c);
            t.setText(labels[i]);
            t.setTextSize(13);
            t.setPadding(dp(c, 14), dp(c, 10), dp(c, 14), dp(c, 10));
            LinearLayout.LayoutParams p = lp(ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
            p.setMargins(0, 0, dp(c, 8), 0);
            tvs[i] = t;
            row.addView(t, p);
            final int idx = i;
            t.setOnClickListener(v -> {
                styleChips(c, tvs, idx);
                cb.pick(idx);
            });
        }
        styleChips(c, tvs, selected);
        LinearLayout.LayoutParams hp = lp(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        hp.setMargins(0, 0, 0, dp(c, 12));
        parent.addView(hs, hp);
    }

    private static LinearLayout.LayoutParams cell(Context c) {
        LinearLayout.LayoutParams p = lp(0, ViewGroup.LayoutParams.WRAP_CONTENT);
        p.weight = 1f;
        p.setMargins(dp(c, 4), 0, dp(c, 4), 0);
        return p;
    }

    public static void grid(Context c, LinearLayout parent, List<View> cards) {
        for (int i = 0; i < cards.size(); i += 2) {
            LinearLayout row = new LinearLayout(c);
            row.setOrientation(LinearLayout.HORIZONTAL);
            LinearLayout.LayoutParams rp = lp(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
            rp.setMargins(0, 0, 0, dp(c, 10));
            row.addView(cards.get(i), cell(c));
            if (i + 1 < cards.size()) row.addView(cards.get(i + 1), cell(c));
            else row.addView(new View(c), cell(c));
            parent.addView(row, rp);
        }
    }

    public static View productCard(Context c, Models.Product p, View.OnClickListener open, View.OnClickListener add) {
        LinearLayout l = new LinearLayout(c);
        l.setOrientation(LinearLayout.VERTICAL);
        l.setBackgroundResource(R.drawable.bg_card);
        int pad = dp(c, 12);
        l.setPadding(pad, pad, pad, pad);
        l.setOnClickListener(open);
        TextView e = text(c, Fmt.emoji(p.kategori), 32, false, R.color.ink);
        e.setGravity(Gravity.CENTER);
        e.setBackgroundResource(R.drawable.bg_emoji);
        l.addView(e, lp(ViewGroup.LayoutParams.MATCH_PARENT, dp(c, 76)));
        TextView n = text(c, p.nama, 13, true, R.color.ink);
        n.setMinLines(2);
        n.setMaxLines(2);
        n.setEllipsize(TextUtils.TruncateAt.END);
        LinearLayout.LayoutParams np = lp(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        np.setMargins(0, dp(c, 8), 0, dp(c, 2));
        l.addView(n, np);
        l.addView(text(c, Fmt.rp(p.harga), 14, true, R.color.teal));
        if (add != null) {
            MaterialButton b = new MaterialButton(c);
            b.setText(p.stok > 0 ? "+ Keranjang" : "Habis");
            b.setAllCaps(false);
            b.setTextSize(13);
            b.setInsetTop(0);
            b.setInsetBottom(0);
            b.setEnabled(p.stok > 0);
            b.setOnClickListener(add);
            LinearLayout.LayoutParams bp = lp(ViewGroup.LayoutParams.MATCH_PARENT, dp(c, 44));
            bp.setMargins(0, dp(c, 8), 0, 0);
            l.addView(b, bp);
        }
        return l;
    }

    public static void catTile(Context c, LinearLayout row, String name, View.OnClickListener l) {
        LinearLayout t = new LinearLayout(c);
        t.setOrientation(LinearLayout.VERTICAL);
        t.setGravity(Gravity.CENTER);
        t.setBackgroundResource(R.drawable.bg_card);
        t.setPadding(dp(c, 4), dp(c, 12), dp(c, 4), dp(c, 12));
        t.setOnClickListener(l);
        TextView e = text(c, Fmt.emoji(name), 24, false, R.color.ink);
        e.setGravity(Gravity.CENTER);
        TextView n = text(c, name, 12, true, R.color.ink);
        n.setGravity(Gravity.CENTER);
        t.addView(e);
        t.addView(n);
        row.addView(t, cell(c));
    }

    public static LinearLayout banner(Context c, LinearLayout parent) {
        LinearLayout l = new LinearLayout(c);
        l.setOrientation(LinearLayout.VERTICAL);
        l.setBackgroundResource(R.drawable.bg_banner);
        int p = dp(c, 20);
        l.setPadding(p, p, p, p);
        LinearLayout.LayoutParams bp = lp(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        bp.setMargins(0, 0, 0, dp(c, 12));
        parent.addView(l, bp);
        return l;
    }

    public static void stat(Context c, LinearLayout row, String label, String value, int colorRes) {
        LinearLayout l = new LinearLayout(c);
        l.setOrientation(LinearLayout.VERTICAL);
        l.setBackgroundResource(R.drawable.bg_card);
        int p = dp(c, 14);
        l.setPadding(p, p, p, p);
        l.addView(text(c, label, 13, false, R.color.gray));
        l.addView(text(c, value, 22, true, colorRes));
        row.addView(l, cell(c));
    }

    public static MaterialButton smallButton(Context c, String t, View.OnClickListener l) {
        MaterialButton b = new MaterialButton(c, null, com.google.android.material.R.attr.materialButtonOutlinedStyle);
        b.setText(t);
        b.setAllCaps(false);
        b.setTextSize(13);
        b.setOnClickListener(l);
        return b;
    }

    public static String orderAction(Models.Order o, boolean admin) {
        if (admin) {
            if ("Menunggu bayar".equals(o.status) && "Menunggu verifikasi".equals(o.statusBayar)) return "Verifikasi";
            if ("Dikemas".equals(o.status)) return "Input resi";
            if ("Dikirim".equals(o.status)) return "Lacak";
            return "Detail";
        }
        if ("Menunggu bayar".equals(o.status)) return "Bayar";
        if ("Dikirim".equals(o.status)) return "Lacak";
        if ("Selesai".equals(o.status)) return "Beri ulasan";
        return "Detail";
    }

    public static void orderCard(Context c, LinearLayout parent, Models.Order o, boolean admin, View.OnClickListener open) {
        LinearLayout card = card(c, parent);
        LinearLayout head = new LinearLayout(c);
        head.setOrientation(LinearLayout.HORIZONTAL);
        head.setGravity(Gravity.CENTER_VERTICAL);
        LinearLayout.LayoutParams hp = lp(0, ViewGroup.LayoutParams.WRAP_CONTENT);
        hp.weight = 1f;
        head.addView(text(c, Fmt.inv(o.id), 15, true, R.color.ink), hp);
        TextView tag = new TextView(c);
        tag.setTextSize(12);
        tag.setTypeface(null, Typeface.BOLD);
        tag.setPadding(dp(c, 8), dp(c, 4), dp(c, 8), dp(c, 4));
        statusTag(tag, o.status);
        head.addView(tag);
        card.addView(head);
        String sub = (admin ? o.pelanggan + " · " : "") + o.itemCount + " produk · " + o.tanggal;
        TextView st = text(c, sub, 13, false, R.color.gray);
        LinearLayout.LayoutParams sp = lp(ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        sp.setMargins(0, dp(c, 4), 0, dp(c, 4));
        card.addView(st, sp);
        LinearLayout foot = new LinearLayout(c);
        foot.setOrientation(LinearLayout.HORIZONTAL);
        foot.setGravity(Gravity.CENTER_VERTICAL);
        LinearLayout.LayoutParams fp = lp(0, ViewGroup.LayoutParams.WRAP_CONTENT);
        fp.weight = 1f;
        foot.addView(text(c, Fmt.rp(o.total), 15, true, R.color.teal), fp);
        foot.addView(smallButton(c, orderAction(o, admin), open));
        card.addView(foot);
        card.setOnClickListener(open);
    }

    /** Kartu pilihan (pengiriman / pembayaran) dengan satu pilihan aktif. */
    public static class Options {
        public int selected;
    }

    public static Options options(Context c, LinearLayout parent, String[] left, String[] right, int init, IntCb cb) {
        Options o = new Options();
        o.selected = init;
        LinearLayout[] cards = new LinearLayout[left.length];
        for (int i = 0; i < left.length; i++) {
            LinearLayout l = new LinearLayout(c);
            l.setOrientation(LinearLayout.HORIZONTAL);
            l.setGravity(Gravity.CENTER_VERTICAL);
            int p = dp(c, 14);
            l.setPadding(p, p, p, p);
            LinearLayout.LayoutParams a = lp(0, ViewGroup.LayoutParams.WRAP_CONTENT);
            a.weight = 1f;
            l.addView(text(c, left[i], 14, false, R.color.ink), a);
            if (right != null) l.addView(text(c, right[i], 14, true, R.color.ink));
            LinearLayout.LayoutParams cp = lp(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
            cp.setMargins(0, 0, 0, dp(c, 8));
            cards[i] = l;
            parent.addView(l, cp);
            final int idx = i;
            l.setOnClickListener(v -> {
                o.selected = idx;
                for (int k = 0; k < cards.length; k++) cards[k].setBackgroundResource(k == idx ? R.drawable.bg_card_sel : R.drawable.bg_card);
                cb.pick(idx);
            });
        }
        for (int k = 0; k < cards.length; k++) cards[k].setBackgroundResource(k == init ? R.drawable.bg_card_sel : R.drawable.bg_card);
        return o;
    }

    public static void stepper(Context c, LinearLayout parent, int start, int min, int max, IntCb cb) {
        LinearLayout row = new LinearLayout(c);
        row.setOrientation(LinearLayout.HORIZONTAL);
        row.setGravity(Gravity.CENTER_VERTICAL);
        int[] v = {start};
        TextView tv = text(c, String.valueOf(start), 16, true, R.color.ink);
        tv.setGravity(Gravity.CENTER);
        MaterialButton minus = smallButton(c, "−", null);
        MaterialButton plus = smallButton(c, "+", null);
        minus.setOnClickListener(x -> {
            if (v[0] > min) {
                v[0]--;
                tv.setText(String.valueOf(v[0]));
                cb.pick(v[0]);
            }
        });
        plus.setOnClickListener(x -> {
            if (v[0] >= max) {
                Toast.makeText(c, "Stok hanya tersisa " + max, Toast.LENGTH_SHORT).show();
                return;
            }
            v[0]++;
            tv.setText(String.valueOf(v[0]));
            cb.pick(v[0]);
        });
        row.addView(minus, lp(dp(c, 56), dp(c, 48)));
        row.addView(tv, lp(dp(c, 44), ViewGroup.LayoutParams.WRAP_CONTENT));
        row.addView(plus, lp(dp(c, 56), dp(c, 48)));
        parent.addView(row);
    }

    public static void bars(Context c, LinearLayout parent, List<Object[]> data) {
        double max = 1;
        for (Object[] r : data) max = Math.max(max, (Double) r[1]);
        LinearLayout row = new LinearLayout(c);
        row.setOrientation(LinearLayout.HORIZONTAL);
        row.setGravity(Gravity.BOTTOM);
        for (int i = 0; i < data.size(); i++) {
            double val = (Double) data.get(i)[1];
            LinearLayout col = new LinearLayout(c);
            col.setOrientation(LinearLayout.VERTICAL);
            col.setGravity(Gravity.CENTER_HORIZONTAL);
            TextView top = text(c, String.format(Locale.US, "%.1f", val / 1000000.0), 11, false, R.color.gray);
            col.addView(top);
            View bar = new View(c);
            bar.setBackgroundColor(Color.parseColor(i == data.size() - 1 ? "#7A5AD8" : "#CBBBF2"));
            int h = Math.max(dp(c, 4), (int) (dp(c, 110) * val / max));
            LinearLayout.LayoutParams bp = lp(dp(c, 30), h);
            bp.setMargins(0, dp(c, 4), 0, dp(c, 4));
            col.addView(bar, bp);
            col.addView(text(c, String.valueOf(data.get(i)[0]), 11, false, R.color.gray));
            LinearLayout.LayoutParams cp = lp(0, ViewGroup.LayoutParams.WRAP_CONTENT);
            cp.weight = 1f;
            row.addView(col, cp);
        }
        parent.addView(row, lp(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));
    }

    /** Dialog untuk mengatur alamat server XAMPP, lalu menguji koneksi. */
    public static void serverDialog(Context c) {
        EditText et = new EditText(c);
        et.setText(Api.base(c));
        et.setSingleLine(true);
        FrameLayout fl = new FrameLayout(c);
        int p = dp(c, 20);
        fl.setPadding(p, dp(c, 8), p, 0);
        fl.addView(et);
        new AlertDialog.Builder(c).setTitle("Alamat server XAMPP")
                .setMessage("Emulator: http://10.0.2.2/petshop_api/\nHP asli: http://IP-laptop/petshop_api/")
                .setView(fl)
                .setPositiveButton("Simpan & tes", (d, w) -> {
                    Api.setBase(c, et.getText().toString());
                    org.json.JSONObject r = Api.call(c, "ping");
                    if (r.optBoolean("ok")) Toast.makeText(c, r.optString("data", "Terhubung"), Toast.LENGTH_LONG).show();
                })
                .setNegativeButton("Batal", null).show();
    }
}
