package com.example.smi002;

import android.annotation.SuppressLint;
import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.TextView;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

public class MainActivity extends AppCompatActivity {
    TextView tvWelcome;

    Intent intent;
    Button btnUsers,btnSuppliers,btnItems,btnInvoices,btnClients,btnUserPanale,btnLogout;

    @SuppressLint({"MissingInflatedId", "WrongViewCast"})
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_main);

        btnUsers = findViewById(R.id.btnUsersId);
        btnSuppliers = findViewById(R.id.btnSuppliersId);
        btnItems = findViewById(R.id.btnItemsId);
        btnInvoices = findViewById(R.id.btnInvoicesId);
        btnClients = findViewById(R.id.btnClientsId);
//        btnUserPanale = findViewById(R.id.btnUserPanaleId);

        tvWelcome = findViewById(R.id.tvWelcomeId);
        btnLogout = findViewById(R.id.btnLogoutId);

        SharedPreferences sp = getSharedPreferences("app_prefs", MODE_PRIVATE);
        String username = sp.getString("logged_in_user", null);

        if (username == null) {
            startActivity(new Intent(this, LoginActivity.class));
            finish();
            return;
        }



        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        // Start btnUsers
        btnUsers.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                intent = new Intent(MainActivity.this, UsersActivity.class);
                startActivity(intent);
            }
        });
        // End btnUsers

        // Start btnSuppliers
        btnSuppliers.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                intent = new Intent(MainActivity.this, SuppliersActivity.class);
                startActivity(intent);
            }
        });
        // End btnSuppliers

        // Start btnItems
        btnItems.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                intent = new Intent(MainActivity.this, ItemsActivity.class);
                startActivity(intent);
            }
        });
        // End btnItems

        // Start btnInvoices
        btnInvoices.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                intent = new Intent(MainActivity.this, InvoicesActivity.class);
                startActivity(intent);
            }
        });
        // End btnInvoices

        // Start btnClients
        btnClients.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                intent = new Intent(MainActivity.this, ClientsActivity.class);
                startActivity(intent);
            }
        });
        // End btnClients

        // Start bttnUserPanale
//        btnUserPanale.setOnClickListener(new View.OnClickListener() {
//            @Override
//            public void onClick(View v) {
//                intent = new Intent(MainActivity.this,UserPanale.class);
//                startActivity(intent);
//            }
//        });
        // End btnUserPanale

        // btn logout
        btnLogout.setOnClickListener(v -> {
            sp.edit().remove("logged_in_user").apply();
            startActivity(new Intent(MainActivity.this, LoginActivity.class));
            finish();
        });


    }
}