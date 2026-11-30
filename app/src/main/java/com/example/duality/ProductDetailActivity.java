package com.example.duality;

import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.widget.ImageButton;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;

import com.google.android.material.button.MaterialButton;

public class ProductDetailActivity extends AppCompatActivity {

    private ImageButton btnBack;
    private ImageView imgCover;
    private TextView tvHeaderTitle, tvCategory, tvTitle, tvDate, tvDescription;
    private MaterialButton btnOpenItch, btnEdit, btnDelete;

    private DatabaseHelper dbHelper;
    private SessionManager sessionManager;
    private int productId = -1;
    private Product currentProduct;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_product_detail);

        dbHelper = new DatabaseHelper(this);
        sessionManager = new SessionManager(this);

        if (getIntent() != null) {
            productId = getIntent().getIntExtra("product_id", -1);
        }

        btnBack = findViewById(R.id.btn_back);
        imgCover = findViewById(R.id.img_detail_cover);
        tvHeaderTitle = findViewById(R.id.tv_detail_header_title);
        tvCategory = findViewById(R.id.tv_detail_category);
        tvTitle = findViewById(R.id.tv_detail_title);
        tvDate = findViewById(R.id.tv_detail_date);
        tvDescription = findViewById(R.id.tv_detail_desc);

        btnOpenItch = findViewById(R.id.btn_detail_open_itch);
        btnEdit = findViewById(R.id.btn_detail_edit);
        btnDelete = findViewById(R.id.btn_detail_delete);

        btnBack.setOnClickListener(v -> finish());

        btnOpenItch.setOnClickListener(v -> {
            if (currentProduct != null && currentProduct.getItchLink() != null) {
                if (!sessionManager.isLoggedIn()) {
                    Toast.makeText(this, "Anda harus login terlebih dahulu untuk membuka game ini.", Toast.LENGTH_LONG).show();
                    Intent loginIntent = new Intent(ProductDetailActivity.this, LoginActivity.class);
                    loginIntent.putExtra("pending_itch_url", currentProduct.getItchLink());
                    startActivity(loginIntent);
                    return;
                }

                String url = currentProduct.getItchLink().trim();
                if (!url.startsWith("http://") && !url.startsWith("https://")) {
                    url = "https://" + url;
                }
                try {
                    Intent browserIntent = new Intent(Intent.ACTION_VIEW, Uri.parse(url));
                    startActivity(browserIntent);
                } catch (Exception e) {
                    Toast.makeText(this, "Gagal membuka link itch.io", Toast.LENGTH_SHORT).show();
                }
            } else {
                Toast.makeText(this, "Link itch.io tidak valid", Toast.LENGTH_SHORT).show();
            }
        });

        btnEdit.setOnClickListener(v -> {
            if (!sessionManager.isLoggedIn()) {
                Toast.makeText(this, "Fitur Edit Produk hanya dapat digunakan oleh pengguna yang sudah login.", Toast.LENGTH_LONG).show();
                Intent loginIntent = new Intent(ProductDetailActivity.this, LoginActivity.class);
                startActivity(loginIntent);
                return;
            }

            if (currentProduct != null) {
                Intent intent = new Intent(ProductDetailActivity.this, AddEditProductActivity.class);
                intent.putExtra("product_id", currentProduct.getId());
                startActivity(intent);
            }
        });

        btnDelete.setOnClickListener(v -> {
            if (!sessionManager.isLoggedIn()) {
                Toast.makeText(this, "Fitur Hapus Produk hanya dapat digunakan oleh pengguna yang sudah login.", Toast.LENGTH_LONG).show();
                Intent loginIntent = new Intent(ProductDetailActivity.this, LoginActivity.class);
                startActivity(loginIntent);
                return;
            }

            new AlertDialog.Builder(this)
                    .setTitle(R.string.confirm_delete_title)
                    .setMessage(R.string.confirm_delete_product_msg)
                    .setPositiveButton(R.string.delete, (dialog, which) -> {
                        if (currentProduct != null) {
                            boolean success = dbHelper.deleteProduct(currentProduct.getId());
                            if (success) {
                                Toast.makeText(this, "Produk berhasil dihapus", Toast.LENGTH_SHORT).show();
                                finish();
                            } else {
                                Toast.makeText(this, "Gagal menghapus produk", Toast.LENGTH_SHORT).show();
                            }
                        }
                    })
                    .setNegativeButton(R.string.cancel, null)
                    .show();
        });
    }

    @Override
    protected void onResume() {
        super.onResume();
        loadProductDetail();
    }

    private void loadProductDetail() {
        if (productId != -1) {
            currentProduct = dbHelper.getProductById(productId);
            if (currentProduct != null) {
                tvHeaderTitle.setText(currentProduct.getTitle());
                tvTitle.setText(currentProduct.getTitle());
                tvCategory.setText(currentProduct.getCategoryName() != null ? currentProduct.getCategoryName() : "Tanpa Kategori");

                if (currentProduct.getCreatedAt() != null) {
                    tvDate.setText("Ditambahkan: " + currentProduct.getCreatedAt());
                } else {
                    tvDate.setText("");
                }

                tvDescription.setText(currentProduct.getDescription());
                ImageUtils.loadImage(currentProduct.getCoverUrl(), imgCover);
            } else {
                Toast.makeText(this, "Produk tidak ditemukan", Toast.LENGTH_SHORT).show();
                finish();
            }
        } else {
            finish();
        }
    }
}
