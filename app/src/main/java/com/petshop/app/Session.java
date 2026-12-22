package com.petshop.app;

import android.content.Context;
import android.content.SharedPreferences;

public final class Session {
    private Session() { }

    private static SharedPreferences sp(Context c) {
        return c.getSharedPreferences("petshop_session", Context.MODE_PRIVATE);
    }

    public static void save(Context c, String id, String nama, String peran) {
        sp(c).edit().putString("id", id).putString("nama", nama).putString("peran", peran).apply();
    }

    public static String userId(Context c) {
        return sp(c).getString("id", null);
    }

    public static String nama(Context c) {
        return sp(c).getString("nama", "");
    }

    public static String peran(Context c) {
        return sp(c).getString("peran", "pelanggan");
    }

    public static boolean isAdmin(Context c) {
        return "admin".equals(peran(c));
    }

    public static void clear(Context c) {
        sp(c).edit().clear().apply();
    }
}
