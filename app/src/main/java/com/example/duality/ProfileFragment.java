package com.example.duality;

import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AlertDialog;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.android.material.button.MaterialButton;

import java.util.List;

public class ProfileFragment extends Fragment implements ProductAdapter.OnProductClickListener {

    private ImageView imgAvatar;
    private TextView tvFullName, tvEmail, tvMyGamesTitle, tvMyGamesEmpty;
    private MaterialButton btnEditUser, btnManageCat;
    private RecyclerView rvMyGames;
    private ProductAdapter myGamesAdapter;

    private SessionManager sessionManager;
    private DatabaseHelper dbHelper;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_profile, container, false);

        if (getContext() != null) {
            sessionManager = new SessionManager(getContext());
            dbHelper = new DatabaseHelper(getContext());
        }

        imgAvatar = view.findViewById(R.id.img_profile_avatar);
        tvFullName = view.findViewById(R.id.tv_profile_fullname);
        tvEmail = view.findViewById(R.id.tv_profile_email);

        btnEditUser = view.findViewById(R.id.btn_profile_edit_user);
        btnManageCat = view.findViewById(R.id.btn_profile_manage_cat);

        tvMyGamesTitle = view.findViewById(R.id.tv_my_games_title);
        tvMyGamesEmpty = view.findViewById(R.id.tv_my_games_empty);
        rvMyGames = view.findViewById(R.id.rv_my_games);

        myGamesAdapter = new ProductAdapter(this);
        rvMyGames.setLayoutManager(new LinearLayoutManager(getContext()));
        rvMyGames.setAdapter(myGamesAdapter);

        btnEditUser.setOnClickListener(v -> {
            if (getContext() == null) return;
            if (sessionManager != null && !sessionManager.isLoggedIn()) {
                Toast.makeText(getContext(), "Silakan login terlebih dahulu.", Toast.LENGTH_LONG).show();
                Intent intent = new Intent(getContext(), LoginActivity.class);
                startActivity(intent);
                return;
            }
            startActivity(new Intent(getContext(), EditProfileActivity.class));
        });

        btnManageCat.setOnClickListener(v -> {
            if (getContext() == null) return;
            if (sessionManager != null && !sessionManager.isLoggedIn()) {
                Toast.makeText(getContext(), "Silakan login terlebih dahulu untuk mengelola kategori.", Toast.LENGTH_LONG).show();
                Intent intent = new Intent(getContext(), LoginActivity.class);
                startActivity(intent);
                return;
            }
            Intent intent = new Intent(getContext(), CategoryManageActivity.class);
            startActivity(intent);
        });

        return view;
    }

    @Override
    public void onResume() {
        super.onResume();
        loadProfileData();
    }

    private void loadProfileData() {
        if (sessionManager != null) {
            if (sessionManager.isLoggedIn()) {
                tvFullName.setText(sessionManager.getFullName());
                tvEmail.setText(sessionManager.getEmail());

                String avatarUrl = sessionManager.getProfileImage();
                if (avatarUrl != null && !avatarUrl.trim().isEmpty()) {
                    imgAvatar.setColorFilter(null);
                    imgAvatar.setImageTintList(null);
                    AvatarUtils.load(avatarUrl, imgAvatar);
                } else {
                    imgAvatar.setImageResource(R.drawable.ic_user);
                    imgAvatar.setColorFilter(getResources().getColor(R.color.electric_blue_light, null));
                }

                loadMyGames();
            } else {
                tvFullName.setText("Pengunjung (Mode Tamu)");
                tvEmail.setText("Belum masuk ke akun Duality");
                imgAvatar.setImageResource(R.drawable.ic_user);
                imgAvatar.setColorFilter(getResources().getColor(R.color.electric_blue_light, null));

                tvMyGamesTitle.setVisibility(View.GONE);
                rvMyGames.setVisibility(View.GONE);
                tvMyGamesEmpty.setVisibility(View.GONE);
            }
        }
    }

    private void loadMyGames() {
        if (dbHelper != null) {
            tvMyGamesTitle.setVisibility(View.VISIBLE);
            List<Product> products = dbHelper.getAllProducts();
            myGamesAdapter.setProductList(products);

            if (products.isEmpty()) {
                tvMyGamesEmpty.setVisibility(View.VISIBLE);
                rvMyGames.setVisibility(View.GONE);
            } else {
                tvMyGamesEmpty.setVisibility(View.GONE);
                rvMyGames.setVisibility(View.VISIBLE);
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
                        loadMyGames();
                    } else {
                        Toast.makeText(getContext(), "Gagal menghapus produk", Toast.LENGTH_SHORT).show();
                    }
                })
                .setNegativeButton(R.string.cancel, null)
                .show();
    }
}
