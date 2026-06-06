package com.aqil.electricitybill;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.*;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;

public class DetailActivity extends AppCompatActivity {

    private TextView tvMonth, tvUnits, tvTotalCharges, tvRebate, tvFinalCost;
    private Button btnEdit, btnDelete, btnBack;
    private DatabaseHelper dbHelper;
    private int billId;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_detail);

        dbHelper = new DatabaseHelper(this);
        billId   = getIntent().getIntExtra("bill_id", -1);

        tvMonth        = findViewById(R.id.tvDetailMonth);
        tvUnits        = findViewById(R.id.tvDetailUnits);
        tvTotalCharges = findViewById(R.id.tvDetailTotalCharges);
        tvRebate       = findViewById(R.id.tvDetailRebate);
        tvFinalCost    = findViewById(R.id.tvDetailFinalCost);
        btnEdit        = findViewById(R.id.btnEdit);
        btnDelete      = findViewById(R.id.btnDelete);
        btnBack        = findViewById(R.id.btnBack);

        loadDetail();

        btnEdit.setOnClickListener(v -> showEditDialog());
        btnDelete.setOnClickListener(v -> confirmDelete());
        btnBack.setOnClickListener(v -> finish());
    }

    private void loadDetail() {
        if (billId == -1) { finish(); return; }
        String[] row = dbHelper.getBillById(billId);
        if (row == null) { finish(); return; }

        tvMonth.setText("Month: " + row[1]);
        tvUnits.setText("Units Used: " + row[2] + " kWh");
        tvRebate.setText("Rebate: " + row[3] + "%");
        tvTotalCharges.setText(String.format("Total Charges: RM %.2f", Double.parseDouble(row[4])));
        tvFinalCost.setText(String.format("Final Cost: RM %.2f", Double.parseDouble(row[5])));
    }

    // ── Edit Dialog ──────────────────────────────────────────────────
    private void showEditDialog() {
        String[] row = dbHelper.getBillById(billId);
        if (row == null) return;

        // Build an inline edit form
        LinearLayout layout = new LinearLayout(this);
        layout.setOrientation(LinearLayout.VERTICAL);
        layout.setPadding(48, 24, 48, 0);

        // Month spinner
        TextView lblMonth = new TextView(this);
        lblMonth.setText("Select Month:");
        layout.addView(lblMonth);

        Spinner spMonth = new Spinner(this);
        String[] months = {"January","February","March","April","May","June",
                "July","August","September","October","November","December"};
        ArrayAdapter<String> mAdapter = new ArrayAdapter<>(this,
                android.R.layout.simple_spinner_dropdown_item, months);
        spMonth.setAdapter(mAdapter);
        // Set current
        for (int i = 0; i < months.length; i++) {
            if (months[i].equals(row[1])) { spMonth.setSelection(i); break; }
        }
        layout.addView(spMonth);

        // Units
        TextView lblUnits = new TextView(this);
        lblUnits.setText("Units (kWh):");
        lblUnits.setPadding(0, 16, 0, 0);
        layout.addView(lblUnits);

        EditText etUnits = new EditText(this);
        etUnits.setInputType(android.text.InputType.TYPE_CLASS_NUMBER);
        etUnits.setText(row[2]);
        layout.addView(etUnits);

        // Rebate
        TextView lblRebate = new TextView(this);
        lblRebate.setText("Rebate (0-5%):");
        lblRebate.setPadding(0, 16, 0, 0);
        layout.addView(lblRebate);

        EditText etRebate = new EditText(this);
        etRebate.setInputType(android.text.InputType.TYPE_NUMBER_FLAG_DECIMAL | android.text.InputType.TYPE_CLASS_NUMBER);
        etRebate.setText(row[3]);
        layout.addView(etRebate);

        new AlertDialog.Builder(this)
                .setTitle("✏️ Edit Bill")
                .setView(layout)
                .setPositiveButton("Save", (dialog, which) -> {
                    String unitsStr  = etUnits.getText().toString().trim();
                    String rebateStr = etRebate.getText().toString().trim();

                    if (unitsStr.isEmpty()) {
                        Toast.makeText(this, "⚠️ Units cannot be empty!", Toast.LENGTH_SHORT).show();
                        return;
                    }

                    int units = Integer.parseInt(unitsStr);
                    double rebate = rebateStr.isEmpty() ? 0 : Double.parseDouble(rebateStr);

                    // Validate
                    if (units < 1 || units > 1000) {
                        Toast.makeText(this, "⚠️ Units must be between 1 and 1000!", Toast.LENGTH_SHORT).show();
                        return;
                    }
                    if (rebate < 0 || rebate > 5) {
                        Toast.makeText(this, "⚠️ Rebate must be between 0% and 5%!", Toast.LENGTH_SHORT).show();
                        return;
                    }

                    // Recalculate
                    double total;
                    if (units <= 200)      total = units * 0.218;
                    else if (units <= 300) total = 200*0.218 + (units-200)*0.334;
                    else if (units <= 600) total = 200*0.218 + 100*0.334 + (units-300)*0.516;
                    else                   total = 200*0.218 + 100*0.334 + 300*0.516 + (units-600)*0.546;

                    double finalCost = total - (total * rebate / 100.0);
                    String month = spMonth.getSelectedItem().toString();

                    dbHelper.updateBill(billId, month, units, rebate, total, finalCost);
                    Toast.makeText(this, "✅ Record updated!", Toast.LENGTH_SHORT).show();
                    loadDetail();
                })
                .setNegativeButton("Cancel", null)
                .show();
    }

    // ── Delete Confirmation ──────────────────────────────────────────
    private void confirmDelete() {
        new AlertDialog.Builder(this)
                .setTitle("🗑️ Delete Record")
                .setMessage("Are you sure you want to delete this bill record? This action cannot be undone.")
                .setPositiveButton("Delete", (dialog, which) -> {
                    dbHelper.deleteBill(billId);
                    Toast.makeText(this, "🗑️ Record deleted.", Toast.LENGTH_SHORT).show();
                    finish(); // Go back to history
                })
                .setNegativeButton("Cancel", null)
                .show();
    }
}