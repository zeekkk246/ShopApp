package com.example.shopapp;

import android.content.Intent;
import android.os.Bundle;
import android.widget.ArrayAdapter;
import android.widget.EditText;
import android.widget.ListView;
import android.widget.Spinner;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import java.util.ArrayList;

public class SearchActivity extends AppCompatActivity {
    DatabaseHelper db;
    int uid;
    EditText etKeyword, etMin, etMax;
    Spinner spType;
    ArrayList<DatabaseHelper.Product> result = new ArrayList<>();
    ArrayAdapter<DatabaseHelper.Product> adapter;

    @Override
    protected void onCreate(Bundle b) {
        super.onCreate(b);
        setContentView(R.layout.activity_search);
        db = new DatabaseHelper(this);
        uid = getIntent().getIntExtra("uid", -1);

        etKeyword = findViewById(R.id.etKeyword);
        etMin = findViewById(R.id.etMin);
        etMax = findViewById(R.id.etMax);
        spType = findViewById(R.id.spType);
        ListView lv = findViewById(R.id.lvResult);

        spType.setAdapter(new ArrayAdapter<>(this, android.R.layout.simple_spinner_dropdown_item,
                new String[]{"All", "gadget", "fashion", "stationery"}));

        adapter = new ArrayAdapter<>(this, android.R.layout.simple_list_item_1, result);
        lv.setAdapter(adapter);

        lv.setOnItemClickListener((parent, view, pos, id) -> {
            DatabaseHelper.Product p = result.get(pos);
            boolean ok = db.addWishlist(uid, p.id);
            Toast.makeText(this, ok ? p.name + " masuk wishlist" : "Sudah ada di wishlist",
                    Toast.LENGTH_SHORT).show();
        });

        findViewById(R.id.btnSearch).setOnClickListener(v -> doSearch());

        findViewById(R.id.btnAddAll).setOnClickListener(v -> {
            for (DatabaseHelper.Product p : result) db.addWishlist(uid, p.id);
            Toast.makeText(this, "Semua hasil masuk wishlist", Toast.LENGTH_SHORT).show();
        });

        findViewById(R.id.btnLogout).setOnClickListener(v -> {
            startActivity(new Intent(this, LoginActivity.class));
            finish();
            Toast.makeText(this, "Berhasil logout", Toast.LENGTH_SHORT).show();
        });

        findViewById(R.id.btnWishlist).setOnClickListener(v -> {
            Intent i = new Intent(this, WishlistActivity.class);
            i.putExtra("uid", uid);
            startActivity(i);
        });

        doSearch();
    }

    private void doSearch() {
        result.clear();
        result.addAll(db.search(etKeyword.getText().toString().trim(),
                num(etMin), num(etMax), (String) spType.getSelectedItem()));
        adapter.notifyDataSetChanged();
    }

    private Integer num(EditText e) {
        String s = e.getText().toString().trim();
        return s.isEmpty() ? null : Integer.parseInt(s);
    }
}