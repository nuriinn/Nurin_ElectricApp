package com.example.nurin_electricbillapp;

import android.content.Intent;
import android.database.Cursor;
import android.graphics.Color;
import android.os.Bundle;
import android.widget.ArrayAdapter;
import android.widget.ImageButton;
import android.widget.ListView;
import android.widget.PopupMenu;
import android.widget.TextView;
import android.view.View;
import android.view.ViewGroup;

import androidx.appcompat.app.AppCompatActivity;

import java.util.ArrayList;

public class HistoryActivity extends AppCompatActivity {

    ListView listViewBills;
    ImageButton btnMenuHistory;
    DatabaseHelper databaseHelper;

    ArrayList<String> billList;
    ArrayList<Integer> idList;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_history);

        listViewBills = findViewById(R.id.listViewBills);
        btnMenuHistory = findViewById(R.id.btnMenuHistory);

        databaseHelper = new DatabaseHelper(this);

        loadData();

        btnMenuHistory.setOnClickListener(v -> {
            PopupMenu popupMenu = new PopupMenu(this, btnMenuHistory);
            popupMenu.getMenu().add("Home");
            popupMenu.getMenu().add("About");

            popupMenu.setOnMenuItemClickListener(item -> {
                String selectedItem = item.getTitle().toString();

                if (selectedItem.equals("Home")) {
                    startActivity(new Intent(this, MainActivity.class));
                }
                if (selectedItem.equals("About")) {
                    startActivity(new Intent(this, AboutActivity.class));
                }
                return true;
            });

            popupMenu.show();
        });

        listViewBills.setOnItemClickListener((parent, view, position, id) -> {
            Intent intent = new Intent(this, DetailActivity.class);
            intent.putExtra("record_id", idList.get(position));
            startActivity(intent);
        });
    }

    @Override
    protected void onResume() {
        super.onResume();
        loadData();
    }

    private void loadData() {
        billList = new ArrayList<>();
        idList = new ArrayList<>();

        Cursor cursor = databaseHelper.getAllData();

        while (cursor.moveToNext()) {
            int id = cursor.getInt(0);
            String month = cursor.getString(1);
            double finalCost = cursor.getDouble(5);

            idList.add(id);
            billList.add(month + "    -    RM " + String.format("%.2f", finalCost));
        }

        ArrayAdapter<String> adapter = new ArrayAdapter<String>(
                this, android.R.layout.simple_list_item_1, billList) {

            @Override
            public View getView(int position, View convertView, ViewGroup parent) {
                TextView view = (TextView) super.getView(position, convertView, parent);
                view.setTextColor(Color.BLACK);
                view.setTextSize(16);
                view.setPadding(20, 25, 20, 25);
                return view;
            }
        };

        listViewBills.setAdapter(adapter);
    }
}