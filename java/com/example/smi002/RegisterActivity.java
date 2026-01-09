package com.example.smi002;
//package com.example.myapp;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

public class RegisterActivity extends AppCompatActivity {

    EditText etUsername, etPassword, etFullname;
    Button btnRegister;
    DatabaseHelper db;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_register);

        db = new DatabaseHelper(this);
        etUsername = findViewById(R.id.etUsername);
        etPassword = findViewById(R.id.etPassword);
        etFullname = findViewById(R.id.etFullname);
        btnRegister = findViewById(R.id.btnRegister);

        btnRegister.setOnClickListener(v -> registerUser());
    }

    private void registerUser() {
//        String username = etUsername.getText().toString().trim();
//        String password = etPassword.getText().toString();
        String fullname = etFullname.getText().toString().trim();
//        String name = etName.getText().toString().trim();
        String username = etUsername.getText().toString().trim();
        String password = etPassword.getText().toString().trim();
        String notes = "user";

        if (username.isEmpty() || password.isEmpty()) {
            Toast.makeText(this, "الرجاء إدخال اسم المستخدم وكلمة المرور", Toast.LENGTH_SHORT).show();
            return;
        }

        if (db.userExists(username)) {
            Toast.makeText(this, "اسم المستخدم موجود مسبقاً", Toast.LENGTH_SHORT).show();
            return;
        }

//        boolean success = db.addUser(username, password, fullname);
        // إضافة المستخدم لقاعدة البيانات
        boolean success = db.addUser(fullname, username, password, false, notes);
        if (success) {
            Toast.makeText(this, "تم التسجيل بنجاح!", Toast.LENGTH_SHORT).show();
            startActivity(new Intent(this, LoginActivity.class));
            finish();
        } else {
            Toast.makeText(this, "حدث خطأ أثناء التسجيل", Toast.LENGTH_SHORT).show();
        }
    }
}
