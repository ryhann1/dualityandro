package com.example.duality;

import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.View;
import android.widget.EditText;
import android.widget.ImageButton;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;

import com.google.android.material.button.MaterialButton;

/**
 * Halaman penuh untuk Tambah Kategori & Edit Kategori.
 * Kirim extra "category_id" untuk mode edit.
 */
public class AddEditCategoryActivity extends AppCompatActivity {

    private TextView tvTitle, tvSubtitle, tvPreviewName, tvPreviewDesc, tvNameError, tvDescCounter, tvUsageInfo;
    private EditText etName, etDesc;
    private View layoutEditOnly;
    private MaterialButton btnSave, btnCancel, btnDelete;

    private DatabaseHelper dbHelper;
    private SessionManager sessionManager;

    private int categoryId = -1;
    private boolean isEditMode = false;
    private Category existingCategory;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_add_edit_category);

        dbHelper = new DatabaseHelper(this);
        sessionManager = new SessionManager(this);

        if (!sessionManager.isLoggedIn()) {
            Toast.makeText(this, "Silakan login terlebih dahulu.", Toast.LENGTH_SHORT).show();
            finish();
            return;
        }

        if (getIntent() != null && getIntent().hasExtra("category_id")) {
            categoryId = getIntent().getIntExtra("category_id", -1);
            isEditMode = categoryId != -1;
        }

        ImageButton btnBack = findViewById(R.id.btn_cat_form_back);
        tvTitle = findViewById(R.id.tv_cat_form_title);
        tvSubtitle = findViewById(R.id.tv_cat_form_subtitle);
        tvPreviewName = findViewById(R.id.tv_cat_preview_name);
        tvPreviewDesc = findViewById(R.id.tv_cat_preview_desc);
        tvNameError = findViewById(R.id.tv_cat_name_error);
        tvDescCounter = findViewById(R.id.tv_cat_desc_counter);
        tvUsageInfo = findViewById(R.id.tv_cat_usage_info);
        etName = findViewById(R.id.et_category_name);
        etDesc = findViewById(R.id.et_category_desc);
        layoutEditOnly = findViewById(R.id.layout_category_edit_only);
        btnSave = findViewById(R.id.btn_save_category);
        btnCancel = findViewById(R.id.btn_cancel_category);
        btnDelete = findViewById(R.id.btn_delete_category);

        btnBack.setOnClickListener(v -> finish());
        btnCancel.setOnClickListener(v -> finish());

        if (isEditMode) {
            existingCategory = findCategory(categoryId);
            if (existingCategory == null) {
                Toast.makeText(this, "Kategori tidak ditemukan", Toast.LENGTH_SHORT).show();
                finish();
                return;
            }
            tvTitle.setText(R.string.edit_category);
            tvSubtitle.setText(R.string.form_category_subtitle_edit);
            btnSave.setText(R.string.form_save_changes);
            etName.setText(existingCategory.getName());
            etDesc.setText(existingCategory.getDescription());
            layoutEditOnly.setVisibility(View.VISIBLE);
            tvUsageInfo.setText("Kategori ini dipakai oleh " + existingCategory.getProductCount()
                    + " game. Jika dihapus, game tersebut menjadi tanpa kategori.");
            btnDelete.setOnClickListener(v -> confirmDelete());
        } else {
            tvTitle.setText(R.string.add_category);
            tvSubtitle.setText(R.string.form_category_subtitle_add);
        }

        updatePreview();
        etName.addTextChangedListener(new SimpleWatcher() {
            @Override
            public void afterTextChanged(Editable s) {
                clearNameError();
                updatePreview();
            }
        });
        etDesc.addTextChangedListener(new SimpleWatcher() {
            @Override
            public void afterTextChanged(Editable s) {
                updatePreview();
            }
        });

        btnSave.setOnClickListener(v -> save());
    }

    /** getAllCategories() sudah membawa jumlah game (productCount). */
    private Category findCategory(int id) {
        for (Category c : dbHelper.getAllCategories()) {
            if (c.getId() == id) return c;
        }
        return null;
    }

    private void updatePreview() {
        String name = etName.getText().toString().trim();
        String desc = etDesc.getText().toString().trim();
        tvPreviewName.setText(name.isEmpty() ? getString(R.string.form_category_preview_name) : name);
        tvPreviewDesc.setText(desc.isEmpty() ? getString(R.string.form_category_preview_desc) : desc);
        tvDescCounter.setText(etDesc.getText().length() + "/150");
    }

    private void clearNameError() {
        if (tvNameError.getVisibility() == View.VISIBLE) {
            tvNameError.setVisibility(View.GONE);
            etName.setBackgroundResource(R.drawable.bg_input_field);
        }
    }

    private void showNameError(String message) {
        etName.setBackgroundResource(R.drawable.bg_input_error);
        tvNameError.setText(message);
        tvNameError.setVisibility(View.VISIBLE);
        etName.requestFocus();
    }

    private void save() {
        String name = etName.getText().toString().trim();
        String desc = etDesc.getText().toString().trim();

        if (name.isEmpty()) {
            showNameError("Nama kategori tidak boleh kosong");
            return;
        }

        // Cek nama kembar (nama kolom di DB bersifat UNIQUE)
        for (Category c : dbHelper.getAllCategories()) {
            boolean sameName = c.getName() != null && c.getName().equalsIgnoreCase(name);
            boolean sameRow = isEditMode && c.getId() == categoryId;
            if (sameName && !sameRow) {
                showNameError("Nama kategori ini sudah dipakai");
                return;
            }
        }

        if (isEditMode) {
            existingCategory.setName(name);
            existingCategory.setDescription(desc);
            if (dbHelper.updateCategory(existingCategory)) {
                Toast.makeText(this, "Kategori berhasil diperbarui", Toast.LENGTH_SHORT).show();
                finish();
            } else {
                Toast.makeText(this, "Gagal memperbarui kategori", Toast.LENGTH_SHORT).show();
            }
        } else {
            if (dbHelper.addCategory(new Category(0, name, desc))) {
                Toast.makeText(this, "Kategori berhasil ditambahkan", Toast.LENGTH_SHORT).show();
                finish();
            } else {
                Toast.makeText(this, "Gagal menambahkan kategori", Toast.LENGTH_SHORT).show();
            }
        }
    }

    private void confirmDelete() {
        new AlertDialog.Builder(this)
                .setTitle(R.string.confirm_delete_title)
                .setMessage("Yakin ingin menghapus kategori \"" + existingCategory.getName() + "\"?")
                .setPositiveButton(R.string.delete, (dialog, which) -> {
                    if (dbHelper.deleteCategory(existingCategory.getId())) {
                        Toast.makeText(this, "Kategori berhasil dihapus", Toast.LENGTH_SHORT).show();
                        finish();
                    } else {
                        Toast.makeText(this, "Gagal menghapus kategori", Toast.LENGTH_SHORT).show();
                    }
                })
                .setNegativeButton(R.string.cancel, null)
                .show();
    }

    private abstract static class SimpleWatcher implements TextWatcher {
        @Override public void beforeTextChanged(CharSequence s, int start, int count, int after) { }
        @Override public void onTextChanged(CharSequence s, int start, int before, int count) { }
    }
}
