package com.example.smi002;

import android.annotation.SuppressLint;
import android.database.Cursor;
import android.graphics.Color;
import android.graphics.Typeface;
import android.os.Bundle;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.EditText;
import android.widget.RadioButton;
import android.widget.RadioGroup;
import android.widget.ScrollView;
import android.widget.TableLayout;
import android.widget.TableRow;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

public class UsersActivity extends AppCompatActivity {

    Button btnRegister,btnUpdate;
    EditText etName, etUsername, etPassword, etNotes;
    RadioButton rdbtnAdmin, rdbtnUser;
    DatabaseHelper db;
    int selectedUserId = -1;


    @SuppressLint("MissingInflatedId")
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_users);

        // ================================
        // ربط عناصر الواجهة
        // ================================
        db = new DatabaseHelper(this);
        etName = findViewById(R.id.etNameId);
        etUsername = findViewById(R.id.etUsernameId);
        etPassword = findViewById(R.id.etPasswordId);
        etNotes = findViewById(R.id.etNotesId);
        rdbtnAdmin = findViewById(R.id.rdbtnAdminId);
        rdbtnUser = findViewById(R.id.rdbtnUserId);
        btnRegister = findViewById(R.id.btnRegisterId);
        btnUpdate = findViewById(R.id.btnUpdateId);

        // حدث الضغط على زر التسجيل
        btnRegister.setOnClickListener(v -> registerUser());


        // عرض جميع المستخدمين عند فتح الصفحة
        showAllUser();

        // btnUpdateListener
        btnUpdate.setOnClickListener(v -> updateUser());

    }

    // دالة تسجيل المستخدم الجديد
    private void registerUser() {
        String name = etName.getText().toString().trim();
        String username = etUsername.getText().toString().trim();
        String password = etPassword.getText().toString().trim();
        String notes = etNotes.getText().toString().trim();

        // تحديد الصلاحية حسب اختيار المستخدم من RadioGroup
        RadioGroup radioGroup = findViewById(R.id.radioGroup1);
        int selectedId = radioGroup.getCheckedRadioButtonId();
        boolean isAdmin = selectedId == R.id.rdbtnAdminId; // true إذا المدير محدد

        // التحقق من وجود بيانات أساسية
        if (username.isEmpty() || password.isEmpty()) {
            Toast.makeText(this, "الرجاء إدخال اسم المستخدم وكلمة المرور", Toast.LENGTH_SHORT).show();
            return;
        }

        // التحقق من عدم تكرار اسم المستخدم
        if (db.userExists(username)) {
            Toast.makeText(this, "اسم المستخدم موجود مسبقاً", Toast.LENGTH_SHORT).show();
            return;
        }

        // إضافة المستخدم لقاعدة البيانات
        boolean success = db.addUser(name, username, password, isAdmin, notes);

        if (success) {
            Toast.makeText(this, "تم التسجيل بنجاح!", Toast.LENGTH_SHORT).show();

            // إعادة عرض جميع المستخدمين بعد الإضافة
            showAllUser();

            // مسح حقول الإدخال بعد التسجيل
            etName.setText("");
            etUsername.setText("");
            etPassword.setText("");
            etNotes.setText("");
        } else {
            Toast.makeText(this, "حدث خطأ أثناء التسجيل", Toast.LENGTH_SHORT).show();
        }
    }


    // دالة عرض جميع المستخدمين في جدول
    private void showAllUser() {
        Cursor result = db.getUserAll();

        // التحقق من وجود بيانات
        if (result == null || result.getCount() == 0) {
            Toast.makeText(UsersActivity.this, "لا توجد بيانات في قاعدة البيانات", Toast.LENGTH_SHORT).show();
            return;
        }

        // ربط عناصر الجدول والسكروول من الواجهة
        ScrollView dataScroll = findViewById(R.id.dataScrollId);
        TableLayout dataTable = findViewById(R.id.dataTableId);

        // إظهار الجدول
        dataScroll.setVisibility(View.VISIBLE);

        // مسح البيانات السابقة لعدم التكرار
        dataTable.removeAllViews();

        // إنشاء عنوان الأعمدة
        TableRow header = new TableRow(UsersActivity.this);
        header.setBackgroundColor(Color.parseColor("#DDDDDD"));

        String[] titles = {"م", "الاسم", "اسم المستخدم", "الصلاحية", "ملاحظات","حذف/تعديل"};

        for (String title : titles) {
            TextView h = new TextView(UsersActivity.this);
            h.setText(title);
            h.setPadding(16, 8, 16, 8);
            h.setTextSize(10);
            h.setTypeface(null, Typeface.BOLD);
            header.addView(h);
        }

        dataTable.addView(header);

        // تعبئة الصفوف بالبيانات من قاعدة البيانات
        while (result.moveToNext()) {
            TableRow row = new TableRow(UsersActivity.this);

            // get the id of user
            int userId = result.getInt(result.getColumnIndexOrThrow(DatabaseHelper.COL_USER_ID));

            // تحويل صلاحية الرقم إلى نص
            int validity = result.getInt(result.getColumnIndexOrThrow(DatabaseHelper.COL_USER_VALIDITY));
            String role = (validity == 1) ? "مدير" : "مستخدم";

            String[] data = {
                    result.getString(result.getColumnIndexOrThrow(DatabaseHelper.COL_USER_ID)),
                    result.getString(result.getColumnIndexOrThrow(DatabaseHelper.COL_USER_NAME)),
                    result.getString(result.getColumnIndexOrThrow(DatabaseHelper.COL_USER_USERNAME)),
//                    result.getString(result.getColumnIndexOrThrow(DatabaseHelper.COL_USER_PASSWORD)),
                    role,
                    result.getString(result.getColumnIndexOrThrow(DatabaseHelper.COL_USER_NOTES))
            };

            // أعمدة البيانات
            for (String d : data) {
                TextView t = new TextView(UsersActivity.this);
                t.setText(d);
                t.setPadding(16, 8, 16, 8);
                row.addView(t);
            }
                // عمود الازرار
                TableRow.LayoutParams params = new TableRow.LayoutParams(TableRow.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);

                // Button update
                Button btnEdit = new Button(this);
                btnEdit.setText("تعديل");
                btnEdit.setTextSize(10);
                btnEdit.setLayoutParams(params);


            btnEdit.setOnClickListener(v -> {

                selectedUserId = userId;

                Cursor resul = db.getUserById(userId);
                if (resul != null && resul.moveToFirst()) {

                    etName.setText(resul.getString(
                            resul.getColumnIndexOrThrow(DatabaseHelper.COL_USER_NAME)));

                    etUsername.setText(resul.getString(
                            resul.getColumnIndexOrThrow(DatabaseHelper.COL_USER_USERNAME)));

                    etPassword.setText(resul.getString(
                            resul.getColumnIndexOrThrow(DatabaseHelper.COL_USER_PASSWORD)));

                    etNotes.setText(resul.getString(
                            resul.getColumnIndexOrThrow(DatabaseHelper.COL_USER_NOTES)));

                    int validityFromDb = resul.getInt(
                            resul.getColumnIndexOrThrow(DatabaseHelper.COL_USER_VALIDITY));

                    if (validity == 1)
                        rdbtnAdmin.setChecked(true);
                    else
                        rdbtnUser.setChecked(true);

                    btnRegister.setVisibility(View.GONE);
                    btnUpdate.setVisibility(View.VISIBLE);

                    resul.close();
                }
            });


            // Button delete
                Button btnDelete = new Button(this);
                btnDelete.setText("حذف");
                btnDelete.setTextSize(10);
                btnDelete.setLayoutParams(params);

                // listener of btn delete
                btnDelete.setOnClickListener(v ->{
                    selectedUserId = userId;

                    boolean deleted = db.deleteUser(userId);
                    if(deleted){
                        Toast.makeText(this, "تم الحذف", Toast.LENGTH_SHORT).show();
                    }

                    showAllUser();
                });

                row.addView(btnEdit);
                row.addView(btnDelete);


            dataTable.addView(row);
//            dataTable.addView(bt);
//            dataTable.addView(btnUpdate);
        }

        // إغلاق المؤشر
        result.close();
    }

    // دالة التعديل والتحديث
    private void updateUser() {

        if (selectedUserId == -1) {
            Toast.makeText(this, "لم يتم اختيار مستخدم", Toast.LENGTH_SHORT).show();
            return;
        }

        String name = etName.getText().toString().trim();
        String username = etUsername.getText().toString().trim();
        String pass = etPassword.getText().toString().trim();
        String notes = etNotes.getText().toString().trim();
        boolean isAdmin = rdbtnAdmin.isChecked();

        boolean updated = db.updateUser(
                selectedUserId,
                name,
                username,
                pass,
                isAdmin,
                notes
        );

        if (updated) {
            Toast.makeText(this, "تم التعديل بنجاح", Toast.LENGTH_SHORT).show();

            btnUpdate.setVisibility(View.GONE);
            btnRegister.setVisibility(View.VISIBLE);

            etName.setText("");
            etUsername.setText("");
            etPassword.setText("");
            etNotes.setText("");

            selectedUserId = -1;
            showAllUser();
        }
    }

}
