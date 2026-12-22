package com.petshop.app;

import java.security.MessageDigest;
import java.text.NumberFormat;
import java.util.Locale;

public final class Fmt {
    private static final Locale ID = new Locale("id", "ID");

    private Fmt() { }

    public static String rp(double v) {
        return "Rp " + NumberFormat.getInstance(ID).format(Math.round(v));
    }

    public static String inv(int id) {
        return "#INV-" + (1000 + id);
    }

    public static String hash(String s) {
        try {
            MessageDigest md = MessageDigest.getInstance("SHA-256");
            byte[] b = md.digest(s.getBytes("UTF-8"));
            StringBuilder sb = new StringBuilder();
            for (byte x : b) sb.append(String.format("%02x", x));
            return sb.toString();
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }

    public static String emoji(String kategori) {
        if (kategori == null) return "🐾";
        if (kategori.contains("Kucing") && kategori.contains("Makanan")) return "🐱";
        if (kategori.contains("Anjing")) return "🐶";
        if (kategori.contains("Vitamin")) return "💊";
        if (kategori.contains("Pasir")) return "🧺";
        if (kategori.contains("Kandang")) return "🏠";
        if (kategori.contains("Mainan")) return "🎾";
        return "🐾";
    }
}
