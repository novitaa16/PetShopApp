package com.petshop.app;

import android.os.Bundle;

import androidx.appcompat.app.AppCompatActivity;
import androidx.fragment.app.Fragment;

import com.google.android.material.bottomnavigation.BottomNavigationView;

/** Cangkang utama: menu bawah berbeda untuk pelanggan dan admin. */
public class MainActivity extends AppCompatActivity {
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        if (Session.userId(this) == null) {
            startActivity(new android.content.Intent(this, WelcomeActivity.class));
            finish();
            return;
        }
        setContentView(R.layout.activity_shell);
        BottomNavigationView nav = findViewById(R.id.nav);
        boolean admin = Session.isAdmin(this);
        nav.getMenu().clear();
        nav.inflateMenu(admin ? R.menu.menu_admin : R.menu.menu_customer);
        nav.setOnItemSelectedListener(item -> {
            show(pick(item.getItemId()));
            return true;
        });
        if (savedInstanceState == null) nav.setSelectedItemId(admin ? R.id.nav_dash : R.id.nav_home);
    }

    private Fragment pick(int id) {
        if (id == R.id.nav_home) return new HomeFragment();
        if (id == R.id.nav_cat) return CatalogFragment.of(0);
        if (id == R.id.nav_cart) return new CartFragment();
        if (id == R.id.nav_orders || id == R.id.nav_aorders) return new OrdersFragment();
        if (id == R.id.nav_profile) return InfoFragment.of("profile");
        if (id == R.id.nav_dash) return InfoFragment.of("dashboard");
        if (id == R.id.nav_products) return new AdminProductsFragment();
        return InfoFragment.of("report");
    }

    private void show(Fragment f) {
        getSupportFragmentManager().beginTransaction().replace(R.id.container, f).commit();
    }
}
