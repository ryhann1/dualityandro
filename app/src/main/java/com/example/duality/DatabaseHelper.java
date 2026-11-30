package com.example.duality;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;

import java.util.ArrayList;
import java.util.List;

public class DatabaseHelper extends SQLiteOpenHelper {

    private static final String DATABASE_NAME = "duality_app.db";
    private static final int DATABASE_VERSION = 2;

    // Users Table
    private static final String TABLE_USERS = "users";
    private static final String KEY_USER_ID = "id";
    private static final String KEY_USER_NAME = "username";
    private static final String KEY_USER_EMAIL = "email";
    private static final String KEY_USER_PASSWORD = "password";
    private static final String KEY_USER_FULLNAME = "full_name";
    private static final String KEY_USER_PROFILE_IMAGE = "profile_image";

    // Categories Table
    private static final String TABLE_CATEGORIES = "categories";
    private static final String KEY_CAT_ID = "id";
    private static final String KEY_CAT_NAME = "name";
    private static final String KEY_CAT_DESC = "description";

    // Products Table
    private static final String TABLE_PRODUCTS = "products";
    private static final String KEY_PROD_ID = "id";
    private static final String KEY_PROD_TITLE = "title";
    private static final String KEY_PROD_DESC = "description";
    private static final String KEY_PROD_COVER = "cover_url";
    private static final String KEY_PROD_CAT_ID = "category_id";
    private static final String KEY_PROD_ITCH = "itch_link";
    private static final String KEY_PROD_USER_ID = "user_id";
    private static final String KEY_PROD_CREATED = "created_at";

    public DatabaseHelper(Context context) {
        super(context, DATABASE_NAME, null, DATABASE_VERSION);
    }

    @Override
    public void onCreate(SQLiteDatabase db) {
        String CREATE_USERS_TABLE = "CREATE TABLE " + TABLE_USERS + "("
                + KEY_USER_ID + " INTEGER PRIMARY KEY AUTOINCREMENT,"
                + KEY_USER_NAME + " TEXT UNIQUE,"
                + KEY_USER_EMAIL + " TEXT UNIQUE,"
                + KEY_USER_PASSWORD + " TEXT,"
                + KEY_USER_FULLNAME + " TEXT,"
                + KEY_USER_PROFILE_IMAGE + " TEXT" + ")";

        String CREATE_CATEGORIES_TABLE = "CREATE TABLE " + TABLE_CATEGORIES + "("
                + KEY_CAT_ID + " INTEGER PRIMARY KEY AUTOINCREMENT,"
                + KEY_CAT_NAME + " TEXT UNIQUE,"
                + KEY_CAT_DESC + " TEXT" + ")";

        String CREATE_PRODUCTS_TABLE = "CREATE TABLE " + TABLE_PRODUCTS + "("
                + KEY_PROD_ID + " INTEGER PRIMARY KEY AUTOINCREMENT,"
                + KEY_PROD_TITLE + " TEXT,"
                + KEY_PROD_DESC + " TEXT,"
                + KEY_PROD_COVER + " TEXT,"
                + KEY_PROD_CAT_ID + " INTEGER,"
                + KEY_PROD_ITCH + " TEXT,"
                + KEY_PROD_USER_ID + " INTEGER,"
                + KEY_PROD_CREATED + " DATETIME DEFAULT CURRENT_TIMESTAMP,"
                + "FOREIGN KEY(" + KEY_PROD_CAT_ID + ") REFERENCES " + TABLE_CATEGORIES + "(" + KEY_CAT_ID + ")" + ")";

        db.execSQL(CREATE_USERS_TABLE);
        db.execSQL(CREATE_CATEGORIES_TABLE);
        db.execSQL(CREATE_PRODUCTS_TABLE);

        seedInitialData(db);
    }

    @Override
    public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {
        // v1 -> v2: tambah kolom foto profil tanpa menghapus data yang sudah ada
        if (oldVersion < 2) {
            db.execSQL("ALTER TABLE " + TABLE_USERS + " ADD COLUMN " + KEY_USER_PROFILE_IMAGE + " TEXT");
        }
    }

