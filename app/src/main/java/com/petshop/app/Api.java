package com.petshop.app;

import android.content.Context;
import android.os.Handler;
import android.os.Looper;
import android.widget.Toast;

import org.json.JSONException;
import org.json.JSONObject;

import java.io.BufferedReader;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.io.OutputStream;
import java.net.HttpURLConnection;
import java.net.URL;
import java.net.URLEncoder;

/** Klien HTTP sederhana untuk API PHP di XAMPP (petshop_api/api.php). */
public final class Api {
    public static final String DEFAULT_URL = "http://10.0.2.2/petshop_api/";

    private Api() { }

    public static String base(Context c) {
        return c.getSharedPreferences("petshop_server", Context.MODE_PRIVATE).getString("url", DEFAULT_URL);
    }

    public static void setBase(Context c, String url) {
        String u = url.trim();
        if (!u.startsWith("http://") && !u.startsWith("https://")) u = "http://" + u;
        if (!u.endsWith("/")) u = u + "/";
        c.getSharedPreferences("petshop_server", Context.MODE_PRIVATE).edit().putString("url", u).apply();
    }

    public static void toast(Context c, String msg) {
        new Handler(Looper.getMainLooper()).post(() -> Toast.makeText(c, msg, Toast.LENGTH_LONG).show());
    }

    private static JSONObject netError(String msg) {
        JSONObject e = new JSONObject();
        try {
            e.put("ok", false);
            e.put("net", true);
            e.put("error", msg);
        } catch (JSONException ignored) { }
        return e;
    }

    /** Memanggil aksi API. kv berisi pasangan nama, nilai. Selalu mengembalikan JSON (ok true/false). */
    public static JSONObject call(Context c, String action, String... kv) {
        HttpURLConnection h = null;
        String text;
        try {
            StringBuilder body = new StringBuilder("action=").append(URLEncoder.encode(action, "UTF-8"));
            for (int i = 0; i + 1 < kv.length; i += 2) {
                body.append('&').append(URLEncoder.encode(kv[i], "UTF-8")).append('=')
                        .append(URLEncoder.encode(kv[i + 1] == null ? "" : kv[i + 1], "UTF-8"));
            }
            byte[] data = body.toString().getBytes("UTF-8");
            h = (HttpURLConnection) new URL(base(c) + "api.php").openConnection();
            h.setRequestMethod("POST");
            h.setConnectTimeout(6000);
            h.setReadTimeout(10000);
            h.setDoOutput(true);
            h.setRequestProperty("Content-Type", "application/x-www-form-urlencoded; charset=UTF-8");
            try (OutputStream os = h.getOutputStream()) {
                os.write(data);
            }
            InputStream is = h.getResponseCode() >= 400 ? h.getErrorStream() : h.getInputStream();
            StringBuilder sb = new StringBuilder();
            if (is != null) {
                try (BufferedReader br = new BufferedReader(new InputStreamReader(is, "UTF-8"))) {
                    String line;
                    while ((line = br.readLine()) != null) sb.append(line).append('\n');
                }
            }
            text = sb.toString();
        } catch (Exception e) {
            String msg = "Tidak bisa terhubung ke server (" + base(c) + "). Periksa XAMPP, Wi-Fi, dan alamat server.";
            toast(c, msg);
            return netError(msg);
        } finally {
            if (h != null) h.disconnect();
        }
        try {
            return new JSONObject(text);
        } catch (JSONException e) {
            String cuplikan = text.length() > 120 ? text.substring(0, 120) : text;
            String msg = "Respons server tidak valid: " + cuplikan.trim();
            toast(c, msg);
            return netError(msg);
        }
    }
}
