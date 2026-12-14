package com.example.shopapp;

import android.os.Bundle;
import android.widget.ArrayAdapter;
import android.widget.ListView;
import android.widget.Toast;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import java.util.ArrayList;

public class WishlistActivity extends AppCompatActivity {
    DatabaseHelper db;
    int uid;
    ArrayList<DatabaseHelper.Product> list = new ArrayList<>();
    ArrayAdapter<DatabaseHelper.Product> adapter;

    @Override
    protected void onCreate(Bundle b) {
        super.onCreate(b);
        setContentView(R.layout.activity_wishlist);
        db = new DatabaseHelper(this);
        uid = getIntent().getIntExtra("uid", -1);

        ListView lv = findViewById(R.id.lvWish);
        adapter = new ArrayAdapter<>(this, android.R.layout.simple_list_item_1, list);
        lv.setAdapter(adapter);
        refresh();

        lv.setOnItemClickListener((parent, view, pos, id) -> {
            DatabaseHelper.Product p = list.get(pos);
            new AlertDialog.Builder(this)
                    .setTitle("Hapus dari wishlist?")
                    .setMessage(p.name)
                    .setPositiveButton("Hapus", (d, w) -> {
                        db.removeWishlist(uid, p.id);
                        refresh();
                        Toast.makeText(this, p.name + " dihapus", Toast.LENGTH_SHORT).show();
                    })
                    .setNegativeButton("Batal", null)
                    .show();
        });
    }

    private void refresh() {
        list.clear();
        list.addAll(db.getWishlist(uid));
        adapter.notifyDataSetChanged();
    }
}