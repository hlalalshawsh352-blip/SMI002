package com.example.smi002;

import android.annotation.SuppressLint;
import android.database.Cursor;
import android.graphics.Color;
import android.graphics.Typeface;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ScrollView;
import android.widget.TableLayout;
import android.widget.TableRow;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;

public class ClientsActivity extends AppCompatActivity {

    Button btnRegisterClient;
    EditText nameClient, nationaClient, addressClient, noteClient;
    DatabaseHelper db;    // كائن الاتصال بقاعدة البيانات

    @SuppressLint("MissingInflatedId")
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_clients);

        // ربط عناصر الواجهة (XML)
        db = new DatabaseHelper(this);
        nameClient = findViewById(R.id.nameClientId);
        nationaClient = findViewById(R.id.nationaClientId);
        addressClient = findViewById(R.id.addressClientId);
        noteClient = findViewById(R.id.noteClientId);

        btnRegisterClient = findViewById(R.id.btnRegisterClientId);


        // زر إضافة عميل جديد
        btnRegisterClient.setOnClickListener(v -> registerClient());


        // عرض البيانات مباشرة عند فتح الواجهة
        showAllClients();
    }


    //  دالة إضافة عميل جديد لقاعدة البيانات
    private void registerClient() {
        String name = nameClient.getText().toString().trim();
        String nationa = nationaClient.getText().toString().trim();
        String address = addressClient.getText().toString();
        String notes = noteClient.getText().toString().trim();

        // التحقق من المدخلات قبل الحفظ
        if (name.isEmpty()) {
            Toast.makeText(this, "الرجاء إدخال اسم العميل", Toast.LENGTH_SHORT).show();
            return;
        }

        if (nationa.isEmpty()) {
            Toast.makeText(this, "الرجاء إدخال رقم الهوية", Toast.LENGTH_SHORT).show();
            return;
        }

        // التحقق من عدم تكرار رقم الهوية
        if (db.clientExists(nationa)) {
            Toast.makeText(this, "رقم الهوية موجود مسبقًا", Toast.LENGTH_SHORT).show();
            return;
        }

        // حفظ البيانات
        boolean success = db.addClient(name, nationa, address, notes);
        if (success) {
            Toast.makeText(this, "تم إدخال العميل بنجاح!", Toast.LENGTH_SHORT).show();
            nameClient.setText(null);
            nationaClient.setText(null);
            addressClient.setText(null);
            noteClient.setText(null);

            // تحديث الجدول مباشرة بعد الإضافة
            showAllClients();

        } else {
            Toast.makeText(this, "حدث خطأ أثناء الحفظ", Toast.LENGTH_SHORT).show();
        }
    }
    private void showAllClients() {

        Cursor result = db.getAllClients();

        // لا توجد بيانات
        if (result == null || result.getCount() == 0) {
            Toast.makeText(ClientsActivity.this, "لا توجد بيانات في قاعدة البيانات", Toast.LENGTH_SHORT).show();
            return;
        }

        // ربط عناصر الجدول والسكروول من الواجهة
        ScrollView dataScroll = findViewById(R.id.dataScrollId);
        TableLayout dataTable = findViewById(R.id.dataTableId);

        // إظهار الجدول
        dataScroll.setVisibility(View.VISIBLE);

        // مسح البيانات السابقة لعدم التكرار
        dataTable.removeAllViews();

        // ================================
        // إنشاء عنوان الأعمدة
        // ================================
        TableRow header = new TableRow(ClientsActivity.this);
        header.setBackgroundColor(Color.parseColor("#DDDDDD"));

        String[] titles = {"م", "الاسم", "رقم الهوية", "العنوان", "ملاحظات","حذف/تعديل"};

        for (String title : titles) {
            TextView h = new TextView(ClientsActivity.this);
            h.setText(title);
            h.setPadding(16, 8, 16, 8);
            h.setTextSize(10);
            h.setTypeface(null, Typeface.BOLD);
            header.addView(h);
        }

        dataTable.addView(header);

        // ================================
        // تعبئة الصفوف بالبيانات من قاعدة البيانات
        // ================================
        while (result.moveToNext()) {

            TableRow row = new TableRow(ClientsActivity.this);

            // 5 أعمدة داخل الجدول
            for (int i = 0; i < 5; i++) {
                TextView t = new TextView(ClientsActivity.this);
                t.setText(result.getString(i));
                t.setPadding(16, 8, 16, 8);
                row.addView(t);
            }

            dataTable.addView(row);
        }

        // إغلاق المؤشر
        result.close();
    }
}
