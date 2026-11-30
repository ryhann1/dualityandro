package com.example.duality;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageButton;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import java.util.ArrayList;
import java.util.List;

public class CategoryAdapter extends RecyclerView.Adapter<CategoryAdapter.CategoryViewHolder> {

    public interface OnCategoryActionListener {
        void onEditCategory(Category category);
        void onDeleteCategory(Category category);
    }

    private List<Category> categoryList = new ArrayList<>();
    private final OnCategoryActionListener listener;

    public CategoryAdapter(OnCategoryActionListener listener) {
        this.listener = listener;
    }

    public void setCategoryList(List<Category> list) {
        this.categoryList = (list != null) ? list : new ArrayList<>();
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public CategoryViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_category, parent, false);
        return new CategoryViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull CategoryViewHolder holder, int position) {
        Category category = categoryList.get(position);
        holder.bind(category, listener);
    }

    @Override
    public int getItemCount() {
        return categoryList.size();
    }

    public static class CategoryViewHolder extends RecyclerView.ViewHolder {
        TextView tvName, tvDesc, tvCount;
        ImageButton btnEdit, btnDelete;

        public CategoryViewHolder(@NonNull View itemView) {
            super(itemView);
            tvName = itemView.findViewById(R.id.tv_category_name);
            tvDesc = itemView.findViewById(R.id.tv_category_desc);
            tvCount = itemView.findViewById(R.id.tv_product_count);
            btnEdit = itemView.findViewById(R.id.btn_edit_cat);
            btnDelete = itemView.findViewById(R.id.btn_delete_cat);
        }

        public void bind(Category category, OnCategoryActionListener listener) {
            tvName.setText(category.getName());
            tvDesc.setText(category.getDescription() != null ? category.getDescription() : "");
            tvCount.setText(category.getProductCount() + " Game");

            btnEdit.setOnClickListener(v -> {
                if (listener != null) listener.onEditCategory(category);
            });

            btnDelete.setOnClickListener(v -> {
                if (listener != null) listener.onDeleteCategory(category);
            });
        }
    }
}
