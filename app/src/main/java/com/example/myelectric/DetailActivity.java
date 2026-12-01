package com.example.myelectric;

import android.database.Cursor;
import android.os.Bundle;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.RadioButton;
import android.widget.RadioGroup;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.ContextCompat;

import java.util.Arrays;
import java.util.Locale;

public class DetailActivity extends AppCompatActivity {

    private Spinner spEditMonth;
    private EditText etEditUnits;
    private RadioGroup rgEditRebate;
    private TextView tvDetailTotal, tvDetailFinal;
    private Button btnUpdate, btnDelete;

    private DatabaseHelper dbHelper;
    private int billId;
    private final String[] months = {
            "January", "February", "March", "April",
            "May", "June", "July", "August",
            "September", "October", "November", "December"
    };

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_detail);

        if (getSupportActionBar() != null) {
            getSupportActionBar().setTitle("Bill Details");
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
        }

        dbHelper = new DatabaseHelper(this);
        billId = getIntent().getIntExtra("BILL_ID", -1);

        spEditMonth = findViewById(R.id.spEditMonth);
        etEditUnits = findViewById(R.id.etEditUnits);
        rgEditRebate = findViewById(R.id.rgEditRebate);
        tvDetailTotal = findViewById(R.id.tvDetailTotal);
        tvDetailFinal = findViewById(R.id.tvDetailFinal);
        btnUpdate = findViewById(R.id.btnUpdate);
        btnDelete = findViewById(R.id.btnDelete);

        ArrayAdapter<String> adapter = new ArrayAdapter<>(this,
                android.R.layout.simple_spinner_item, months);
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spEditMonth.setAdapter(adapter);

        rgEditRebate.setOnCheckedChangeListener((group, checkedId) -> updateEditChipColors(checkedId));

        loadBillDetails();

        btnUpdate.setOnClickListener(v -> updateRecord());
        btnDelete.setOnClickListener(v -> confirmDelete());
    }

    private void updateEditChipColors(int checkedId) {
        int[] ids = {R.id.rbEdit0, R.id.rbEdit1, R.id.rbEdit2, R.id.rbEdit3, R.id.rbEdit4, R.id.rbEdit5};
        for (int id : ids) {
            RadioButton rb = findViewById(id);
            rb.setTextColor(ContextCompat.getColor(this,
                    id == checkedId ? R.color.electric_lime : R.color.text_muted));
        }
    }

    private void setSelectedRebate(int rebate) {
        int targetId;
        switch (rebate) {
            case 1: targetId = R.id.rbEdit1; break;
            case 2: targetId = R.id.rbEdit2; break;
            case 3: targetId = R.id.rbEdit3; break;
            case 4: targetId = R.id.rbEdit4; break;
            case 5: targetId = R.id.rbEdit5; break;
            default: targetId = R.id.rbEdit0; break;
        }
        rgEditRebate.check(targetId);
        updateEditChipColors(targetId);
    }

    private int getSelectedRebate() {
        int checkedId = rgEditRebate.getCheckedRadioButtonId();
        if (checkedId == R.id.rbEdit1) return 1;
        if (checkedId == R.id.rbEdit2) return 2;
        if (checkedId == R.id.rbEdit3) return 3;
        if (checkedId == R.id.rbEdit4) return 4;
        if (checkedId == R.id.rbEdit5) return 5;
        return 0;
    }

    private void loadBillDetails() {
        Cursor cursor = dbHelper.getBillById(billId);
        if (cursor.moveToFirst()) {
            String month = cursor.getString(cursor.getColumnIndexOrThrow(DatabaseHelper.COL_MONTH));
            int unit = cursor.getInt(cursor.getColumnIndexOrThrow(DatabaseHelper.COL_UNIT));
            double total = cursor.getDouble(cursor.getColumnIndexOrThrow(DatabaseHelper.COL_TOTAL));
            int rebate = (int) cursor.getDouble(cursor.getColumnIndexOrThrow(DatabaseHelper.COL_REBATE));
            double finalCost = cursor.getDouble(cursor.getColumnIndexOrThrow(DatabaseHelper.COL_FINAL));

            int monthIndex = Arrays.asList(months).indexOf(month);
            if (monthIndex >= 0) spEditMonth.setSelection(monthIndex);

            etEditUnits.setText(String.valueOf(unit));
            setSelectedRebate(rebate);

            tvDetailTotal.setText(String.format(Locale.US, "Total Charges: RM %.2f", total));
            tvDetailFinal.setText(String.format(Locale.US, "Final Cost: RM %.2f", finalCost));
        }
        cursor.close();
    }

    private void updateRecord() {
        String unitStr = etEditUnits.getText().toString().trim();
        if (unitStr.isEmpty()) {
            etEditUnits.setError("Enter electricity units");
            return;
        }

        int units = Integer.parseInt(unitStr);
        if (units < 1 || units > 1000) {
            etEditUnits.setError("Units must be between 1 and 1000 kWh");
            return;
        }

        String updatedMonth = spEditMonth.getSelectedItem().toString();
        int updatedRebate = getSelectedRebate();
        double newTotal = BillCalculator.calculateTotalCharges(units);
        double newFinal = BillCalculator.calculateFinalCost(newTotal, updatedRebate);

        boolean updated = dbHelper.updateBill(billId, updatedMonth, units, newTotal, updatedRebate, newFinal);
        if (updated) {
            tvDetailTotal.setText(String.format(Locale.US, "Total Charges: RM %.2f", newTotal));
            tvDetailFinal.setText(String.format(Locale.US, "Final Cost: RM %.2f", newFinal));
            Toast.makeText(this, "Record updated successfully!", Toast.LENGTH_SHORT).show();
        } else {
            Toast.makeText(this, "Failed to update record.", Toast.LENGTH_SHORT).show();
        }
    }

    private void confirmDelete() {
        new AlertDialog.Builder(this)
                .setTitle("Delete Bill Record")
                .setMessage("Are you sure you want to delete this record?")
                .setPositiveButton("Delete", (dialog, which) -> {
                    if (dbHelper.deleteBill(billId)) {
                        Toast.makeText(this, "Record deleted.", Toast.LENGTH_SHORT).show();
                        finish();
                    }
                })
                .setNegativeButton("Cancel", null)
                .show();
    }

    @Override
    public boolean onSupportNavigateUp() {
        finish();
        return true;
    }
}