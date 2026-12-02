package com.example.voltbill;

import android.content.Intent;
import android.os.Bundle;
import android.view.Menu;
import android.view.MenuItem;
import android.widget.ArrayAdapter;
import android.widget.EditText;
import android.widget.SeekBar;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.app.AppCompatDelegate;

import com.google.android.material.appbar.MaterialToolbar;
import com.google.android.material.button.MaterialButton;

public class MainActivity extends AppCompatActivity {

    private Spinner spinnerMonth;
    private EditText etUnits;
    private SeekBar seekBarRebate;
    private TextView tvRebateValue;
    private TextView tvTotalCharges;
    private TextView tvFinalCost;
    private TextView tvResultNote;

    private DatabaseHelper dbHelper;
    private int selectedRebate = 0;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        // Keep app in Light Mode as required for demonstration recording
        AppCompatDelegate.setDefaultNightMode(AppCompatDelegate.MODE_NIGHT_NO);
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        MaterialToolbar toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);

        dbHelper = new DatabaseHelper(this);

        spinnerMonth = findViewById(R.id.spinnerMonth);
        etUnits = findViewById(R.id.etUnits);
        seekBarRebate = findViewById(R.id.seekBarRebate);
        tvRebateValue = findViewById(R.id.tvRebateValue);
        tvTotalCharges = findViewById(R.id.tvTotalCharges);
        tvFinalCost = findViewById(R.id.tvFinalCost);
        tvResultNote = findViewById(R.id.tvResultNote);

        MaterialButton btnCalculate = findViewById(R.id.btnCalculate);
        MaterialButton btnReset = findViewById(R.id.btnReset);
        MaterialButton btnViewHistory = findViewById(R.id.btnViewHistory);

        ArrayAdapter<CharSequence> monthAdapter = ArrayAdapter.createFromResource(
                this,
                R.array.months_array,
                android.R.layout.simple_spinner_item
        );
        monthAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spinnerMonth.setAdapter(monthAdapter);

        seekBarRebate.setOnSeekBarChangeListener(new SeekBar.OnSeekBarChangeListener() {
            @Override
            public void onProgressChanged(SeekBar seekBar, int progress, boolean fromUser) {
                selectedRebate = progress;
                tvRebateValue.setText(progress + "%");
            }

            @Override
            public void onStartTrackingTouch(SeekBar seekBar) {}

            @Override
            public void onStopTrackingTouch(SeekBar seekBar) {}
        });

        btnCalculate.setOnClickListener(v -> calculateAndSaveBill());
        btnReset.setOnClickListener(v -> resetForm());
        btnViewHistory.setOnClickListener(v ->
                startActivity(new Intent(MainActivity.this, HistoryActivity.class))
        );
    }

    private void calculateAndSaveBill() {
        String unitsStr = etUnits.getText().toString().trim();

        if (unitsStr.isEmpty()) {
            etUnits.setError("Please enter electricity units used (1 - 1000 kWh)");
            etUnits.requestFocus();
            Toast.makeText(this, "Electricity unit field cannot be empty.", Toast.LENGTH_SHORT).show();
            return;
        }

        int units;
        try {
            units = Integer.parseInt(unitsStr);
        } catch (NumberFormatException e) {
            etUnits.setError("Enter a valid whole number");
            etUnits.requestFocus();
            Toast.makeText(this, "Please enter numbers only.", Toast.LENGTH_SHORT).show();
            return;
        }

        if (units < 1 || units > 1000) {
            etUnits.setError("Units must be between 1 and 1000 kWh");
            etUnits.requestFocus();
            Toast.makeText(this, "Invalid range: enter 1 to 1000 kWh.", Toast.LENGTH_SHORT).show();
            return;
        }

        String month = spinnerMonth.getSelectedItem().toString();
        double totalCharges = BillCalculator.calculateTotalCharges(units);
        double finalCost = BillCalculator.calculateFinalCost(totalCharges, selectedRebate);

        tvTotalCharges.setText(BillCalculator.formatRM(totalCharges));
        tvFinalCost.setText(BillCalculator.formatRM(finalCost));
        tvResultNote.setText("Saved for " + month + " (" + units + " kWh, " + selectedRebate + "% rebate)");

        long rowId = dbHelper.insertBill(month, units, totalCharges, selectedRebate, finalCost);
        if (rowId != -1) {
            Toast.makeText(this, "Bill for " + month + " calculated and saved!", Toast.LENGTH_SHORT).show();
        } else {
            Toast.makeText(this, "Error saving bill to database.", Toast.LENGTH_SHORT).show();
        }
    }

    private void resetForm() {
        spinnerMonth.setSelection(0);
        etUnits.setText("");
        etUnits.setError(null);
        seekBarRebate.setProgress(0);
        tvTotalCharges.setText("RM 0.00");
        tvFinalCost.setText("RM 0.00");
        tvResultNote.setText(getString(R.string.result_placeholder));
        Toast.makeText(this, "Form cleared.", Toast.LENGTH_SHORT).show();
    }

    @Override
    public boolean onCreateOptionsMenu(Menu menu) {
        getMenuInflater().inflate(R.menu.menu_main, menu);
        return true;
    }

    @Override
    public boolean onOptionsItemSelected(@NonNull MenuItem item) {
        int id = item.getItemId();
        if (id == R.id.action_history) {
            startActivity(new Intent(this, HistoryActivity.class));
            return true;
        } else if (id == R.id.action_about) {
            startActivity(new Intent(this, AboutActivity.class));
            return true;
        }
        return super.onOptionsItemSelected(item);
    }
}
