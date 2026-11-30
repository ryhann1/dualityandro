package com.example.duality;

import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.EditText;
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

public class CatalogFragment extends Fragment implements ProductAdapter.OnProductClickListener {

    private EditText etSearch;
    private RecyclerView rvCategoryChips, rvProducts;
    private TextView tvCount, tvEmpty;
    private FloatingActionButton fabAddProduct;

    private ProductAdapter productAdapter;
    private CategoryChipAdapter chipAdapter;
    private DatabaseHelper dbHelper;
    private SessionManager sessionManager;

    private String currentSearchQuery = "";
    private int currentCategoryId = 0;

    private final Handler searchHandler = new Handler(Looper.getMainLooper());
    private Runnable searchRunnable;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_catalog, container, false);

        if (getContext() != null) {
            dbHelper = new DatabaseHelper(getContext());
            sessionManager = new SessionManager(getContext());
        }

        etSearch = view.findViewById(R.id.et_search_product);
        rvCategoryChips = view.findViewById(R.id.rv_catalog_category_chips);
        rvProducts = view.findViewById(R.id.rv_catalog_products);
        tvCount = view.findViewById(R.id.tv_catalog_count);
        tvEmpty = view.findViewById(R.id.tv_catalog_empty);
        fabAddProduct = view.findViewById(R.id.fab_add_product);

        setupAdapters();
        setupListeners();

        return view;
    }

    private void setupAdapters() {
        productAdapter = new ProductAdapter(this);
        rvProducts.setLayoutManager(new LinearLayoutManager(getContext()));
        rvProducts.setAdapter(productAdapter);

        chipAdapter = new CategoryChipAdapter(categoryId -> {
            currentCategoryId = categoryId;
            chipAdapter.setSelectedCategoryId(categoryId);
            loadProducts();
        });
        rvCategoryChips.setLayoutManager(new LinearLayoutManager(getContext(), LinearLayoutManager.HORIZONTAL, false));
        rvCategoryChips.setAdapter(chipAdapter);
    }

    private void setupListeners() {
        etSearch.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {}

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
                if (searchRunnable != null) {
                    searchHandler.removeCallbacks(searchRunnable);
                }
                currentSearchQuery = s.toString();
                searchRunnable = () -> loadProducts();
                searchHandler.postDelayed(searchRunnable, 250);
            }

            @Override
            public void afterTextChanged(Editable s) {}
        });

        fabAddProduct.setOnClickListener(v -> {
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
    }

    public void filterByCategory(int categoryId) {
        this.currentCategoryId = categoryId;
        if (chipAdapter != null) {
            chipAdapter.setSelectedCategoryId(categoryId);
        }
        loadProducts();
    }

    @Override
    public void onResume() {
        super.onResume();
        loadCategories();
        loadProducts();
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        if (searchRunnable != null) {
            searchHandler.removeCallbacks(searchRunnable);
        }
    }

    private void loadCategories() {
        if (dbHelper != null) {
            List<Category> categories = dbHelper.getAllCategories();
            chipAdapter.setCategories(categories);
            chipAdapter.setSelectedCategoryId(currentCategoryId);
        }
    }

    private void loadProducts() {
        if (dbHelper != null) {
            List<Product> products = dbHelper.getProductsFiltered(currentSearchQuery, currentCategoryId);
            productAdapter.setProductList(products);

            tvCount.setText("Menampilkan " + products.size() + " produk");

            if (products.isEmpty()) {
                tvEmpty.setVisibility(View.VISIBLE);
                rvProducts.setVisibility(View.GONE);
            } else {
                tvEmpty.setVisibility(View.GONE);
                rvProducts.setVisibility(View.VISIBLE);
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
                        loadProducts();
                    } else {
                        Toast.makeText(getContext(), "Gagal menghapus produk", Toast.LENGTH_SHORT).show();
                    }
                })
                .setNegativeButton(R.string.cancel, null)
                .show();
    }
}
