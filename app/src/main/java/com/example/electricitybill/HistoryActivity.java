package com.aqil.electricitybill;

import android.content.Intent;
import android.os.Bundle;
import android.widget.*;
import androidx.appcompat.app.AppCompatActivity;
import java.util.List;

public class HistoryActivity extends AppCompatActivity {

    private ListView listView;
    private DatabaseHelper dbHelper;
    private List<String[]> billList;
    private BillAdapter adapter;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_history);

        dbHelper = new DatabaseHelper(this);
        listView = findViewById(R.id.listViewBills);

        loadData();

        // ── Click to view detail ─────────────────────────────────────
        listView.setOnItemClickListener((parent, view, position, id) -> {
            String[] row = billList.get(position);
            Intent intent = new Intent(this, DetailActivity.class);
            intent.putExtra("bill_id", Integer.parseInt(row[0]));
            startActivity(intent);
        });
    }

    @Override
    protected void onResume() {
        super.onResume();
        loadData(); // Refresh after edit/delete
    }

    private void loadData() {
        billList = dbHelper.getAllBills();
        adapter  = new BillAdapter(this, billList);
        listView.setAdapter(adapter);

        if (billList.isEmpty()) {
            Toast.makeText(this, "No records yet. Calculate and save a bill first.", Toast.LENGTH_LONG).show();
        }
    }
}