    private void seedInitialData(SQLiteDatabase db) {
        // Seed default user
        ContentValues userValues = new ContentValues();
        userValues.put(KEY_USER_NAME, "user");
        userValues.put(KEY_USER_EMAIL, "user@duality.com");
        userValues.put(KEY_USER_PASSWORD, "user123");
        userValues.put(KEY_USER_FULLNAME, "Duality Player");
        long userId = db.insert(TABLE_USERS, null, userValues);

        // Seed default categories
        long cat1 = insertCategorySeed(db, "Action & Sci-Fi", "Game bertema masa depan dengan pertempuran intens dan aksi cepat.");
        long cat2 = insertCategorySeed(db, "Cyberpunk", "Dunia distopia modern penuh warna neon, peretasan, dan teknologi canggih.");
        long cat3 = insertCategorySeed(db, "RPG & Strategy", "Game petualangan eksplorasi karakter dan taktik strategi mendalam.");
        long cat4 = insertCategorySeed(db, "Indie & Arcade", "Karya game indie kreatif dengan mekanik unik dan keseruan instan.");

        // Seed default products
        insertProductSeed(db, "Duality Project",
                "Game aksi futuristik utama dari Duality Hub. Menggabungkan dunia paralel dengan mekanisme pergantian realitas secara real-time.",
                "https://images.unsplash.com/photo-1550745165-9bc0b252726f?w=600",
                (int) cat1, "https://itch.io", (int) userId);

        insertProductSeed(db, "Cyber Neon Tactics",
                "Taktikal pertempuran cybernetic di kota Megalopolis. Gunakan taktik meretas dan senjata energi untuk memenangkan pertempuran.",
                "https://images.unsplash.com/photo-1542751371-adc38448a05e?w=600",
                (int) cat2, "https://itch.io", (int) userId);

        insertProductSeed(db, "Echoes of Eternity",
                "RPG Sci-fi menjelajahi stasiun luar angkasa terlantar. Temukan rahasia kecerdasan buatan purba dan tentukan nasib peradaban.",
                "https://images.unsplash.com/photo-1511512578047-dfb367046420?w=600",
                (int) cat3, "https://itch.io", (int) userId);

        insertProductSeed(db, "Zero-G Runner",
                "Arcade fast-paced runner di ruang tanpa gravitasi. Hindari asteroid dan manfaatkan pendorong plasma untuk mencapai skor tertinggi.",
                "https://images.unsplash.com/photo-1618005182384-a83a8bd57fbe?w=600",
                (int) cat4, "https://itch.io", (int) userId);
    }

    private long insertCategorySeed(SQLiteDatabase db, String name, String desc) {
        ContentValues values = new ContentValues();
        values.put(KEY_CAT_NAME, name);
        values.put(KEY_CAT_DESC, desc);
        return db.insert(TABLE_CATEGORIES, null, values);
    }

    private void insertProductSeed(SQLiteDatabase db, String title, String desc, String coverUrl, int catId, String itchLink, int userId) {
        ContentValues values = new ContentValues();
        values.put(KEY_PROD_TITLE, title);
        values.put(KEY_PROD_DESC, desc);
        values.put(KEY_PROD_COVER, coverUrl);
        values.put(KEY_PROD_CAT_ID, catId);
        values.put(KEY_PROD_ITCH, itchLink);
        values.put(KEY_PROD_USER_ID, userId);
        db.insert(TABLE_PRODUCTS, null, values);
    }

    // --- USER CRUD ---

    public boolean registerUser(User user) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put(KEY_USER_NAME, user.getUsername());
        values.put(KEY_USER_EMAIL, user.getEmail());
        values.put(KEY_USER_PASSWORD, user.getPassword());
        values.put(KEY_USER_FULLNAME, user.getFullName());

