package com.example.duality;

import android.content.res.ColorStateList;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.net.Uri;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.View;
import android.widget.EditText;
import android.widget.ImageButton;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.ContextCompat;

import com.google.android.material.button.MaterialButton;
import com.google.android.material.chip.Chip;
import com.google.android.material.chip.ChipGroup;

import java.io.InputStream;
import java.util.List;

/**
 * Halaman penuh untuk Tambah Game & Edit Game.
 * Kirim extra "product_id" untuk mode edit.
 * Cover dipilih dari galeri lewat badge pensil (sama seperti foto profil), tanpa input link.
 */
public class AddEditProductActivity extends AppCompatActivity {

    private ImageButton btnBack;
    private TextView tvFormTitle, tvFormSubtitle;
    private EditText etTitle, etItchLink, etDesc;
    private TextView tvTitleError, tvItchError, tvDescError, tvCategoryError, tvDescCounter;
    private TextView tvCoverChange, tvCoverRemove;
    private ImageView imgCoverPreview;
    private ChipGroup chipGroupCategory;
    private MaterialButton btnSave, btnCancel;

    private DatabaseHelper dbHelper;
    private SessionManager sessionManager;
    private List<Category> categories;

    private int productId = -1;
    private boolean isEditMode = false;
    private Product existingProduct;
    private int selectedCategoryId = -1;

    /** Cover yang sedang dipakai ("" = tanpa cover). Bisa path file lokal atau link lama. */
    private String imagePath = "";
    /** Gambar baru yang dipilih dari galeri tapi belum disimpan. */
    private Bitmap pendingBitmap = null;

