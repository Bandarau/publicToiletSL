package com.myToilet;

import android.content.Intent;
import android.os.Bundle;
import android.widget.*;
import androidx.appcompat.app.AppCompatActivity;
import com.google.android.material.bottomnavigation.BottomNavigationView;

import java.util.ArrayList;
import java.util.List;

public class SearchActivity extends AppCompatActivity {

    private ListView searchList;
    private SearchView searchView;
    private BottomNavigationView bottomNavigationView;
    private ToiletDatabaseHelper dbHelper;
    private ArrayAdapter<String> adapter;
    private List<ToiletModel> toilets;
    private List<String> toiletNames;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_search);

        searchList = findViewById(R.id.search_results);
        searchView = findViewById(R.id.search_view);
        bottomNavigationView = findViewById(R.id.bottom_navigation);

        dbHelper = new ToiletDatabaseHelper(this);
        toilets = dbHelper.getAllToilets();

        // Extract only toilet names
        toiletNames = new ArrayList<>();
        for (ToiletModel toilet : toilets) {
            toiletNames.add(toilet.getName());
        }

        //  adapter
        adapter = new ArrayAdapter<>(this,
                android.R.layout.simple_list_item_1, toiletNames);
        searchList.setAdapter(adapter);

        // Filter list when text changes
        searchView.setOnQueryTextListener(new SearchView.OnQueryTextListener() {
            @Override
            public boolean onQueryTextSubmit(String query) {
                return false; // not used
            }

            @Override
            public boolean onQueryTextChange(String newText) {
                adapter.getFilter().filter(newText);
                return true;
            }
        });

        // Bottom navigation
        bottomNavigationView.setSelectedItemId(R.id.action_search);
        bottomNavigationView.setOnItemSelectedListener(item -> {
            int id = item.getItemId();
            if (id == R.id.action_home) {
                startActivity(new Intent(this, MapActivity.class));
            } else if (id == R.id.action_search) {
                return true; // already here
            } else if (id == R.id.action_categories) {
                startActivity(new Intent(this, RatePage.class));
            } else if (id == R.id.action_account) {
                startActivity(new Intent(this, UserAcc.class));
            }
            overridePendingTransition(0, 0);
            return true;
        });
    }
}
