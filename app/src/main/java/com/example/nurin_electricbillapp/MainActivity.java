package com.example.nurin_electricbillapp;

import android.content.Intent;
import android.graphics.Color;
import android.os.Bundle;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageButton;
import android.widget.PopupMenu;
import android.widget.SeekBar;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

public class MainActivity extends AppCompatActivity {

    Spinner spinnerMonth;
    EditText etUnit;
    SeekBar seekRebate;
    TextView tvRebate, tvTotal, tvFinal;
    Button btnCalculate;
    ImageButton btnMenu;

    DatabaseHelper databaseHelper;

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
        setContentView(R.layout.activity_main);

        databaseHelper = new DatabaseHelper(this);

        btnMenu = findViewById(R.id.btnMenu);
        spinnerMonth = findViewById(R.id.spinnerMonth);
        etUnit = findViewById(R.id.etUnit);
        seekRebate = findViewById(R.id.seekRebate);
        tvRebate = findViewById(R.id.tvRebate);
        tvTotal = findViewById(R.id.tvTotal);
        tvFinal = findViewById(R.id.tvFinal);
        btnCalculate = findViewById(R.id.btnCalculate);

        setupMonthSpinner();
        setupMenu();
        setupRebateSlider();

        btnCalculate.setOnClickListener(v -> generateBill());
    }

    // spinner row
    private TextView styleRow(View row) {
        TextView textView = (TextView) row;
        textView.setTextColor(Color.BLACK);
        textView.setTextSize(16);
        return textView;
    }

    private void setupMonthSpinner() {
        ArrayAdapter<String> adapter = new ArrayAdapter<String>(
                this, android.R.layout.simple_spinner_item, months) {

            @Override
            public View getView(int position, View convertView, ViewGroup parent) {
                return styleRow(super.getView(position, convertView, parent));
            }

            @Override
            public View getDropDownView(int position, View convertView, ViewGroup parent) {
                return styleRow(super.getDropDownView(position, convertView, parent));
            }
        };

        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spinnerMonth.setAdapter(adapter);
    }

    private void setupMenu() {
        btnMenu.setOnClickListener(v -> {
            PopupMenu popupMenu = new PopupMenu(this, btnMenu);
            popupMenu.getMenu().add("History");
            popupMenu.getMenu().add("About");

            popupMenu.setOnMenuItemClickListener(item -> {
                String selectedItem = item.getTitle().toString();

                if (selectedItem.equals("History")) {
                    startActivity(new Intent(this, HistoryActivity.class));
                }
                if (selectedItem.equals("About")) {
                    startActivity(new Intent(this, AboutActivity.class));
                }
                return true;
            });

            popupMenu.show();
        });
    }

    private void setupRebateSlider() {
        seekRebate.setOnSeekBarChangeListener(new SeekBar.OnSeekBarChangeListener() {
            @Override
            public void onProgressChanged(SeekBar seekBar, int progress, boolean fromUser) {
                rebate = progress;
                tvRebate.setText("Rebate: " + rebate + "%");
            }

            @Override
            public void onStartTrackingTouch(SeekBar seekBar) { }

            @Override
            public void onStopTrackingTouch(SeekBar seekBar) { }
        });
    }

    private void generateBill() {
        String unitText = etUnit.getText().toString();
        if (unitText.isEmpty()) {
            etUnit.setError("Please enter electricity unit");
            return;
        }

        int unit = Integer.parseInt(unitText);
        if (unit < 1 || unit > 1000) {
            etUnit.setError("Unit must be between 1 and 1000");
            return;
        }

        calculateCharges(unit);
        saveRecord(unit);
    }

    private void calculateCharges(int unit) {
        if (unit <= 200) {
            totalCharges = unit * 0.218;
        } else if (unit <= 300) {
            totalCharges = (200 * 0.218) + ((unit - 200) * 0.334);
        } else if (unit <= 600) {
            totalCharges = (200 * 0.218) + (100 * 0.334) + ((unit - 300) * 0.516);
        } else {
            totalCharges = (200 * 0.218) + (100 * 0.334) + (300 * 0.516) + ((unit - 600) * 0.546);
        }

        finalCost = totalCharges - (totalCharges * rebate / 100.0);

        tvTotal.setText(String.format("Total Charges: RM %.2f", totalCharges));
        tvFinal.setText(String.format("Final Cost: RM %.2f", finalCost));
    }

    private void saveRecord(int unit) {
        String month = spinnerMonth.getSelectedItem().toString();

        boolean inserted = databaseHelper.insertData(
                month, unit, totalCharges, rebate, finalCost);

        if (inserted) {
            Toast.makeText(this, "Bill generated and saved successfully", Toast.LENGTH_SHORT).show();
        } else {
            Toast.makeText(this, "Failed to save bill", Toast.LENGTH_SHORT).show();
        }
    }
}