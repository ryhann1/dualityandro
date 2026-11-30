package com.example.duality;

import android.content.Intent;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.EditText;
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

public class CategoryFragment extends Fragment implements CategoryAdapter.OnCategoryActionListener {

    private RecyclerView rvCategories;
    private TextView tvEmpty;
    private View btnAddCategory;
    private CategoryAdapter categoryAdapter;
    private DatabaseHelper dbHelper;
    private SessionManager sessionManager;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_category, container, false);

        if (getContext() != null) {
            dbHelper = new DatabaseHelper(getContext());
            sessionManager = new SessionManager(getContext());
        }

        rvCategories = view.findViewById(R.id.rv_categories);
        tvEmpty = view.findViewById(R.id.tv_category_empty);
        btnAddCategory = view.findViewById(R.id.btn_add_category);

        categoryAdapter = new CategoryAdapter(this);
        rvCategories.setLayoutManager(new LinearLayoutManager(getContext()));
        rvCategories.setAdapter(categoryAdapter);

        btnAddCategory.setOnClickListener(v -> {
            if (sessionManager != null && !sessionManager.isLoggedIn()) {
                Toast.makeText(getContext(), "Fitur Tambah Kategori hanya dapat digunakan oleh pengguna yang sudah login.", Toast.LENGTH_LONG).show();
                Intent intent = new Intent(getContext(), LoginActivity.class);
                startActivity(intent);
                return;
            }
            startActivity(new Intent(getContext(), AddEditCategoryActivity.class));
        });

        return view;
    }

    @Override
    public void onResume() {
        super.onResume();
        loadCategories();
    }

    private void loadCategories() {
        if (dbHelper != null) {
            List<Category> categoryList = dbHelper.getAllCategories();
            categoryAdapter.setCategoryList(categoryList);

            if (categoryList.isEmpty()) {
                tvEmpty.setVisibility(View.VISIBLE);
                rvCategories.setVisibility(View.GONE);
            } else {
                tvEmpty.setVisibility(View.GONE);
                rvCategories.setVisibility(View.VISIBLE);
            }
        }
    }

    @Override
    public void onEditCategory(Category category) {
        if (sessionManager != null && !sessionManager.isLoggedIn()) {
            Toast.makeText(getContext(), "Fitur Edit Kategori hanya dapat digunakan oleh pengguna yang sudah login.", Toast.LENGTH_LONG).show();
            Intent intent = new Intent(getContext(), LoginActivity.class);
            startActivity(intent);
            return;
        }
        Intent editIntent = new Intent(getContext(), AddEditCategoryActivity.class);
        editIntent.putExtra("category_id", category.getId());
        startActivity(editIntent);
    }

    @Override
    public void onDeleteCategory(Category category) {
        if (getContext() == null) return;
        if (sessionManager != null && !sessionManager.isLoggedIn()) {
            Toast.makeText(getContext(), "Fitur Hapus Kategori hanya dapat digunakan oleh pengguna yang sudah login.", Toast.LENGTH_LONG).show();
            Intent intent = new Intent(getContext(), LoginActivity.class);
            startActivity(intent);
            return;
        }

        new AlertDialog.Builder(getContext())
                .setTitle(R.string.confirm_delete_title)
                .setMessage("Yakin ingin menghapus kategori \"" + category.getName() + "\"?")
                .setPositiveButton(R.string.delete, (dialog, which) -> {
                    boolean success = dbHelper.deleteCategory(category.getId());
                    if (success) {
                        Toast.makeText(getContext(), "Kategori berhasil dihapus", Toast.LENGTH_SHORT).show();
                        loadCategories();
                    } else {
                        Toast.makeText(getContext(), "Gagal menghapus kategori", Toast.LENGTH_SHORT).show();
                    }
                })
                .setNegativeButton(R.string.cancel, null)
                .show();
    }
}
