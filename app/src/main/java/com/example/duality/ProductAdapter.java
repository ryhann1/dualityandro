package com.example.duality;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageButton;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.google.android.material.button.MaterialButton;

import java.util.ArrayList;
import java.util.List;

public class ProductAdapter extends RecyclerView.Adapter<ProductAdapter.ProductViewHolder> {

    public interface OnProductClickListener {
        void onItemClick(Product product);
        void onOpenItchClick(Product product);
        void onEditClick(Product product);
        void onDeleteClick(Product product);
    }

    private List<Product> productList = new ArrayList<>();
    private final OnProductClickListener listener;

    public ProductAdapter(OnProductClickListener listener) {
        this.listener = listener;
    }

    public void setProductList(List<Product> list) {
        this.productList = (list != null) ? list : new ArrayList<>();
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public ProductViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_product, parent, false);
        return new ProductViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ProductViewHolder holder, int position) {
        Product product = productList.get(position);
        holder.bind(product, listener);
    }

    @Override
    public int getItemCount() {
        return productList.size();
    }

    public static class ProductViewHolder extends RecyclerView.ViewHolder {
        ImageView imgCover;
        TextView tvCategory, tvTitle, tvDescription;
        MaterialButton btnOpenItch;
        ImageButton btnEditProduct, btnDeleteProduct;

        public ProductViewHolder(@NonNull View itemView) {
            super(itemView);
            imgCover = itemView.findViewById(R.id.img_cover);
            tvCategory = itemView.findViewById(R.id.tv_category);
            tvTitle = itemView.findViewById(R.id.tv_title);
            tvDescription = itemView.findViewById(R.id.tv_description);
            btnOpenItch = itemView.findViewById(R.id.btn_open_itch);
            btnEditProduct = itemView.findViewById(R.id.btn_edit_product);
            btnDeleteProduct = itemView.findViewById(R.id.btn_delete_product);
        }

        public void bind(Product product, OnProductClickListener listener) {
            tvTitle.setText(product.getTitle());
            tvDescription.setText(product.getDescription());
            tvCategory.setText(product.getCategoryName() != null ? product.getCategoryName() : "Tanpa Kategori");

            ImageUtils.loadImage(product.getCoverUrl(), imgCover);

            itemView.setOnClickListener(v -> {
                if (listener != null) listener.onItemClick(product);
            });

            btnOpenItch.setOnClickListener(v -> {
                if (listener != null) listener.onOpenItchClick(product);
            });

            btnEditProduct.setOnClickListener(v -> {
                if (listener != null) listener.onEditClick(product);
            });

            btnDeleteProduct.setOnClickListener(v -> {
                if (listener != null) listener.onDeleteClick(product);
            });
        }
    }
}
