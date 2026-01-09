package com.example.smi002;

import android.annotation.SuppressLint;
import android.content.Intent;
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
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

public class SuppliersActivity extends AppCompatActivity {

    Button btnAddSupplier;
    EditText nameSupplier,nationaSupplier,addressSupplier,noteSupplier;
    DatabaseHelper db;

    @SuppressLint("MissingInflatedId")
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_suppliers);

        db = new DatabaseHelper(this);
        nameSupplier = findViewById(R.id.nameSupplierId);
        nationaSupplier = findViewById(R.id.nationaSupplierlId);
        addressSupplier = findViewById(R.id.addressSupplierId);
        noteSupplier = findViewById(R.id.noteSupplierId);

        btnAddSupplier = findViewById(R.id.btnAddSupplierId);

        btnAddSupplier.setOnClickListener(v -> registerSupplier());

        showAllSupplier();
    }
    private void registerSupplier() {
        String name = nameSupplier.getText().toString().trim();
        String nationa = nationaSupplier.getText().toString().trim();
        String address = addressSupplier.getText().toString();
        String notes = noteSupplier.getText().toString().trim();

        if (name.isEmpty()) {
            Toast.makeText(this, "الرجاء إدخال اسم المورد ", Toast.LENGTH_SHORT).show();
            return;
        }

        if (nationa.isEmpty()) {
            Toast.makeText(this, "الرجاء إدخال رقم الهوية ", Toast.LENGTH_SHORT).show();
            return;
        }

        if (db.supplierExists(nationa)) {
            Toast.makeText(this, "رقم الهوية موجود مسبقًا", Toast.LENGTH_SHORT).show();
            return;
        }


        boolean success = db.addSupplier(name,nationa, address, notes);
        if (success) {
            Toast.makeText(this, "تم ادخال البيانات بنجاح!", Toast.LENGTH_SHORT).show();
            showAllSupplier();
            nameSupplier.setText(null);
            nationaSupplier.setText(null);
            addressSupplier.setText(null);
            noteSupplier.setText(null);
        } else {
            Toast.makeText(this, "حدث خطأ أثناء التسجيل", Toast.LENGTH_SHORT).show();
        }
    }

    private void showAllSupplier(){
        Cursor result = db.getSupplierAll();

        // لا توجد بيانات
        if (result == null || result.getCount() == 0) {
            Toast.makeText(SuppliersActivity.this, "لا توجد بيانات في قاعدة البيانات", Toast.LENGTH_SHORT).show();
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
        TableRow header = new TableRow(SuppliersActivity.this);
        header.setBackgroundColor(Color.parseColor("#DDDDDD"));

        String[] titles = {"م", "الاسم", "رقم الهوية", "العنوان", "ملاحظات","حذف/تعديل"};

        for (String title : titles) {
            TextView h = new TextView(SuppliersActivity.this);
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
//        while (result.moveToNext()) {
//
//            TableRow row = new TableRow(SuppliersActivity.this);
//
//            // 5 أعمدة داخل الجدول
//            for (int i = 0; i < 5; i++) {
//                TextView t = new TextView(SuppliersActivity.this);
//                t.setText(result.getString(i));
//                t.setPadding(16, 8, 16, 8);
//                row.addView(t);
//            }
//
//            dataTable.addView(row);
//        }
        // تعبئة العناصر اعتماداً على الحقول وليس ترتيب المؤشر
        while (result.moveToNext()) {

            TableRow row = new TableRow(this);

            String[] values = {
                    String.valueOf(result.getInt(result.getColumnIndexOrThrow(DatabaseHelper.COL_SUPPLIER_ID))),
                    result.getString(result.getColumnIndexOrThrow(DatabaseHelper.COL_SUPPLIER_NAME)),
                    result.getString(result.getColumnIndexOrThrow(DatabaseHelper.COL_SUPPLIER_NATIONA)),
                    result.getString(result.getColumnIndexOrThrow(DatabaseHelper.COL_SUPPLIER_ADDRESS)),
                    result.getString(result.getColumnIndexOrThrow(DatabaseHelper.COL_SUPPLIER_NOTES))
            };

            for (String v : values) {
                TextView t = new TextView(this);
                t.setText(v);
                t.setPadding(16,8,16,8);
                row.addView(t);
            }

            dataTable.addView(row);
        }


        // إغلاق المؤشر
        result.close();

    }
}