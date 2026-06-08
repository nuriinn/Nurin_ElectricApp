package com.example.nurin_electricbillapp;

import android.content.Intent;
import android.os.Bundle;
import android.text.method.LinkMovementMethod;
import android.widget.ImageButton;
import android.widget.PopupMenu;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;

public class AboutActivity extends AppCompatActivity {

    TextView tvGithub;
    ImageButton btnMenuAbout;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_about);

        tvGithub = findViewById(R.id.tvGithub);
        btnMenuAbout = findViewById(R.id.btnMenuAbout);

        tvGithub.setMovementMethod(LinkMovementMethod.getInstance());

        btnMenuAbout.setOnClickListener(v -> {
            PopupMenu popupMenu = new PopupMenu(AboutActivity.this, btnMenuAbout);

            popupMenu.getMenu().add("Home");
            popupMenu.getMenu().add("History");

            popupMenu.setOnMenuItemClickListener(item -> {
                String selectedItem = item.getTitle().toString();

                if (selectedItem.equals("Home")) {
                    startActivity(new Intent(AboutActivity.this, MainActivity.class));
                }

                if (selectedItem.equals("History")) {
                    startActivity(new Intent(AboutActivity.this, HistoryActivity.class));
                }

                return true;
            });

            popupMenu.show();
        });
    }
}