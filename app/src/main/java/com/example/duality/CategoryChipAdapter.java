package com.example.duality;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.core.content.ContextCompat;
import androidx.recyclerview.widget.RecyclerView;

import java.util.ArrayList;
import java.util.List;

public class CategoryChipAdapter extends RecyclerView.Adapter<CategoryChipAdapter.ChipViewHolder> {

    public interface OnCategoryChipSelectedListener {
        void onCategorySelected(int categoryId);
    }

    private List<Category> categoryList = new ArrayList<>();
    private int selectedCategoryId = 0; // 0 = All categories
    private final OnCategoryChipSelectedListener listener;

    public CategoryChipAdapter(OnCategoryChipSelectedListener listener) {
        this.listener = listener;
    }

    public void setCategories(List<Category> categories) {
        this.categoryList = new ArrayList<>();
        // Add "Semua Kategori" item at index 0
        this.categoryList.add(new Category(0, "Semua Kategori", ""));
        if (categories != null) {
            this.categoryList.addAll(categories);
        }
        notifyDataSetChanged();
    }

    public void setSelectedCategoryId(int id) {
        this.selectedCategoryId = id;
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public ChipViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_category_chip, parent, false);
        return new ChipViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ChipViewHolder holder, int position) {
        Category cat = categoryList.get(position);
        boolean isSelected = (cat.getId() == selectedCategoryId);
        holder.bind(cat, isSelected, listener);
    }

    @Override
    public int getItemCount() {
        return categoryList.size();
    }

    public static class ChipViewHolder extends RecyclerView.ViewHolder {
        TextView tvChip;

        public ChipViewHolder(@NonNull View itemView) {
            super(itemView);
            tvChip = itemView.findViewById(R.id.tv_chip_name);
        }

        public void bind(Category cat, boolean isSelected, OnCategoryChipSelectedListener listener) {
            tvChip.setText(cat.getName());

            if (isSelected) {
                tvChip.setBackgroundResource(R.drawable.bg_badge_blue);
                tvChip.setTextColor(ContextCompat.getColor(itemView.getContext(), R.color.white));
            } else {
                tvChip.setBackgroundResource(R.drawable.bg_badge_dark);
                tvChip.setTextColor(ContextCompat.getColor(itemView.getContext(), R.color.text_secondary));
            }

            itemView.setOnClickListener(v -> {
                if (listener != null) {
                    listener.onCategorySelected(cat.getId());
                }
            });
        }
    }
}