    private final ActivityResultLauncher<String> pickImage =
            registerForActivityResult(new ActivityResultContracts.GetContent(), this::onImagePicked);

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_add_edit_product);

        dbHelper = new DatabaseHelper(this);
        sessionManager = new SessionManager(this);

        if (getIntent() != null && getIntent().hasExtra("product_id")) {
            productId = getIntent().getIntExtra("product_id", -1);
            isEditMode = productId != -1;
        }

        bindViews();

        btnBack.setOnClickListener(v -> finish());
        btnCancel.setOnClickListener(v -> finish());

        if (!buildCategoryChips()) return;

        if (isEditMode) {
            tvFormTitle.setText(R.string.edit_product);
            tvFormSubtitle.setText(R.string.form_game_subtitle_edit);
            btnSave.setText(R.string.form_save_changes);
            if (!loadExistingProductData()) return;
        } else {
            tvFormTitle.setText(R.string.add_product);
            tvFormSubtitle.setText(R.string.form_game_subtitle_add);
        }

        setupLiveWatchers();
        setupCoverPicker();
        showCover();
        btnSave.setOnClickListener(v -> saveProduct());
    }

    private void bindViews() {
        btnBack = findViewById(R.id.btn_form_back);
        tvFormTitle = findViewById(R.id.tv_form_title);
        tvFormSubtitle = findViewById(R.id.tv_form_subtitle);
        etTitle = findViewById(R.id.et_product_title);
        etItchLink = findViewById(R.id.et_product_itch_link);
        etDesc = findViewById(R.id.et_product_desc);
        tvTitleError = findViewById(R.id.tv_title_error);
        tvItchError = findViewById(R.id.tv_itch_error);
        tvDescError = findViewById(R.id.tv_desc_error);
        tvCategoryError = findViewById(R.id.tv_category_error);
        tvDescCounter = findViewById(R.id.tv_desc_counter);
        imgCoverPreview = findViewById(R.id.img_cover_preview);
        tvCoverChange = findViewById(R.id.tv_cover_change);
        tvCoverRemove = findViewById(R.id.tv_cover_remove);
        chipGroupCategory = findViewById(R.id.chip_group_category);
        btnSave = findViewById(R.id.btn_save_product);
        btnCancel = findViewById(R.id.btn_cancel_product);
    }

    // ---------- Cover (galeri) ----------

    private void setupCoverPicker() {
        // Badge pensil, gambar, dan teks "Pilih/Ubah gambar" sama-sama membuka galeri
        View.OnClickListener openGallery = v -> pickImage.launch("image/*");
        findViewById(R.id.btn_edit_cover).setOnClickListener(openGallery);
        imgCoverPreview.setOnClickListener(openGallery);
        tvCoverChange.setOnClickListener(openGallery);

        tvCoverRemove.setOnClickListener(v -> {
            pendingBitmap = null;
            imagePath = "";
            showCover();
        });
    }

    private void onImagePicked(Uri uri) {
        if (uri == null) return;
        try {
            Bitmap bmp = decodeScaled(uri, 1024);
            if (bmp == null) throw new IllegalStateException();
            pendingBitmap = bmp;
            showCover();
        } catch (Exception e) {
            Toast.makeText(this, "Gagal membuka gambar", Toast.LENGTH_SHORT).show();
        }
    }

    /** Decode gambar dari galeri dengan ukuran terbatas agar hemat memori. */
    private Bitmap decodeScaled(Uri uri, int maxSize) throws Exception {
        BitmapFactory.Options bounds = new BitmapFactory.Options();
        bounds.inJustDecodeBounds = true;
        try (InputStream in = getContentResolver().openInputStream(uri)) {
            BitmapFactory.decodeStream(in, null, bounds);
        }
        int sample = 1;
        while (bounds.outWidth / sample > maxSize * 2 || bounds.outHeight / sample > maxSize * 2) sample *= 2;
        BitmapFactory.Options opts = new BitmapFactory.Options();
        opts.inSampleSize = sample;
        Bitmap bmp;
        try (InputStream in = getContentResolver().openInputStream(uri)) {
            bmp = BitmapFactory.decodeStream(in, null, opts);
        }
        if (bmp == null) return null;
        float scale = Math.min(1f, (float) maxSize / Math.max(bmp.getWidth(), bmp.getHeight()));
        if (scale < 1f) {
            bmp = Bitmap.createScaledBitmap(bmp, Math.round(bmp.getWidth() * scale), Math.round(bmp.getHeight() * scale), true);
        }
        return bmp;
    }

    private void showCover() {
        boolean has = pendingBitmap != null || CoverUtils.hasImage(imagePath);
        // Tag dikosongkan supaya gambar lama yang masih dimuat di background tidak menimpa pilihan baru
        imgCoverPreview.setTag(null);
        if (has) {
            imgCoverPreview.setColorFilter(null);
            imgCoverPreview.setPadding(0, 0, 0, 0);
            if (pendingBitmap != null) imgCoverPreview.setImageBitmap(pendingBitmap);
            else ImageUtils.loadImage(imagePath, imgCoverPreview);
        } else {
            int pad = (int) (36 * getResources().getDisplayMetrics().density);
            imgCoverPreview.setPadding(pad, pad, pad, pad);
            imgCoverPreview.setImageResource(R.drawable.ic_gamepad);
            imgCoverPreview.setColorFilter(ContextCompat.getColor(this, R.color.electric_blue_light));
        }
        tvCoverChange.setText(has ? R.string.form_cover_change : R.string.form_cover_pick);
        tvCoverRemove.setVisibility(has ? View.VISIBLE : View.GONE);
    }

    // ---------- Kategori (chip) ----------

    private boolean buildCategoryChips() {
        categories = dbHelper.getAllCategories();
        if (categories.isEmpty()) {
            Toast.makeText(this, "Tidak ada kategori. Silakan tambahkan kategori terlebih dahulu.", Toast.LENGTH_LONG).show();
            finish();
            return false;
        }

        int blue = ContextCompat.getColor(this, R.color.electric_blue);
        int card = ContextCompat.getColor(this, R.color.bg_card);
        int stroke = ContextCompat.getColor(this, R.color.card_stroke);
        int white = ContextCompat.getColor(this, R.color.white);
        int secondary = ContextCompat.getColor(this, R.color.text_secondary);

        int[][] states = new int[][]{
                new int[]{android.R.attr.state_checked},
                new int[]{-android.R.attr.state_checked}
        };
        ColorStateList bg = new ColorStateList(states, new int[]{blue, card});
        ColorStateList strokeColors = new ColorStateList(states, new int[]{blue, stroke});
        ColorStateList textColors = new ColorStateList(states, new int[]{white, secondary});

        float density = getResources().getDisplayMetrics().density;

        for (Category c : categories) {
            Chip chip = new Chip(this);
            chip.setId(View.generateViewId());
            chip.setTag(c.getId());
            chip.setText(c.getName());
            chip.setCheckable(true);
            chip.setCheckedIconVisible(false);
            chip.setChipBackgroundColor(bg);
            chip.setChipStrokeColor(strokeColors);
            chip.setChipStrokeWidth(1f * density);
            chip.setTextColor(textColors);
            chip.setRippleColor(ColorStateList.valueOf(ContextCompat.getColor(this, R.color.electric_blue_glow)));
            chip.setOnCheckedChangeListener((button, checked) -> {
                if (checked) {
                    selectedCategoryId = (int) button.getTag();
                    tvCategoryError.setVisibility(View.GONE);
                } else if (selectedCategoryId == (int) button.getTag()) {
                    selectedCategoryId = -1;
                }
            });
            chipGroupCategory.addView(chip);
        }
        return true;
    }

    private void selectCategory(int categoryId) {
        for (int i = 0; i < chipGroupCategory.getChildCount(); i++) {
            View child = chipGroupCategory.getChildAt(i);
            if (child.getTag() instanceof Integer && (int) child.getTag() == categoryId) {
                ((Chip) child).setChecked(true);
                return;
            }
        }
    }

    // ---------- Data lama (mode edit) ----------

    private boolean loadExistingProductData() {
        existingProduct = dbHelper.getProductById(productId);
        if (existingProduct == null) {
            Toast.makeText(this, "Produk tidak ditemukan", Toast.LENGTH_SHORT).show();
            finish();
            return false;
        }
        etTitle.setText(existingProduct.getTitle());
        etItchLink.setText(existingProduct.getItchLink());
        etDesc.setText(existingProduct.getDescription());
        selectCategory(existingProduct.getCategoryId());
        imagePath = existingProduct.getCoverUrl() != null ? existingProduct.getCoverUrl() : "";
        updateDescCounter();
        return true;
    }

    // ---------- Validasi langsung ----------

    private void setupLiveWatchers() {
        etTitle.addTextChangedListener(new SimpleWatcher() {
            @Override
            public void afterTextChanged(Editable s) {
                clearError(etTitle, tvTitleError);
            }
        });
        etItchLink.addTextChangedListener(new SimpleWatcher() {
            @Override
            public void afterTextChanged(Editable s) {
                clearError(etItchLink, tvItchError);
            }
        });
        etDesc.addTextChangedListener(new SimpleWatcher() {
            @Override
            public void afterTextChanged(Editable s) {
                clearError(etDesc, tvDescError);
                updateDescCounter();
            }
        });
    }

    private void updateDescCounter() {
        tvDescCounter.setText(etDesc.getText().length() + "/500");
    }

    private void showError(EditText field, TextView errorView, String message) {
        field.setBackgroundResource(R.drawable.bg_input_error);
        errorView.setText(message);
        errorView.setVisibility(View.VISIBLE);
    }

    private void clearError(EditText field, TextView errorView) {
        if (errorView.getVisibility() == View.VISIBLE) {
            errorView.setVisibility(View.GONE);
            field.setBackgroundResource(R.drawable.bg_input_field);
        }
    }

    private boolean isValidUrl(String url) {
        return url.startsWith("http://") || url.startsWith("https://");
    }

    // ---------- Simpan ----------

    private void saveProduct() {
        String title = etTitle.getText().toString().trim();
        String itchLink = etItchLink.getText().toString().trim();
        String desc = etDesc.getText().toString().trim();

        View firstInvalid = null;

        if (title.isEmpty()) {
            showError(etTitle, tvTitleError, "Judul game tidak boleh kosong");
            firstInvalid = etTitle;
        }
        if (!itchLink.isEmpty() && !isValidUrl(itchLink)) {
            showError(etItchLink, tvItchError, "Link harus diawali http:// atau https://");
            if (firstInvalid == null) firstInvalid = etItchLink;
        }
        if (desc.isEmpty()) {
            showError(etDesc, tvDescError, "Deskripsi game tidak boleh kosong");
            if (firstInvalid == null) firstInvalid = etDesc;
        }
        if (selectedCategoryId == -1) {
            tvCategoryError.setText("Pilih salah satu kategori");
            tvCategoryError.setVisibility(View.VISIBLE);
            if (firstInvalid == null) firstInvalid = chipGroupCategory;
        }

        if (firstInvalid != null) {
            firstInvalid.getParent().requestChildFocus(firstInvalid, firstInvalid);
            if (firstInvalid instanceof EditText) firstInvalid.requestFocus();
            return;
        }

        // Simpan gambar baru (kalau ada) ke penyimpanan internal app
        String coverToSave = imagePath;
        String newFile = null;
        if (pendingBitmap != null) {
            newFile = CoverUtils.save(getFilesDir(), pendingBitmap);
            if (newFile == null) {
                Toast.makeText(this, "Gagal menyimpan gambar", Toast.LENGTH_SHORT).show();
                return;
            }
            coverToSave = newFile;
        }

        if (isEditMode && existingProduct != null) {
            String oldCover = existingProduct.getCoverUrl();
            existingProduct.setTitle(title);
            existingProduct.setCoverUrl(coverToSave);
            existingProduct.setItchLink(itchLink);
            existingProduct.setDescription(desc);
            existingProduct.setCategoryId(selectedCategoryId);

            if (dbHelper.updateProduct(existingProduct)) {
                // cover lama tidak dipakai lagi -> hapus filenya
                if (oldCover != null && !oldCover.equals(coverToSave)) CoverUtils.delete(oldCover);
                Toast.makeText(this, "Game berhasil diperbarui!", Toast.LENGTH_SHORT).show();
                finish();
            } else {
                CoverUtils.delete(newFile);
                Toast.makeText(this, "Gagal memperbarui game", Toast.LENGTH_SHORT).show();
            }
        } else {
            Product newProduct = new Product(title, desc, coverToSave, selectedCategoryId, itchLink, sessionManager.getUserId());
            if (dbHelper.addProduct(newProduct)) {
                Toast.makeText(this, "Game berhasil ditambahkan!", Toast.LENGTH_SHORT).show();
                finish();
            } else {
                CoverUtils.delete(newFile);
                Toast.makeText(this, "Gagal menambahkan game", Toast.LENGTH_SHORT).show();
            }
        }
    }

    /** TextWatcher dengan method kosong supaya cukup override afterTextChanged. */
    private abstract static class SimpleWatcher implements TextWatcher {
        @Override public void beforeTextChanged(CharSequence s, int start, int count, int after) { }
        @Override public void onTextChanged(CharSequence s, int start, int before, int count) { }
    }
}