        long result = db.insert(TABLE_USERS, null, values);
        return result != -1;
    }

    public boolean updateUser(User user) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put(KEY_USER_FULLNAME, user.getFullName());
        values.put(KEY_USER_EMAIL, user.getEmail());
        values.put(KEY_USER_PROFILE_IMAGE, user.getProfileImage());

        try {
            int result = db.update(TABLE_USERS, values, KEY_USER_ID + "=?",
                    new String[]{String.valueOf(user.getId())});
            return result > 0;
        } catch (android.database.sqlite.SQLiteConstraintException e) {
            // email sudah dipakai akun lain
            return false;
        }
    }

    public User getUserById(int userId) {
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = db.query(TABLE_USERS, null, KEY_USER_ID + "=?",
                new String[]{String.valueOf(userId)}, null, null, null);
        User user = null;
        if (cursor != null && cursor.moveToFirst()) {
            user = new User(
                    cursor.getInt(cursor.getColumnIndexOrThrow(KEY_USER_ID)),
                    cursor.getString(cursor.getColumnIndexOrThrow(KEY_USER_NAME)),
                    cursor.getString(cursor.getColumnIndexOrThrow(KEY_USER_EMAIL)),
                    cursor.getString(cursor.getColumnIndexOrThrow(KEY_USER_PASSWORD)),
                    cursor.getString(cursor.getColumnIndexOrThrow(KEY_USER_FULLNAME))
            );
            user.setProfileImage(cursor.getString(cursor.getColumnIndexOrThrow(KEY_USER_PROFILE_IMAGE)));
            cursor.close();
        }
        return user;
    }

    public User checkUser(String emailOrUsername, String password) {
        SQLiteDatabase db = this.getReadableDatabase();
        String selection = "(" + KEY_USER_EMAIL + " = ? OR " + KEY_USER_NAME + " = ?) AND " + KEY_USER_PASSWORD + " = ?";
        String[] selectionArgs = {emailOrUsername, emailOrUsername, password};

        Cursor cursor = db.query(TABLE_USERS, null, selection, selectionArgs, null, null, null);
        User user = null;
        if (cursor != null && cursor.moveToFirst()) {
            user = new User(
                    cursor.getInt(cursor.getColumnIndexOrThrow(KEY_USER_ID)),
                    cursor.getString(cursor.getColumnIndexOrThrow(KEY_USER_NAME)),
                    cursor.getString(cursor.getColumnIndexOrThrow(KEY_USER_EMAIL)),
                    cursor.getString(cursor.getColumnIndexOrThrow(KEY_USER_PASSWORD)),
                    cursor.getString(cursor.getColumnIndexOrThrow(KEY_USER_FULLNAME))
            );
            user.setProfileImage(cursor.getString(cursor.getColumnIndexOrThrow(KEY_USER_PROFILE_IMAGE)));
            cursor.close();
        }
        return user;
    }

    public boolean isUserExists(String email, String username) {
        SQLiteDatabase db = this.getReadableDatabase();
        String selection = KEY_USER_EMAIL + " = ? OR " + KEY_USER_NAME + " = ?";
        String[] selectionArgs = {email, username};

        Cursor cursor = db.query(TABLE_USERS, null, selection, selectionArgs, null, null, null);
        boolean exists = (cursor != null && cursor.getCount() > 0);
        if (cursor != null) cursor.close();
        return exists;
    }

    // --- CATEGORY CRUD ---

    public List<Category> getAllCategories() {
        List<Category> categoryList = new ArrayList<>();
        SQLiteDatabase db = this.getReadableDatabase();

        String selectQuery = "SELECT c.*, COUNT(p." + KEY_PROD_ID + ") as prod_count FROM "
                + TABLE_CATEGORIES + " c LEFT JOIN "
                + TABLE_PRODUCTS + " p ON c." + KEY_CAT_ID + " = p." + KEY_PROD_CAT_ID
                + " GROUP BY c." + KEY_CAT_ID + " ORDER BY c." + KEY_CAT_NAME + " ASC";

        Cursor cursor = db.rawQuery(selectQuery, null);
        if (cursor.moveToFirst()) {
            do {
                Category cat = new Category(
                        cursor.getInt(cursor.getColumnIndexOrThrow(KEY_CAT_ID)),
                        cursor.getString(cursor.getColumnIndexOrThrow(KEY_CAT_NAME)),
                        cursor.getString(cursor.getColumnIndexOrThrow(KEY_CAT_DESC))
                );
                cat.setProductCount(cursor.getInt(cursor.getColumnIndexOrThrow("prod_count")));
                categoryList.add(cat);
            } while (cursor.moveToNext());
        }
        cursor.close();
        return categoryList;
    }

    public Category getCategoryById(int categoryId) {
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = db.query(TABLE_CATEGORIES, null, KEY_CAT_ID + "=?",
                new String[]{String.valueOf(categoryId)}, null, null, null);

        Category cat = null;
        if (cursor != null && cursor.moveToFirst()) {
            cat = new Category(
                    cursor.getInt(cursor.getColumnIndexOrThrow(KEY_CAT_ID)),
                    cursor.getString(cursor.getColumnIndexOrThrow(KEY_CAT_NAME)),
                    cursor.getString(cursor.getColumnIndexOrThrow(KEY_CAT_DESC))
            );
            cursor.close();
        }
        return cat;
    }

    public boolean addCategory(Category category) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put(KEY_CAT_NAME, category.getName());
        values.put(KEY_CAT_DESC, category.getDescription());

        long result = db.insert(TABLE_CATEGORIES, null, values);
        return result != -1;
    }

    public boolean updateCategory(Category category) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put(KEY_CAT_NAME, category.getName());
        values.put(KEY_CAT_DESC, category.getDescription());

        int result = db.update(TABLE_CATEGORIES, values, KEY_CAT_ID + "=?",
                new String[]{String.valueOf(category.getId())});
        return result > 0;
    }

    public boolean deleteCategory(int categoryId) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put(KEY_PROD_CAT_ID, 0);
        db.update(TABLE_PRODUCTS, values, KEY_PROD_CAT_ID + "=?", new String[]{String.valueOf(categoryId)});

        int result = db.delete(TABLE_CATEGORIES, KEY_CAT_ID + "=?",
                new String[]{String.valueOf(categoryId)});
        return result > 0;
    }

    public int getCategoryCount() {
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = db.rawQuery("SELECT COUNT(*) FROM " + TABLE_CATEGORIES, null);
        int count = 0;
        if (cursor.moveToFirst()) {
            count = cursor.getInt(0);
        }
        cursor.close();
        return count;
    }

    // --- PRODUCT CRUD ---

    public List<Product> getAllProducts() {
        return getProductsFiltered(null, 0);
    }

    public List<Product> getProductsFiltered(String searchQuery, int categoryId) {
        List<Product> productList = new ArrayList<>();
        SQLiteDatabase db = this.getReadableDatabase();

        StringBuilder query = new StringBuilder(
                "SELECT p.*, c." + KEY_CAT_NAME + " as cat_name FROM "
                        + TABLE_PRODUCTS + " p LEFT JOIN "
                        + TABLE_CATEGORIES + " c ON p." + KEY_PROD_CAT_ID + " = c." + KEY_CAT_ID
                        + " WHERE 1=1 "
        );

        List<String> argsList = new ArrayList<>();

        if (searchQuery != null && !searchQuery.trim().isEmpty()) {
            query.append(" AND (p.").append(KEY_PROD_TITLE).append(" LIKE ? OR p.").append(KEY_PROD_DESC).append(" LIKE ?) ");
            String searchPattern = "%" + searchQuery.trim() + "%";
            argsList.add(searchPattern);
            argsList.add(searchPattern);
        }

        if (categoryId > 0) {
            query.append(" AND p.").append(KEY_PROD_CAT_ID).append(" = ? ");
            argsList.add(String.valueOf(categoryId));
        }

        query.append(" ORDER BY p.").append(KEY_PROD_ID).append(" DESC");

        String[] args = argsList.toArray(new String[0]);
        Cursor cursor = db.rawQuery(query.toString(), args);

        if (cursor.moveToFirst()) {
            do {
                Product product = new Product(
                        cursor.getInt(cursor.getColumnIndexOrThrow(KEY_PROD_ID)),
                        cursor.getString(cursor.getColumnIndexOrThrow(KEY_PROD_TITLE)),
                        cursor.getString(cursor.getColumnIndexOrThrow(KEY_PROD_DESC)),
                        cursor.getString(cursor.getColumnIndexOrThrow(KEY_PROD_COVER)),
                        cursor.getInt(cursor.getColumnIndexOrThrow(KEY_PROD_CAT_ID)),
                        cursor.getString(cursor.getColumnIndexOrThrow("cat_name")),
                        cursor.getString(cursor.getColumnIndexOrThrow(KEY_PROD_ITCH)),
                        cursor.getInt(cursor.getColumnIndexOrThrow(KEY_PROD_USER_ID)),
                        cursor.getString(cursor.getColumnIndexOrThrow(KEY_PROD_CREATED))
                );
                productList.add(product);
            } while (cursor.moveToNext());
        }
        cursor.close();
        return productList;
    }

    public Product getProductById(int productId) {
        SQLiteDatabase db = this.getReadableDatabase();
        String query = "SELECT p.*, c." + KEY_CAT_NAME + " as cat_name FROM "
                + TABLE_PRODUCTS + " p LEFT JOIN "
                + TABLE_CATEGORIES + " c ON p." + KEY_PROD_CAT_ID + " = c." + KEY_CAT_ID
                + " WHERE p." + KEY_PROD_ID + " = ?";

        Cursor cursor = db.rawQuery(query, new String[]{String.valueOf(productId)});
        Product product = null;
        if (cursor != null && cursor.moveToFirst()) {
            product = new Product(
                    cursor.getInt(cursor.getColumnIndexOrThrow(KEY_PROD_ID)),
                    cursor.getString(cursor.getColumnIndexOrThrow(KEY_PROD_TITLE)),
                    cursor.getString(cursor.getColumnIndexOrThrow(KEY_PROD_DESC)),
                    cursor.getString(cursor.getColumnIndexOrThrow(KEY_PROD_COVER)),
                    cursor.getInt(cursor.getColumnIndexOrThrow(KEY_PROD_CAT_ID)),
                    cursor.getString(cursor.getColumnIndexOrThrow("cat_name")),
                    cursor.getString(cursor.getColumnIndexOrThrow(KEY_PROD_ITCH)),
                    cursor.getInt(cursor.getColumnIndexOrThrow(KEY_PROD_USER_ID)),
                    cursor.getString(cursor.getColumnIndexOrThrow(KEY_PROD_CREATED))
            );
            cursor.close();
        }
        return product;
    }

    public boolean addProduct(Product product) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put(KEY_PROD_TITLE, product.getTitle());
        values.put(KEY_PROD_DESC, product.getDescription());
        values.put(KEY_PROD_COVER, product.getCoverUrl());
        values.put(KEY_PROD_CAT_ID, product.getCategoryId());
        values.put(KEY_PROD_ITCH, product.getItchLink());
        values.put(KEY_PROD_USER_ID, product.getUserId());

        long result = db.insert(TABLE_PRODUCTS, null, values);
        return result != -1;
    }

    public boolean updateProduct(Product product) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put(KEY_PROD_TITLE, product.getTitle());
        values.put(KEY_PROD_DESC, product.getDescription());
        values.put(KEY_PROD_COVER, product.getCoverUrl());
        values.put(KEY_PROD_CAT_ID, product.getCategoryId());
        values.put(KEY_PROD_ITCH, product.getItchLink());

        int result = db.update(TABLE_PRODUCTS, values, KEY_PROD_ID + "=?",
                new String[]{String.valueOf(product.getId())});
        return result > 0;
    }

    public boolean deleteProduct(int productId) {
        Product existing = getProductById(productId); // untuk membersihkan file cover lokal
        SQLiteDatabase db = this.getWritableDatabase();
        int result = db.delete(TABLE_PRODUCTS, KEY_PROD_ID + "=?",
                new String[]{String.valueOf(productId)});
        if (result > 0 && existing != null) CoverUtils.delete(existing.getCoverUrl());
        return result > 0;
    }

    public int getProductCount() {
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = db.rawQuery("SELECT COUNT(*) FROM " + TABLE_PRODUCTS, null);
        int count = 0;
        if (cursor.moveToFirst()) {
            count = cursor.getInt(0);
        }
        cursor.close();
        return count;
    }
}
