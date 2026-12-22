package com.petshop.app;

import android.app.Application;
import android.os.StrictMode;

public class PetShopApp extends Application {
    @Override
    public void onCreate() {
        super.onCreate();
        // Pemanggilan API dilakukan langsung dari layar (sinkron), jadi jaringan di thread utama diizinkan.
        StrictMode.setThreadPolicy(new StrictMode.ThreadPolicy.Builder().permitAll().build());
    }
}
