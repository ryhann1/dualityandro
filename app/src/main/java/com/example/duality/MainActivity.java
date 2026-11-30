package com.example.duality;

import android.content.Intent;
import android.os.Bundle;
import android.view.MenuItem;
import android.widget.ImageButton;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.PopupMenu;
import androidx.fragment.app.Fragment;
import androidx.fragment.app.FragmentManager;

import com.google.android.material.bottomnavigation.BottomNavigationView;

public class MainActivity extends AppCompatActivity implements BottomNavigationView.OnItemSelectedListener {

    private BottomNavigationView bottomNavigationView;
    private ImageButton btnTopMenu;
    private SessionManager sessionManager;

    private HomeFragment homeFragment;
    private CatalogFragment catalogFragment;
    private ProfileFragment profileFragment;

    private Fragment activeFragment;
    private final FragmentManager fragmentManager = getSupportFragmentManager();

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        sessionManager = new SessionManager(this);

        bottomNavigationView = findViewById(R.id.bottom_navigation);
        btnTopMenu = findViewById(R.id.btn_top_menu);

        bottomNavigationView.setOnItemSelectedListener(this);

        if (savedInstanceState == null) {
            homeFragment = new HomeFragment();
            activeFragment = homeFragment;
            fragmentManager.beginTransaction()
                    .add(R.id.fragment_container, homeFragment, "home")
                    .commit();
        }

        btnTopMenu.setOnClickListener(v -> showTopPopupMenu(v));
    }

    private void showTopPopupMenu(android.view.View anchorView) {
        PopupMenu popupMenu = new PopupMenu(this, anchorView);
        
        if (sessionManager.isLoggedIn()) {
            popupMenu.getMenu().add(0, 1, 0, "Profil Saya");
            popupMenu.getMenu().add(0, 2, 1, "Log Out");
        } else {
            popupMenu.getMenu().add(0, 3, 0, "Masuk / Login");
        }

        popupMenu.setOnMenuItemClickListener(item -> {
            int itemId = item.getItemId();
            if (itemId == 1) {
                selectProfileTab();
                return true;
            } else if (itemId == 2) {
                sessionManager.logoutUser();
                Toast.makeText(MainActivity.this, "Anda telah keluar", Toast.LENGTH_SHORT).show();
                // Refresh profile if active
                if (profileFragment != null && profileFragment.isResumed()) {
                    profileFragment.onResume();
                }
                return true;
            } else if (itemId == 3) {
                Intent intent = new Intent(MainActivity.this, LoginActivity.class);
                startActivity(intent);
                return true;
            }
            return false;
        });

        popupMenu.show();
    }

    @Override
    public boolean onNavigationItemSelected(@NonNull MenuItem item) {
        int id = item.getItemId();
        if (id == R.id.nav_home) {
            if (homeFragment == null) homeFragment = new HomeFragment();
            switchFragment(homeFragment, "home");
            return true;
        } else if (id == R.id.nav_search) {
            if (catalogFragment == null) catalogFragment = new CatalogFragment();
            switchFragment(catalogFragment, "catalog");
            return true;
        } else if (id == R.id.nav_profile) {
            if (profileFragment == null) profileFragment = new ProfileFragment();
            switchFragment(profileFragment, "profile");
            return true;
        }
        return false;
    }

    private void switchFragment(Fragment fragment, String tag) {
        if (activeFragment != fragment) {
            if (!fragment.isAdded()) {
                fragmentManager.beginTransaction()
                        .hide(activeFragment)
                        .add(R.id.fragment_container, fragment, tag)
                        .commit();
            } else {
                fragmentManager.beginTransaction()
                        .hide(activeFragment)
                        .show(fragment)
                        .commit();
            }
            activeFragment = fragment;
        }
    }

    public void selectCatalogTab() {
        bottomNavigationView.setSelectedItemId(R.id.nav_search);
    }

    public void selectCatalogTabWithCategory(int categoryId) {
        bottomNavigationView.setSelectedItemId(R.id.nav_search);
        if (catalogFragment != null) {
            catalogFragment.filterByCategory(categoryId);
        }
    }

    public void selectProfileTab() {
        bottomNavigationView.setSelectedItemId(R.id.nav_profile);
    }
}
