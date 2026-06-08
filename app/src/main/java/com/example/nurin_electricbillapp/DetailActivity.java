package com.example.nurin_electricbillapp;

import android.database.Cursor;
import android.os.Bundle;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.SeekBar;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

public class DetailActivity extends AppCompatActivity {

    Spinner spinnerMonthDetail;
    EditText etUnitDetail;
    SeekBar seekRebateDetail;
    TextView tvRebateDetail, tvTotalDetail, tvFinalDetail;
    Button btnUpdate, btnDelete;

    DatabaseHelper databaseHelper;

    int recordId;
    int rebate = 0;
    double totalCharges = 0;
    double finalCost = 0;

    String[] months = {
            "January", "February", "March", "April", "May", "June",
            "July", "August", "September", "October", "November", "December"
    };

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_detail);

        databaseHelper = new DatabaseHelper(this);

        spinnerMonthDetail = findViewById(R.id.spinnerMonthDetail);
        etUnitDetail = findViewById(R.id.etUnitDetail);
        seekRebateDetail = findViewById(R.id.seekRebateDetail);
        tvRebateDetail = findViewById(R.id.tvRebateDetail);
        tvTotalDetail = findViewById(R.id.tvTotalDetail);
        tvFinalDetail = findViewById(R.id.tvFinalDetail);
        btnUpdate = findViewById(R.id.btnUpdate);
        btnDelete = findViewById(R.id.btnDelete);

        ArrayAdapter<String> adapter = new ArrayAdapter<>(
                this,
                android.R.layout.simple_spinner_item,
                months
        );
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spinnerMonthDetail.setAdapter(adapter);

        recordId = getIntent().getIntExtra("record_id", -1);

        loadRecord();

        seekRebateDetail.setOnSeekBarChangeListener(new SeekBar.OnSeekBarChangeListener() {
            @Override
            public void onProgressChanged(SeekBar seekBar, int progress, boolean fromUser) {
                rebate = progress;
                tvRebateDetail.setText("Rebate: " + rebate + "%");
                calculateBill();
            }

            @Override
            public void onStartTrackingTouch(SeekBar seekBar) { }

            @Override
            public void onStopTrackingTouch(SeekBar seekBar) { }
        });

        btnUpdate.setOnClickListener(v -> updateRecord());
        btnDelete.setOnClickListener(v -> deleteRecord());
    }

    private void loadRecord() {
        Cursor cursor = databaseHelper.getDataById(recordId);

        if (cursor.moveToFirst()) {
            String month = cursor.getString(1);
            int unit = cursor.getInt(2);
            totalCharges = cursor.getDouble(3);
            rebate = cursor.getInt(4);
            finalCost = cursor.getDouble(5);

            etUnitDetail.setText(String.valueOf(unit));
            seekRebateDetail.setProgress(rebate);
            tvRebateDetail.setText("Rebate: " + rebate + "%");
            showCosts();

            for (int i = 0; i < months.length; i++) {
                if (months[i].equals(month)) {
                    spinnerMonthDetail.setSelection(i);
                    break;
                }
            }
        }
    }

    // total charges for the given number of units
    private double chargesFor(int unit) {
        if (unit <= 200) {
            return unit * 0.218;
        } else if (unit <= 300) {
            return (200 * 0.218) + ((unit - 200) * 0.334);
        } else if (unit <= 600) {
            return (200 * 0.218) + (100 * 0.334) + ((unit - 300) * 0.516);
        } else {
            return (200 * 0.218) + (100 * 0.334) + (300 * 0.516) + ((unit - 600) * 0.546);
        }
    }

    // shows the total and final cost on screen
    private void showCosts() {
        tvTotalDetail.setText(String.format("Total Charges: RM %.2f", totalCharges));
        tvFinalDetail.setText(String.format("Final Cost: RM %.2f", finalCost));
    }

    private void calculateBill() {
        String unitText = etUnitDetail.getText().toString();
        if (unitText.isEmpty()) {
            return;
        }

        int unit = Integer.parseInt(unitText);
        if (unit < 1 || unit > 1000) {
            etUnitDetail.setError("Unit must be between 1 and 1000");
            return;
        }

        totalCharges = chargesFor(unit);
        finalCost = totalCharges - (totalCharges * rebate / 100.0);
        showCosts();
    }

    private void updateRecord() {
        String unitText = etUnitDetail.getText().toString();
        if (unitText.isEmpty()) {
            etUnitDetail.setError("Please enter electricity unit");
            return;
        }

        int unit = Integer.parseInt(unitText);
        if (unit < 1 || unit > 1000) {
            etUnitDetail.setError("Unit must be between 1 and 1000");
            return;
        }

        calculateBill();
        String month = spinnerMonthDetail.getSelectedItem().toString();

        boolean updated = databaseHelper.updateData(
                recordId, month, unit, totalCharges, rebate, finalCost);

        if (updated) {
            Toast.makeText(this, "Record updated successfully", Toast.LENGTH_SHORT).show();
            finish();
        } else {
            Toast.makeText(this, "Update failed", Toast.LENGTH_SHORT).show();
        }
    }

    private void deleteRecord() {
        boolean deleted = databaseHelper.deleteData(recordId);

        if (deleted) {
            Toast.makeText(this, "Record deleted successfully", Toast.LENGTH_SHORT).show();
            finish();
        } else {
            Toast.makeText(this, "Delete failed", Toast.LENGTH_SHORT).show();
        }
    }
}