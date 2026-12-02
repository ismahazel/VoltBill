package com.example.voltbill;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.ListView;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;

import com.google.android.material.appbar.MaterialToolbar;

import java.util.ArrayList;

public class HistoryActivity extends AppCompatActivity {

    public static final String EXTRA_BILL_ID = "extra_bill_id";

    private ListView listViewBills;
    private TextView tvEmptyState;
    private DatabaseHelper dbHelper;
    private ArrayList<BillRecord> billList;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_history);

        MaterialToolbar toolbar = findViewById(R.id.toolbarHistory);
        setSupportActionBar(toolbar);
        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
        }
        toolbar.setNavigationOnClickListener(v -> finish());

        dbHelper = new DatabaseHelper(this);
        listViewBills = findViewById(R.id.listViewBills);
        tvEmptyState = findViewById(R.id.tvEmptyState);

        listViewBills.setOnItemClickListener((parent, view, position, id) -> {
            BillRecord selected = billList.get(position);
            Intent intent = new Intent(HistoryActivity.this, DetailActivity.class);
            intent.putExtra(EXTRA_BILL_ID, selected.getId());
            startActivity(intent);
        });
    }

    @Override
    protected void onResume() {
        super.onResume();
        loadBills();
    }

    private void loadBills() {
        billList = dbHelper.getAllBills();
        if (billList.isEmpty()) {
            tvEmptyState.setVisibility(View.VISIBLE);
            listViewBills.setVisibility(View.GONE);
        } else {
            tvEmptyState.setVisibility(View.GONE);
            listViewBills.setVisibility(View.VISIBLE);
            BillAdapter adapter = new BillAdapter(this, billList);
            listViewBills.setAdapter(adapter);
        }
    }
}
