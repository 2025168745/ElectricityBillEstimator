package com.aqil.electricitybill;

import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.view.Menu;
import android.view.MenuItem;
import android.widget.*;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.app.AppCompatDelegate;

public class MainActivity extends AppCompatActivity {

    private Spinner spinnerMonth;
    private SeekBar seekBarUnits;
    private TextView tvUnitsValue;
    private RadioGroup rgRebate;
    private RadioButton rb0, rb1, rb2, rb3, rb4, rb5;
    private Button btnCalculate, btnSave, btnHistory;
    private TextView tvTotalCharges, tvFinalCost, tvInstruction;

    private double lastTotalCharges = 0;
    private double lastFinalCost = 0;
    private boolean calculated = false;

    private DatabaseHelper dbHelper;

    private final String[] MONTHS = {
            "January", "February", "March", "April", "May", "June",
            "July", "August", "September", "October", "November", "December"
    };

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        // ── Apply saved theme BEFORE setContentView ──────────────────
        SharedPreferences prefs = getSharedPreferences("app_prefs", MODE_PRIVATE);
        boolean isDark = prefs.getBoolean("dark_mode", false);
        AppCompatDelegate.setDefaultNightMode(
                isDark ? AppCompatDelegate.MODE_NIGHT_YES : AppCompatDelegate.MODE_NIGHT_NO
        );

        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        dbHelper = new DatabaseHelper(this);

        spinnerMonth    = findViewById(R.id.spinnerMonth);
        seekBarUnits    = findViewById(R.id.seekBarUnits);
        tvUnitsValue    = findViewById(R.id.tvUnitsValue);
        rgRebate        = findViewById(R.id.rgRebate);
        rb0             = findViewById(R.id.rb0);
        rb1             = findViewById(R.id.rb1);
        rb2             = findViewById(R.id.rb2);
        rb3             = findViewById(R.id.rb3);
        rb4             = findViewById(R.id.rb4);
        rb5             = findViewById(R.id.rb5);
        btnCalculate    = findViewById(R.id.btnCalculate);
        btnSave         = findViewById(R.id.btnSave);
        btnHistory      = findViewById(R.id.btnHistory);
        tvTotalCharges  = findViewById(R.id.tvTotalCharges);
        tvFinalCost     = findViewById(R.id.tvFinalCost);
        tvInstruction   = findViewById(R.id.tvInstruction);

        ArrayAdapter<String> adapter = new ArrayAdapter<>(this,
                android.R.layout.simple_spinner_dropdown_item, MONTHS);
        spinnerMonth.setAdapter(adapter);

        seekBarUnits.setMax(999);
        seekBarUnits.setProgress(99);
        tvUnitsValue.setText("100 kWh");

        seekBarUnits.setOnSeekBarChangeListener(new SeekBar.OnSeekBarChangeListener() {
            @Override public void onProgressChanged(SeekBar sb, int progress, boolean fromUser) {
                tvUnitsValue.setText((progress + 1) + " kWh");
            }
            @Override public void onStartTrackingTouch(SeekBar sb) {}
            @Override public void onStopTrackingTouch(SeekBar sb) {}
        });

        rb0.setChecked(true);

        tvInstruction.setText("📌 How to use:\n1. Select a month\n2. Drag the slider to set kWh used (1–1000)\n3. Choose a rebate percentage\n4. Tap CALCULATE to see your bill\n5. Tap SAVE to store the result");

        btnCalculate.setOnClickListener(v -> calculateBill());
        btnSave.setOnClickListener(v -> saveBill());
        btnHistory.setOnClickListener(v ->
                startActivity(new Intent(this, HistoryActivity.class)));
    }

    private void calculateBill() {
        int units = seekBarUnits.getProgress() + 1;
        double rebatePct = getSelectedRebate();

        double total = 0;
        if (units <= 200) {
            total = units * 0.218;
        } else if (units <= 300) {
            total = 200 * 0.218 + (units - 200) * 0.334;
        } else if (units <= 600) {
            total = 200 * 0.218 + 100 * 0.334 + (units - 300) * 0.516;
        } else {
            total = 200 * 0.218 + 100 * 0.334 + 300 * 0.516 + (units - 600) * 0.546;
        }

        double finalCost = total - (total * rebatePct / 100.0);

        lastTotalCharges = total;
        lastFinalCost    = finalCost;
        calculated       = true;

        tvTotalCharges.setText(String.format("Total Charges: RM %.2f", total));
        tvFinalCost.setText(String.format("Final Cost (after %.0f%% rebate): RM %.2f", rebatePct, finalCost));

        Toast.makeText(this, "✅ Calculation done! Tap SAVE to store.", Toast.LENGTH_SHORT).show();
    }

    private double getSelectedRebate() {
        int id = rgRebate.getCheckedRadioButtonId();
        if (id == R.id.rb1) return 1;
        if (id == R.id.rb2) return 2;
        if (id == R.id.rb3) return 3;
        if (id == R.id.rb4) return 4;
        if (id == R.id.rb5) return 5;
        return 0;
    }

    private void saveBill() {
        if (!calculated) {
            Toast.makeText(this, "⚠️ Please calculate first before saving!", Toast.LENGTH_SHORT).show();
            return;
        }

        String month  = spinnerMonth.getSelectedItem().toString();
        int units     = seekBarUnits.getProgress() + 1;
        double rebate = getSelectedRebate();

        long id = dbHelper.insertBill(month, units, rebate, lastTotalCharges, lastFinalCost);
        if (id > 0) {
            Toast.makeText(this, "✅ Bill saved successfully!", Toast.LENGTH_SHORT).show();
            calculated = false;
            tvTotalCharges.setText("Total Charges: —");
            tvFinalCost.setText("Final Cost: —");
        } else {
            Toast.makeText(this, "❌ Failed to save. Try again.", Toast.LENGTH_SHORT).show();
        }
    }

    // ── Options menu with Dark Mode toggle ───────────────────────────
    @Override
    public boolean onCreateOptionsMenu(Menu menu) {
        SharedPreferences prefs = getSharedPreferences("app_prefs", MODE_PRIVATE);
        boolean isDark = prefs.getBoolean("dark_mode", false);

        // Toggle icon label changes based on current mode
        menu.add(0, 1, 0, isDark ? "☀️ Light Mode" : "🌙 Dark Mode");
        menu.add(0, 2, 1, "ℹ️ About");
        return true;
    }

    @Override
    public boolean onOptionsItemSelected(MenuItem item) {
        if (item.getItemId() == 1) {
            toggleDarkMode();
            return true;
        }
        if (item.getItemId() == 2) {
            startActivity(new Intent(this, AboutActivity.class));
            return true;
        }
        return super.onOptionsItemSelected(item);
    }

    private void toggleDarkMode() {
        SharedPreferences prefs = getSharedPreferences("app_prefs", MODE_PRIVATE);
        boolean isDark = prefs.getBoolean("dark_mode", false);

        // Flip the mode
        boolean newMode = !isDark;
        prefs.edit().putBoolean("dark_mode", newMode).apply();

        // Apply immediately — recreates the activity
        AppCompatDelegate.setDefaultNightMode(
                newMode ? AppCompatDelegate.MODE_NIGHT_YES : AppCompatDelegate.MODE_NIGHT_NO
        );
    }
}