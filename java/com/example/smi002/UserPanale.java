package com.example.smi002;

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

public class UserPanale extends AppCompatActivity {

    TextView tvWelcome;

    Intent intent;
    Button btnItems,btnInvoices,btnLogout;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_user_panale);

        btnItems = findViewById(R.id.btnItemsId);
        btnInvoices = findViewById(R.id.btnInvoicesId);

        tvWelcome = findViewById(R.id.tvWelcomeId);
        btnLogout = findViewById(R.id.btnLogoutId);

        SharedPreferences sp = getSharedPreferences("app_prefs", MODE_PRIVATE);
        String username = sp.getString("logged_in_user", null);

        // Start btnItems
        btnItems.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                intent = new Intent(UserPanale.this, ItemsActivity.class);
                startActivity(intent);
            }
        });
        // End btnItems

        // Start btnInvoices
        btnInvoices.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                intent = new Intent(UserPanale.this, InvoicesActivity.class);
                startActivity(intent);
            }
        });
        // End btnInvoices

        // btn logout
        btnLogout.setOnClickListener(v -> {
            sp.edit().remove("logged_in_user").apply();
            startActivity(new Intent(UserPanale.this, LoginActivity.class));
            finish();
        });

//        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
//            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
//            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
//            return insets;
//        });
    }
}