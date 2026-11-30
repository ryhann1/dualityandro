package com.example.duality;

import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.net.Uri;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.util.Patterns;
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

import java.io.InputStream;

/** Halaman penuh Edit Profil. Foto dipilih dari galeri lewat badge pensil. */
public class EditProfileActivity extends AppCompatActivity {

    private EditText etName, etEmail;
    private TextView tvNameError, tvEmailError, tvUsername, tvRemovePhoto;
    private ImageView imgAvatar;
    private MaterialButton btnSave, btnCancel;

    private DatabaseHelper dbHelper;
    private SessionManager sessionManager;
    private User currentUser;

    /** Path foto yang akan disimpan ("" = tanpa foto). */
    private String imagePath = "";
    /** Foto baru yang dipilih dari galeri tapi belum disimpan. */
    private Bitmap pendingBitmap = null;

    private final ActivityResultLauncher<String> pickImage =
            registerForActivityResult(new ActivityResultContracts.GetContent(), this::onImagePicked);

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_edit_profile);

        dbHelper = new DatabaseHelper(this);
        sessionManager = new SessionManager(this);

        if (!sessionManager.isLoggedIn()) {
            Toast.makeText(this, "Silakan login terlebih dahulu.", Toast.LENGTH_SHORT).show();
            finish();
            return;
        }

        currentUser = dbHelper.getUserById(sessionManager.getUserId());
        if (currentUser == null) {
            Toast.makeText(this, "Data pengguna tidak ditemukan", Toast.LENGTH_SHORT).show();
            finish();
            return;
        }

        ImageButton btnBack = findViewById(R.id.btn_edit_profile_back);
        etName = findViewById(R.id.et_edit_profile_fullname);
        etEmail = findViewById(R.id.et_edit_profile_email);
        tvNameError = findViewById(R.id.tv_edit_profile_name_error);
        tvEmailError = findViewById(R.id.tv_edit_profile_email_error);
        tvUsername = findViewById(R.id.tv_edit_profile_username);
        tvRemovePhoto = findViewById(R.id.tv_edit_profile_remove_photo);
        imgAvatar = findViewById(R.id.img_edit_profile_avatar);
        btnSave = findViewById(R.id.btn_save_edit_profile);
        btnCancel = findViewById(R.id.btn_cancel_edit_profile);

        btnBack.setOnClickListener(v -> finish());
        btnCancel.setOnClickListener(v -> finish());

        tvUsername.setText("@" + currentUser.getUsername());
        etName.setText(currentUser.getFullName());
        etEmail.setText(currentUser.getEmail());

        String image = currentUser.getProfileImage();
        if (image == null || image.isEmpty()) image = sessionManager.getProfileImage();
        imagePath = image != null ? image : "";
        showAvatar();

        etName.addTextChangedListener(new SimpleWatcher() {
            @Override public void afterTextChanged(Editable s) { clearError(etName, tvNameError); }
        });
        etEmail.addTextChangedListener(new SimpleWatcher() {
            @Override public void afterTextChanged(Editable s) { clearError(etEmail, tvEmailError); }
        });

        // Badge pensil + teks "Ubah foto" membuka galeri
        View.OnClickListener openGallery = v -> pickImage.launch("image/*");
        findViewById(R.id.btn_edit_avatar).setOnClickListener(openGallery);
        findViewById(R.id.tv_edit_profile_change_photo).setOnClickListener(openGallery);

        tvRemovePhoto.setOnClickListener(v -> {
            pendingBitmap = null;
            imagePath = "";
            showAvatar();
        });

        btnSave.setOnClickListener(v -> save());
    }

    private void onImagePicked(Uri uri) {
        if (uri == null) return;
        try {
            Bitmap bmp = decodeScaled(uri, 512);
            if (bmp == null) throw new IllegalStateException();
            pendingBitmap = bmp;
            showAvatar();
        } catch (Exception e) {
            Toast.makeText(this, "Gagal membuka gambar", Toast.LENGTH_SHORT).show();
        }
    }

    /** Decode gambar dari galeri dengan ukuran kecil agar hemat memori. */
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

    private void showAvatar() {
        boolean has = pendingBitmap != null || AvatarUtils.hasImage(imagePath);
        if (has) {
            imgAvatar.setColorFilter(null);
            imgAvatar.setPadding(0, 0, 0, 0);
            if (pendingBitmap != null) imgAvatar.setImageBitmap(pendingBitmap);
            else AvatarUtils.load(imagePath, imgAvatar);
        } else {
            int pad = (int) (28 * getResources().getDisplayMetrics().density);
            imgAvatar.setPadding(pad, pad, pad, pad);
            imgAvatar.setImageResource(R.drawable.ic_user);
            imgAvatar.setColorFilter(ContextCompat.getColor(this, R.color.electric_blue_light));
        }
        tvRemovePhoto.setVisibility(has ? View.VISIBLE : View.GONE);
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

    private void save() {
        String name = etName.getText().toString().trim();
        String email = etEmail.getText().toString().trim();

        boolean valid = true;
        if (name.isEmpty()) {
            showError(etName, tvNameError, "Nama lengkap tidak boleh kosong");
            valid = false;
        }
        if (email.isEmpty()) {
            showError(etEmail, tvEmailError, "Email tidak boleh kosong");
            valid = false;
        } else if (!Patterns.EMAIL_ADDRESS.matcher(email).matches()) {
            showError(etEmail, tvEmailError, "Format email tidak valid");
            valid = false;
        }
        if (!valid) return;

        String finalImage = imagePath;
        if (pendingBitmap != null) {
            String saved = AvatarUtils.save(getFilesDir(), currentUser.getId(), pendingBitmap);
            if (saved == null) {
                Toast.makeText(this, "Gagal menyimpan foto", Toast.LENGTH_SHORT).show();
                return;
            }
            finalImage = saved;
        }

        currentUser.setFullName(name);
        currentUser.setEmail(email);
        currentUser.setProfileImage(finalImage);

        if (dbHelper.updateUser(currentUser)) {
            sessionManager.updateProfileSession(name, email, finalImage);
            Toast.makeText(this, "Data diri berhasil diperbarui!", Toast.LENGTH_SHORT).show();
            finish();
        } else {
            showError(etEmail, tvEmailError, "Gagal menyimpan. Email mungkin sudah dipakai akun lain");
        }
    }

    private abstract static class SimpleWatcher implements TextWatcher {
        @Override public void beforeTextChanged(CharSequence s, int start, int count, int after) { }
        @Override public void onTextChanged(CharSequence s, int start, int before, int count) { }
    }
}
