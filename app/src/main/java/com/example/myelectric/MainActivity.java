package com.example.myelectric;

import android.content.Intent;
import android.os.Bundle;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.RadioButton;
import android.widget.RadioGroup;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.app.AppCompatDelegate;
import androidx.core.content.ContextCompat;

import java.util.Locale;

public class MainActivity extends AppCompatActivity {

    private Spinner spMonth;
    private EditText etUnits;
    private RadioGroup rgRebate;
    private TextView tvTotalCharges, tvFinalCost;
    private Button btnCalculate, btnViewHistory, btnAbout;
    private DatabaseHelper dbHelper;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        AppCompatDelegate.setDefaultNightMode(AppCompatDelegate.MODE_NIGHT_NO);
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        dbHelper = new DatabaseHelper(this);

        spMonth = findViewById(R.id.spMonth);
        etUnits = findViewById(R.id.etUnits);
        rgRebate = findViewById(R.id.rgRebate);
        tvTotalCharges = findViewById(R.id.tvTotalCharges);
        tvFinalCost = findViewById(R.id.tvFinalCost);
        btnCalculate = findViewById(R.id.btnCalculate);
        btnViewHistory = findViewById(R.id.btnViewHistory);
        btnAbout = findViewById(R.id.btnAbout);

        String[] months = {
                "January", "February", "March", "April",
                "May", "June", "July", "August",
                "September", "October", "November", "December"
        };
        ArrayAdapter<String> monthAdapter = new ArrayAdapter<>(this,
                android.R.layout.simple_spinner_item, months);
        monthAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spMonth.setAdapter(monthAdapter);

        rgRebate.setOnCheckedChangeListener((group, checkedId) -> updateChipColors(checkedId));

        btnCalculate.setOnClickListener(v -> calculateAndSave());

        btnViewHistory.setOnClickListener(v ->
                startActivity(new Intent(MainActivity.this, HistoryActivity.class)));

        btnAbout.setOnClickListener(v ->
                startActivity(new Intent(MainActivity.this, AboutActivity.class)));
    }

    private void updateChipColors(int checkedId) {
        int[] ids = {R.id.rb0, R.id.rb1, R.id.rb2, R.id.rb3, R.id.rb4, R.id.rb5};
        for (int id : ids) {
            RadioButton rb = findViewById(id);
            rb.setTextColor(ContextCompat.getColor(this,
                    id == checkedId ? R.color.electric_lime : R.color.text_muted));
        }
    }

    private int getSelectedRebate() {
        int checkedId = rgRebate.getCheckedRadioButtonId();
        if (checkedId == R.id.rb1) return 1;
        if (checkedId == R.id.rb2) return 2;
        if (checkedId == R.id.rb3) return 3;
        if (checkedId == R.id.rb4) return 4;
        if (checkedId == R.id.rb5) return 5;
        return 0;
    }

    private void calculateAndSave() {
        String unitStr = etUnits.getText().toString().trim();

        if (unitStr.isEmpty()) {
            etUnits.setError("Please enter electricity units used (kWh)");
            etUnits.requestFocus();
            return;
        }

        int units;
        try {
            units = Integer.parseInt(unitStr);
        } catch (NumberFormatException e) {
            etUnits.setError("Invalid number format");
            etUnits.requestFocus();
            return;
        }

        if (units < 1 || units > 1000) {
            etUnits.setError("Units must be between 1 and 1000 kWh");
            etUnits.requestFocus();
            return;
        }

        String selectedMonth = spMonth.getSelectedItem().toString();
        int rebate = getSelectedRebate();
        double totalCharges = BillCalculator.calculateTotalCharges(units);
        double finalCost = BillCalculator.calculateFinalCost(totalCharges, rebate);

        tvTotalCharges.setText(String.format(Locale.US, "RM %.2f", totalCharges));
        tvFinalCost.setText(String.format(Locale.US, "RM %.2f", finalCost));

        boolean inserted = dbHelper.insertBill(selectedMonth, units, totalCharges, rebate, finalCost);
        if (inserted) {
            Toast.makeText(this, "Bill calculated & saved to database!", Toast.LENGTH_SHORT).show();
        } else {
            Toast.makeText(this, "Failed to save bill record.", Toast.LENGTH_SHORT).show();
        }
    }
}