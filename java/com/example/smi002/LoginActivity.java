package com.example.smi002;
//package com.example.myapp;

import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

public class LoginActivity extends AppCompatActivity {

    EditText etUsername, etPassword;
    Button btnLogin, btnGoRegister;
    DatabaseHelper db;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_login);

        db = new DatabaseHelper(this);
        etUsername = findViewById(R.id.etUsernameLogin);
        etPassword = findViewById(R.id.etPasswordLogin);
        btnLogin = findViewById(R.id.btnLogin);
        btnGoRegister = findViewById(R.id.btnGoRegister);

        btnLogin.setOnClickListener(v -> login());
        btnGoRegister.setOnClickListener(v ->
                startActivity(new Intent(this, RegisterActivity.class)));
    }

    private void login() {
        String username = etUsername.getText().toString().trim();
        String password = etPassword.getText().toString();

        if (db.checkUser(username, password)) {
            SharedPreferences sp = getSharedPreferences("app_prefs", MODE_PRIVATE);
            sp.edit().putString("logged_in_user", username).apply();

            Toast.makeText(this, "تم تسجيل الدخول بنجاح", Toast.LENGTH_SHORT).show();
            startActivity(new Intent(this, MainActivity.class));
            // التوجيه حسب نوع المستخدم
            if (db.isAdmin(username)) {
                // مدير → MainActivity
                startActivity(new Intent(this, MainActivity.class));
            } else {
                // مستخدم عادي → UserPanelActivity
                startActivity(new Intent(this, UserPanale.class));
            }

            finish();
//            finish();
        } else {
            Toast.makeText(this, "اسم المستخدم أو كلمة المرور غير صحيحة", Toast.LENGTH_SHORT).show();
        }
    }
}
