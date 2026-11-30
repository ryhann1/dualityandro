package com.example.duality;

import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AlertDialog;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.android.material.floatingactionbutton.FloatingActionButton;

import java.util.List;

public class HomeFragment extends Fragment implements ProductAdapter.OnProductClickListener {

    private TextView tvGreeting, tvStatGames, tvStatCategories, tvHomeEmpty;
    private RecyclerView rvChips, rvRecentGames;
    private FloatingActionButton fabAddGame;
    private ProductAdapter productAdapter;
    private CategoryChipAdapter chipAdapter;
    private DatabaseHelper dbHelper;
    private SessionManager sessionManager;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_home, container, false);

        if (getContext() != null) {
            dbHelper = new DatabaseHelper(getContext());
            sessionManager = new SessionManager(getContext());
        }

        tvGreeting = view.findViewById(R.id.tv_home_user_greeting);
        tvStatGames = view.findViewById(R.id.tv_stat_games);
        tvStatCategories = view.findViewById(R.id.tv_stat_categories);
        TextView tvViewAll = view.findViewById(R.id.tv_view_all_games);
        tvHomeEmpty = view.findViewById(R.id.tv_home_empty);
        rvChips = view.findViewById(R.id.rv_home_chips);
        rvRecentGames = view.findViewById(R.id.rv_recent_games);
        fabAddGame = view.findViewById(R.id.fab_home_add_game);

        setupAdapters();

        tvViewAll.setOnClickListener(v -> {
            if (getActivity() instanceof MainActivity) {
                ((MainActivity) getActivity()).selectCatalogTab();
            }
        });

        fabAddGame.setOnClickListener(v -> {
            if (getContext() == null) return;
            if (sessionManager != null && !sessionManager.isLoggedIn()) {
                Toast.makeText(getContext(), "Fitur Tambah Produk hanya dapat digunakan oleh pengguna yang sudah login.", Toast.LENGTH_LONG).show();
                Intent intent = new Intent(getContext(), LoginActivity.class);
                startActivity(intent);
                return;
            }

            Intent intent = new Intent(getContext(), AddEditProductActivity.class);
            startActivity(intent);
        });

        return view;
    }

    private void setupAdapters() {
        productAdapter = new ProductAdapter(this);
        rvRecentGames.setLayoutManager(new LinearLayoutManager(getContext()));
        rvRecentGames.setAdapter(productAdapter);

        chipAdapter = new CategoryChipAdapter(categoryId -> {
            if (getActivity() instanceof MainActivity) {
                ((MainActivity) getActivity()).selectCatalogTabWithCategory(categoryId);
            }
        });
        rvChips.setLayoutManager(new LinearLayoutManager(getContext(), LinearLayoutManager.HORIZONTAL, false));
        rvChips.setAdapter(chipAdapter);
    }

    @Override
    public void onResume() {
        super.onResume();
        loadHomeData();
    }

    private void loadHomeData() {
        if (sessionManager != null) {
            if (sessionManager.isLoggedIn()) {
                tvGreeting.setText("Halo, " + sessionManager.getFullName() + "!");
            } else {
                tvGreeting.setText("Halo, Pengunjung!");
            }
        }

        if (dbHelper != null) {
            int gameCount = dbHelper.getProductCount();
            int categoryCount = dbHelper.getCategoryCount();

            tvStatGames.setText(String.valueOf(gameCount));
            tvStatCategories.setText(String.valueOf(categoryCount));

            List<Category> categories = dbHelper.getAllCategories();
            chipAdapter.setCategories(categories);

            List<Product> products = dbHelper.getAllProducts();
            productAdapter.setProductList(products);

            if (products.isEmpty()) {
                tvHomeEmpty.setVisibility(View.VISIBLE);
                rvRecentGames.setVisibility(View.GONE);
            } else {
                tvHomeEmpty.setVisibility(View.GONE);
                rvRecentGames.setVisibility(View.VISIBLE);
            }
        }
    }

    @Override
    public void onItemClick(Product product) {
        if (getContext() == null) return;
        Intent intent = new Intent(getContext(), ProductDetailActivity.class);
        intent.putExtra("product_id", product.getId());
        startActivity(intent);
    }

    @Override
    public void onOpenItchClick(Product product) {
        String url = product.getItchLink();
        if (url != null && !url.trim().isEmpty()) {
            if (sessionManager != null && !sessionManager.isLoggedIn()) {
                Toast.makeText(getContext(), "Anda harus login terlebih dahulu untuk membuka game ini.", Toast.LENGTH_LONG).show();
                Intent loginIntent = new Intent(getContext(), LoginActivity.class);
                loginIntent.putExtra("pending_itch_url", url);
                startActivity(loginIntent);
                return;
            }

            if (!url.startsWith("http://") && !url.startsWith("https://")) {
                url = "https://" + url;
            }
            try {
                Intent browserIntent = new Intent(Intent.ACTION_VIEW, Uri.parse(url));
                startActivity(browserIntent);
            } catch (Exception e) {
                Toast.makeText(getContext(), "Gagal membuka link itch.io", Toast.LENGTH_SHORT).show();
            }
        } else {
            Toast.makeText(getContext(), "Link itch.io tidak tersedia", Toast.LENGTH_SHORT).show();
        }
    }

    @Override
    public void onEditClick(Product product) {
        if (getContext() == null) return;
        if (sessionManager != null && !sessionManager.isLoggedIn()) {
            Toast.makeText(getContext(), "Fitur Edit Produk hanya dapat digunakan oleh pengguna yang sudah login.", Toast.LENGTH_LONG).show();
            Intent intent = new Intent(getContext(), LoginActivity.class);
            startActivity(intent);
            return;
        }

        Intent intent = new Intent(getContext(), AddEditProductActivity.class);
        intent.putExtra("product_id", product.getId());
        startActivity(intent);
    }

    @Override
    public void onDeleteClick(Product product) {
        if (getContext() == null) return;
        if (sessionManager != null && !sessionManager.isLoggedIn()) {
            Toast.makeText(getContext(), "Fitur Hapus Produk hanya dapat digunakan oleh pengguna yang sudah login.", Toast.LENGTH_LONG).show();
            Intent intent = new Intent(getContext(), LoginActivity.class);
            startActivity(intent);
            return;
        }

        new AlertDialog.Builder(getContext())
                .setTitle(R.string.confirm_delete_title)
                .setMessage(R.string.confirm_delete_product_msg)
                .setPositiveButton(R.string.delete, (dialog, which) -> {
                    boolean success = dbHelper.deleteProduct(product.getId());
                    if (success) {
                        Toast.makeText(getContext(), "Produk berhasil dihapus", Toast.LENGTH_SHORT).show();
                        loadHomeData();
                    } else {
                        Toast.makeText(getContext(), "Gagal menghapus produk", Toast.LENGTH_SHORT).show();
                    }
                })
                .setNegativeButton(R.string.cancel, null)
                .show();
    }
}
