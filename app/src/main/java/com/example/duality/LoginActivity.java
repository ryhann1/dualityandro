package com.example.duality;

import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.google.android.material.button.MaterialButton;

public class LoginActivity extends AppCompatActivity {

    private EditText etIdentifier, etPassword;
    private MaterialButton btnLogin;
    private TextView tvGoToRegister;
    private DatabaseHelper dbHelper;
    private SessionManager sessionManager;
    private String pendingItchUrl = null;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_login);

        dbHelper = new DatabaseHelper(this);
        sessionManager = new SessionManager(this);

        if (getIntent() != null && getIntent().hasExtra("pending_itch_url")) {
            pendingItchUrl = getIntent().getStringExtra("pending_itch_url");
            Toast.makeText(this, "Silakan login terlebih dahulu untuk membuka link game.", Toast.LENGTH_LONG).show();
        }

        etIdentifier = findViewById(R.id.et_login_identifier);
        etPassword = findViewById(R.id.et_login_password);
        btnLogin = findViewById(R.id.btn_login);
        tvGoToRegister = findViewById(R.id.tv_go_to_register);

        btnLogin.setOnClickListener(v -> performLogin());

        tvGoToRegister.setOnClickListener(v -> {
            Intent intent = new Intent(LoginActivity.this, RegisterActivity.class);
            if (pendingItchUrl != null) {
                intent.putExtra("pending_itch_url", pendingItchUrl);
            }
            startActivity(intent);
        });
    }

    private void performLogin() {
        String identifier = etIdentifier.getText().toString().trim();
        String password = etPassword.getText().toString().trim();

        if (identifier.isEmpty()) {
            etIdentifier.setError("Email atau Username tidak boleh kosong");
            etIdentifier.requestFocus();
            return;
        }

        if (password.isEmpty()) {
            etPassword.setError("Kata sandi tidak boleh kosong");
            etPassword.requestFocus();
            return;
        }

        User user = dbHelper.checkUser(identifier, password);
        if (user != null) {
            sessionManager.createLoginSession(user);
            Toast.makeText(this, "Selamat datang, " + user.getFullName() + "!", Toast.LENGTH_SHORT).show();

            // If user logged in after clicking an itch.io link, open that link in browser now!
            if (pendingItchUrl != null && !pendingItchUrl.trim().isEmpty()) {
                String url = pendingItchUrl.trim();
                if (!url.startsWith("http://") && !url.startsWith("https://")) {
                    url = "https://" + url;
                }
                try {
                    Intent browserIntent = new Intent(Intent.ACTION_VIEW, Uri.parse(url));
                    startActivity(browserIntent);
                } catch (Exception e) {
                    Toast.makeText(this, "Gagal membuka link itch.io", Toast.LENGTH_SHORT).show();
                }
            }

            Intent intent = new Intent(LoginActivity.this, MainActivity.class);
            intent.setFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_SINGLE_TOP);
            startActivity(intent);
            finish();
        } else {
            Toast.makeText(this, "Email/Username atau Kata Sandi salah", Toast.LENGTH_LONG).show();
        }
    }
}
