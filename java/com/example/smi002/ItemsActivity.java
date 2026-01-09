package com.example.smi002;

import android.annotation.SuppressLint;
import android.content.Intent;
import android.database.Cursor;
import android.graphics.Color;
import android.graphics.Typeface;
import android.os.Bundle;
import android.view.View;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ScrollView;
import android.widget.Spinner;
import android.widget.TableLayout;
import android.widget.TableRow;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowCompat;
import androidx.core.view.WindowInsetsCompat;

import java.util.ArrayList;
import java.util.List;

public class ItemsActivity extends AppCompatActivity {

    Button btnRegisterItem;
    EditText itemName,sellingPrice,buyingPrice,itemNote;
    Spinner itemSupplier;
    DatabaseHelper db;

    List<Integer> supplierIds = new ArrayList<>();
    List<String> supplierNames = new ArrayList<>();

    int selectedSupplierId = -1;

    @SuppressLint("MissingInflatedId")
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        //EdgeToEdge.enable(this);
        WindowCompat.setDecorFitsSystemWindows(getWindow(), false);

        setContentView(R.layout.activity_items);

        db = new DatabaseHelper(this);
        itemName = findViewById(R.id.itemNameId);
        sellingPrice = findViewById(R.id.sellingPriceId);
        buyingPrice = findViewById(R.id.buyingPriceId);
        itemNote = findViewById(R.id.itemNoteId);
        itemSupplier = findViewById(R.id.itemSupplierId);

        btnRegisterItem = findViewById(R.id.btnRegisterItemId);
        btnRegisterItem.setOnClickListener(v -> registerItem());

        // show all items
        showAllItems();

        loadSupplierToSpinner();

        itemSupplier.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {
                selectedSupplierId = supplierIds.get(position);
            }

            @Override
            public void onNothingSelected(AdapterView<?> parent) {
                selectedSupplierId = -1;
            }
        });

    }
    private void registerItem() {
        String name = itemName.getText().toString().trim();
        String selling = sellingPrice.getText().toString().trim();
        String buying = buyingPrice.getText().toString();
        String supplier = (selectedSupplierId == -1) ? "" : supplierNames.get(itemSupplier.getSelectedItemPosition());
        String notes = itemNote.getText().toString().trim();

        if (name.isEmpty()) {
            Toast.makeText(this, "الرجاء إدخال اسم الصنف ", Toast.LENGTH_SHORT).show();
            return;
        }

        if (buying.isEmpty() || selling.isEmpty()) {
            Toast.makeText(this, "الرجاء إدخال سعر البيع وسعر الشراء ", Toast.LENGTH_SHORT).show();
            return;
        }

        if (db.itemExists(name)) {
            Toast.makeText(this, "اسم الصنف موجود مسبقًا", Toast.LENGTH_SHORT).show();
            return;
        }

        int supplierId = selectedSupplierId;

        boolean success = db.addItem(name,selling, buying,supplierId, notes);
        if (success) {
            Toast.makeText(this, "تم ادخال البيانات بنجاح!", Toast.LENGTH_SHORT).show();
            showAllItems();
            itemName.setText(null);
            sellingPrice.setText(null);
            buyingPrice.setText(null);
            itemNote.setText(null);
        } else {
            Toast.makeText(this, "حدث خطأ أثناء التسجيل", Toast.LENGTH_SHORT).show();
        }
        itemSupplier.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {
                selectedSupplierId = supplierIds.get(position);
            }

            @Override
            public void onNothingSelected(AdapterView<?> parent) {selectedSupplierId = -1;

            }
        });
    }



    // دالة عرض كل الاصناف في جدول

    private void showAllItems() {
        Cursor result = db.getAllItems();

        if(result == null || result.getCount() == 0){
            Toast.makeText(ItemsActivity.this,"لا توجد بيانات",Toast.LENGTH_SHORT).show();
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

        TableRow header = new TableRow(ItemsActivity.this);
        header.setBackgroundColor(Color.parseColor("#DDDDDD"));


        String[] titles = {"م", "اسم الصنف", "سعر البيع", "سعر الشراء","المورد", "ملاحظات","حذف/تعديل"};

        for (String title : titles) {
            TextView h = new TextView(ItemsActivity.this);
            h.setText(title);
            h.setPadding(16, 8, 16, 8);
            h.setTextSize(10);
            h.setTypeface(null, Typeface.BOLD);
            header.addView(h);
        }
        dataTable.addView(header);

        // تعبئة الصفوف بالبيانات من قاعدة البيانات

        while (result.moveToNext()) {

            TableRow row = new TableRow(ItemsActivity.this);

            // 5 أعمدة داخل الجدول
            for (int i = 0; i < 6; i++) {
                TextView t = new TextView(ItemsActivity.this);
                t.setText(result.getString(i));
                t.setPadding(16, 8, 16, 8);
                row.addView(t);
            }

            dataTable.addView(row);
        }

        // إغلاق المؤشر
        result.close();
    }
    private void loadSupplierToSpinner() {
        Cursor c = db.getSupplierAll();
        supplierIds.clear();
        supplierNames.clear();
        if (c != null) {
            while (c.moveToNext()) {
                supplierIds.add(c.getInt(0));
                supplierNames.add(c.getString(1));
            }
            c.close();
        }
        if (supplierNames.isEmpty()) {
            supplierNames.add("من محل");
            supplierIds.add(-1);
        }
        ArrayAdapter<String> supplierAdapter = new ArrayAdapter<>(this, android.R.layout.simple_spinner_item, supplierNames);
        supplierAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        itemSupplier.setAdapter(supplierAdapter);
    }
}