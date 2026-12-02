package com.example.voltbill;

import android.os.Bundle;
import android.widget.ArrayAdapter;
import android.widget.EditText;
import android.widget.SeekBar;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;

import com.google.android.material.appbar.MaterialToolbar;
import com.google.android.material.button.MaterialButton;

public class DetailActivity extends AppCompatActivity {

    private TextView tvDetailMonth;
    private TextView tvDetailUnit;
    private TextView tvDetailTotal;
    private TextView tvDetailRebate;
    private TextView tvDetailFinal;

    private Spinner spinnerEditMonth;
    private EditText etEditUnits;
    private SeekBar seekBarEditRebate;
    private TextView tvEditRebateValue;

    private DatabaseHelper dbHelper;
    private int billId;
    private int editRebate = 0;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_detail);

        MaterialToolbar toolbar = findViewById(R.id.toolbarDetail);
        setSupportActionBar(toolbar);
        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
        }
        toolbar.setNavigationOnClickListener(v -> finish());

        dbHelper = new DatabaseHelper(this);
        billId = getIntent().getIntExtra(HistoryActivity.EXTRA_BILL_ID, -1);

        tvDetailMonth = findViewById(R.id.tvDetailMonth);
        tvDetailUnit = findViewById(R.id.tvDetailUnit);
        tvDetailTotal = findViewById(R.id.tvDetailTotal);
        tvDetailRebate = findViewById(R.id.tvDetailRebate);
        tvDetailFinal = findViewById(R.id.tvDetailFinal);

        spinnerEditMonth = findViewById(R.id.spinnerEditMonth);
        etEditUnits = findViewById(R.id.etEditUnits);
        seekBarEditRebate = findViewById(R.id.seekBarEditRebate);
        tvEditRebateValue = findViewById(R.id.tvEditRebateValue);

        MaterialButton btnUpdate = findViewById(R.id.btnUpdateBill);
        MaterialButton btnDelete = findViewById(R.id.btnDeleteBill);

        ArrayAdapter<CharSequence> monthAdapter = ArrayAdapter.createFromResource(
                this,
                R.array.months_array,
                android.R.layout.simple_spinner_item
        );
        monthAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spinnerEditMonth.setAdapter(monthAdapter);

        seekBarEditRebate.setOnSeekBarChangeListener(new SeekBar.OnSeekBarChangeListener() {
            @Override
            public void onProgressChanged(SeekBar seekBar, int progress, boolean fromUser) {
                editRebate = progress;
                tvEditRebateValue.setText(progress + "%");
            }

            @Override
            public void onStartTrackingTouch(SeekBar seekBar) {}

            @Override
            public void onStopTrackingTouch(SeekBar seekBar) {}
        });

        loadBillDetails();

        btnUpdate.setOnClickListener(v -> updateCurrentBill());
        btnDelete.setOnClickListener(v -> confirmDelete());
    }

    private void loadBillDetails() {
        BillRecord record = dbHelper.getBillById(billId);
        if (record == null) {
            Toast.makeText(this, "Bill record not found.", Toast.LENGTH_SHORT).show();
            finish();
            return;
        }

        tvDetailMonth.setText(record.getMonth());
        tvDetailUnit.setText(record.getUnit() + " kWh");
        tvDetailTotal.setText(BillCalculator.formatRM(record.getTotalCharges()));
        tvDetailRebate.setText(record.getRebate() + "%");
        tvDetailFinal.setText(BillCalculator.formatRM(record.getFinalCost()));

        String[] months = getResources().getStringArray(R.array.months_array);
        for (int i = 0; i < months.length; i++) {
            if (months[i].equalsIgnoreCase(record.getMonth())) {
                spinnerEditMonth.setSelection(i);
                break;
            }
        }

        etEditUnits.setText(String.valueOf(record.getUnit()));
        editRebate = record.getRebate();
        seekBarEditRebate.setProgress(editRebate);
        tvEditRebateValue.setText(editRebate + "%");
    }

    private void updateCurrentBill() {
        String unitsStr = etEditUnits.getText().toString().trim();
        if (unitsStr.isEmpty()) {
            etEditUnits.setError("Please enter electricity units (1 - 1000 kWh)");
            etEditUnits.requestFocus();
            return;
        }

        int units;
        try {
            units = Integer.parseInt(unitsStr);
        } catch (NumberFormatException e) {
            etEditUnits.setError("Enter a valid whole number");
            etEditUnits.requestFocus();
            return;
        }

        if (units < 1 || units > 1000) {
            etEditUnits.setError("Units must be between 1 and 1000 kWh");
            etEditUnits.requestFocus();
            Toast.makeText(this, "Invalid range: enter 1 to 1000 kWh.", Toast.LENGTH_SHORT).show();
            return;
        }

        String month = spinnerEditMonth.getSelectedItem().toString();
        double totalCharges = BillCalculator.calculateTotalCharges(units);
        double finalCost = BillCalculator.calculateFinalCost(totalCharges, editRebate);

        int rows = dbHelper.updateBill(billId, month, units, totalCharges, editRebate, finalCost);
        if (rows > 0) {
            loadBillDetails();
            Toast.makeText(this, "Bill record updated successfully!", Toast.LENGTH_SHORT).show();
        } else {
            Toast.makeText(this, "Failed to update bill.", Toast.LENGTH_SHORT).show();
        }
    }

    private void confirmDelete() {
        new AlertDialog.Builder(this)
                .setTitle("Delete Bill Record")
                .setMessage("Are you sure you want to permanently delete this electricity bill record?")
                .setPositiveButton("Delete", (dialog, which) -> {
                    int rows = dbHelper.deleteBill(billId);
                    if (rows > 0) {
                        Toast.makeText(this, "Bill deleted.", Toast.LENGTH_SHORT).show();
                        finish();
                    } else {
                        Toast.makeText(this, "Failed to delete bill.", Toast.LENGTH_SHORT).show();
                    }
                })
                .setNegativeButton("Cancel", null)
                .show();
    }
}
