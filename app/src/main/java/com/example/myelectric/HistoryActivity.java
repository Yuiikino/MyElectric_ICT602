package com.example.myelectric;

import android.content.Intent;
import android.database.Cursor;
import android.os.Bundle;
import android.widget.ArrayAdapter;
import android.widget.ListView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import java.util.ArrayList;
import java.util.Locale;

public class HistoryActivity extends AppCompatActivity {

    private ListView lvBills;
    private DatabaseHelper dbHelper;
    private ArrayList<Integer> billIds;
    private ArrayList<String> displayList;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_history);

        if (getSupportActionBar() != null) {
            getSupportActionBar().setTitle("Saved Bills");
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
        }

        lvBills = findViewById(R.id.lvBills);
        dbHelper = new DatabaseHelper(this);
        billIds = new ArrayList<>();
        displayList = new ArrayList<>();

        lvBills.setOnItemClickListener((parent, view, position, id) -> {
            int selectedBillId = billIds.get(position);
            Intent intent = new Intent(HistoryActivity.this, DetailActivity.class);
            intent.putExtra("BILL_ID", selectedBillId);
            startActivity(intent);
        });
    }

    @Override
    protected void onResume() {
        super.onResume();
        loadBills();
    }

    private void loadBills() {
        billIds.clear();
        displayList.clear();

        Cursor cursor = dbHelper.getAllBills();
        if (cursor.getCount() == 0) {
            Toast.makeText(this, "No saved bills found.", Toast.LENGTH_SHORT).show();
        } else {
            while (cursor.moveToNext()) {
                int id = cursor.getInt(cursor.getColumnIndexOrThrow(DatabaseHelper.COL_ID));
                String month = cursor.getString(cursor.getColumnIndexOrThrow(DatabaseHelper.COL_MONTH));
                double finalCost = cursor.getDouble(cursor.getColumnIndexOrThrow(DatabaseHelper.COL_FINAL));

                billIds.add(id);
                // Papar Month dan Final Cost sahaja mengikut syarat tugasan
                displayList.add(String.format(Locale.US, "%s  —  RM %.2f", month, finalCost));
            }
        }
        cursor.close();

        ArrayAdapter<String> adapter = new ArrayAdapter<>(this,
                android.R.layout.simple_list_item_1, displayList);
        lvBills.setAdapter(adapter);
    }

    @Override
    public boolean onSupportNavigateUp() {
        finish();
        return true;
    }
}