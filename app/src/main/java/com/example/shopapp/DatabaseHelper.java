package com.example.shopapp;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;
import java.util.ArrayList;

public class DatabaseHelper extends SQLiteOpenHelper {

    public static class Product {
        public int id, price;
        public String name, type;
        @Override
        public String toString() {
            return name + " (" + type + ")\nRp " + price;
        }
    }

    public DatabaseHelper(Context c) { super(c, "shop.db", null, 1); }

    @Override
    public void onCreate(SQLiteDatabase db) {
        db.execSQL("CREATE TABLE users(id INTEGER PRIMARY KEY AUTOINCREMENT, name TEXT, email TEXT UNIQUE, password TEXT)");
        db.execSQL("CREATE TABLE products(id INTEGER PRIMARY KEY AUTOINCREMENT, name TEXT, type TEXT, price INTEGER)");
        db.execSQL("CREATE TABLE wishlist(id INTEGER PRIMARY KEY AUTOINCREMENT, user_id INTEGER, product_id INTEGER, UNIQUE(user_id, product_id))");

        db.execSQL("INSERT INTO products(name,type,price) VALUES " +
                "('Kabel USB','gadget',3000)," +
                "('Earphone','gadget',5000)," +
                "('Phone Holder','gadget',8000)," +
                "('Smartwatch','gadget',95000)," +
                "('Powerbank','gadget',150000)," +
                "('Pulpen','stationery',1500)," +
                "('Buku Tulis','stationery',7000)," +
                "('Kaos Polos','fashion',9000)," +
                "('Jaket Hoodie','fashion',85000)," +
                "('Sepatu','fashion',250000)");
    }

    @Override
    public void onUpgrade(SQLiteDatabase db, int o, int n) {}

    public boolean register(String name, String email, String pass) {
        ContentValues v = new ContentValues();
        v.put("name", name);
        v.put("email", email);
        v.put("password", pass);
        return getWritableDatabase().insert("users", null, v) != -1; // false jika email sudah ada
    }

    public int login(String email, String pass) {
        Cursor c = getReadableDatabase().rawQuery(
                "SELECT id FROM users WHERE email=? AND password=?", new String[]{email, pass});
        int id = c.moveToFirst() ? c.getInt(0) : -1;
        c.close();
        return id;
    }

    public ArrayList<Product> search(String keyword, Integer min, Integer max, String type) {
        String sql = "SELECT id,name,type,price FROM products WHERE name LIKE ?";
        ArrayList<String> args = new ArrayList<>();
        args.add("%" + keyword + "%");
        if (min != null) { sql += " AND price >= ?"; args.add(String.valueOf(min)); }
        if (max != null) { sql += " AND price <= ?"; args.add(String.valueOf(max)); }
        if (!type.equals("All")) { sql += " AND type = ?"; args.add(type); }
        sql += " ORDER BY price";
        return read(getReadableDatabase().rawQuery(sql, args.toArray(new String[0])));
    }

    public boolean addWishlist(int userId, int productId) {
        ContentValues v = new ContentValues();
        v.put("user_id", userId);
        v.put("product_id", productId);
        return getWritableDatabase().insertWithOnConflict("wishlist", null, v,
                SQLiteDatabase.CONFLICT_IGNORE) != -1; // false jika sudah ada
    }

    public ArrayList<Product> getWishlist(int userId) {
        return read(getReadableDatabase().rawQuery(
                "SELECT p.id,p.name,p.type,p.price FROM products p " +
                        "JOIN wishlist w ON p.id=w.product_id WHERE w.user_id=?",
                new String[]{String.valueOf(userId)}));
    }

    public void removeWishlist(int userId, int productId) {
        getWritableDatabase().delete("wishlist", "user_id=? AND product_id=?",
                new String[]{String.valueOf(userId), String.valueOf(productId)});
    }

    private ArrayList<Product> read(Cursor c) {
        ArrayList<Product> list = new ArrayList<>();
        while (c.moveToNext()) {
            Product p = new Product();
            p.id = c.getInt(0);
            p.name = c.getString(1);
            p.type = c.getString(2);
            p.price = c.getInt(3);
            list.add(p);
        }
        c.close();
        return list;
    }
}