package com.example.duality;

import java.io.Serializable;

public class Product implements Serializable {
    private int id;
    private String title;
    private String description;
    private String coverUrl;
    private int categoryId;
    private String categoryName;
    private String itchLink;
    private int userId;
    private String createdAt;

    public Product() {}

    public Product(int id, String title, String description, String coverUrl, int categoryId, String categoryName, String itchLink, int userId, String createdAt) {
        this.id = id;
        this.title = title;
        this.description = description;
        this.coverUrl = coverUrl;
        this.categoryId = categoryId;
        this.categoryName = categoryName;
        this.itchLink = itchLink;
        this.userId = userId;
        this.createdAt = createdAt;
    }

    public Product(String title, String description, String coverUrl, int categoryId, String itchLink, int userId) {
        this.title = title;
        this.description = description;
        this.coverUrl = coverUrl;
        this.categoryId = categoryId;
        this.itchLink = itchLink;
        this.userId = userId;
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public String getCoverUrl() {
        return coverUrl;
    }

    public void setCoverUrl(String coverUrl) {
        this.coverUrl = coverUrl;
    }

    public int getCategoryId() {
        return categoryId;
    }

    public void setCategoryId(int categoryId) {
        this.categoryId = categoryId;
    }

    public String getCategoryName() {
        return categoryName;
    }

    public void setCategoryName(String categoryName) {
        this.categoryName = categoryName;
    }

    public String getItchLink() {
        return itchLink;
    }

    public void setItchLink(String itchLink) {
        this.itchLink = itchLink;
    }

    public int getUserId() {
        return userId;
    }

    public void setUserId(int userId) {
        this.userId = userId;
    }

    public String getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(String createdAt) {
        this.createdAt = createdAt;
    }
}
