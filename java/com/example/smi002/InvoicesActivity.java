package com.example.smi002;

import android.app.DatePickerDialog;
import android.database.Cursor;
import android.os.Bundle;
import android.view.View;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.DatePicker;
import android.widget.EditText;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import java.util.ArrayList;
import java.util.Calendar;
import java.util.List;

public class InvoicesActivity extends AppCompatActivity {

    Spinner spinnerClient, spinnerItem;
    TextView tvInvoiceNo, tvDate, tvTotal;
    EditText etQuantity, etPrice, etNotes;
    Button btnAddItem, btnSaveInvoice;
    RecyclerView rvInvoiceItems;

    DatabaseHelper db;
    List<InvoiceItem> invoiceItems = new ArrayList<>();
    InvoiceItemAdapter adapter;

    // helper lists for spinners (ids + names)
    List<Integer> itemIds = new ArrayList<>();
    List<String> itemNames = new ArrayList<>();
    List<Integer> clientIds = new ArrayList<>();
    List<String> clientNames = new ArrayList<>();

    int selectedItemPos = -1;
    int selectedItemId = -1;
    int selectedClientId = -1;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_invoices);

        db = new DatabaseHelper(this);

        spinnerClient = findViewById(R.id.spinnerClient);
        spinnerItem = findViewById(R.id.spinnerItem);
        tvInvoiceNo = findViewById(R.id.tvInvoiceNo);
        tvDate = findViewById(R.id.tvDate);
        tvTotal = findViewById(R.id.tvTotal);
        etQuantity = findViewById(R.id.etQuantity);
        etPrice = findViewById(R.id.etPrice);
        etNotes = findViewById(R.id.etNotes);
        btnAddItem = findViewById(R.id.btnAddItem);
        btnSaveInvoice = findViewById(R.id.btnSaveInvoice);
        rvInvoiceItems = findViewById(R.id.rvInvoiceItems);

        // setup recycler view
        adapter = new InvoiceItemAdapter(invoiceItems, position -> {
            invoiceItems.remove(position);
            adapter.notifyItemRemoved(position);
            recalcTotal();
        });
        rvInvoiceItems.setLayoutManager(new LinearLayoutManager(this));
        rvInvoiceItems.setAdapter(adapter);

        // set date default today
        Calendar cal = Calendar.getInstance();
        setDateText(cal.get(Calendar.YEAR), cal.get(Calendar.MONTH), cal.get(Calendar.DAY_OF_MONTH));

        tvDate.setOnClickListener(v -> {
            Calendar c = Calendar.getInstance();
            new DatePickerDialog(InvoicesActivity.this, (view, year, month, dayOfMonth) -> {
                setDateText(year, month, dayOfMonth);
            }, c.get(Calendar.YEAR), c.get(Calendar.MONTH), c.get(Calendar.DAY_OF_MONTH)).show();
        });

        loadClientsToSpinner();
        loadItemsToSpinner();

        spinnerItem.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {
                selectedItemPos = position;
                selectedItemId = itemIds.get(position);
                double price = db.getItemPriceById(selectedItemId);
                etPrice.setText(String.format("%.2f", price));
            }
            @Override public void onNothingSelected(AdapterView<?> parent) { selectedItemPos = -1; selectedItemId = -1; }
        });

        spinnerClient.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {
                selectedClientId = clientIds.get(position);
            }
            @Override public void onNothingSelected(AdapterView<?> parent) { selectedClientId = -1; }
        });

        btnAddItem.setOnClickListener(v -> addItemToInvoice());
        btnSaveInvoice.setOnClickListener(v -> saveInvoice());

        // invoice number simple generator: INV-<timestamp>
        tvInvoiceNo.setText("INV-" + System.currentTimeMillis()/1000);
    }

    private void setDateText(int y, int m, int d) {
        // month is 0-based
        String mm = String.format("%02d", m + 1);
        String dd = String.format("%02d", d);
        tvDate.setText(y + "-" + mm + "-" + dd);
    }

    private void loadClientsToSpinner() {
        Cursor c = db.getAllClients();
        clientIds.clear();
        clientNames.clear();
        if (c != null) {
            while (c.moveToNext()) {
                clientIds.add(c.getInt(0));
                clientNames.add(c.getString(1));
            }
            c.close();
        }
        if (clientNames.isEmpty()) {
            clientNames.add("زبون نقدي");
            clientIds.add(-1);
        }
        ArrayAdapter<String> clientAdapter = new ArrayAdapter<>(this, android.R.layout.simple_spinner_item, clientNames);
        clientAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spinnerClient.setAdapter(clientAdapter);
    }

    private void loadItemsToSpinner() {
        Cursor c = db.getAllItems();
        itemIds.clear();
        itemNames.clear();
        if (c != null) {
            while (c.moveToNext()) {
                itemIds.add(c.getInt(0));
                itemNames.add(c.getString(1));
            }
            c.close();
        }
        if (itemNames.isEmpty()) {
            itemNames.add("لا توجد أصناف");
            itemIds.add(-1);
        }
        ArrayAdapter<String> itemAdapter = new ArrayAdapter<>(this, android.R.layout.simple_spinner_item, itemNames);
        itemAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spinnerItem.setAdapter(itemAdapter);
    }

    private void addItemToInvoice() {
        if (selectedItemId == -1) {
            Toast.makeText(this, "اختر صنفًا صالحًا", Toast.LENGTH_SHORT).show();
            return;
        }
        String qtyStr = etQuantity.getText().toString().trim();
        String priceStr = etPrice.getText().toString().trim();
        if (qtyStr.isEmpty() || priceStr.isEmpty()) {
            Toast.makeText(this, "أدخل الكمية والسعر", Toast.LENGTH_SHORT).show();
            return;
        }
        double qty = Double.parseDouble(qtyStr);
        double price = Double.parseDouble(priceStr);
        if (qty <= 0 || price < 0) {
            Toast.makeText(this, "الكمية أو السعر غير صالح", Toast.LENGTH_SHORT).show();
            return;
        }
        String name = itemNames.get(selectedItemPos);
        InvoiceItem it = new InvoiceItem(selectedItemId, name, qty, price);
        invoiceItems.add(it);
        adapter.notifyItemInserted(invoiceItems.size()-1);
        etQuantity.setText("");
        // keep price filled
        recalcTotal();
    }

    private void recalcTotal() {
        double sum = 0;
        for (InvoiceItem it : invoiceItems) sum += it.getTotal();
        tvTotal.setText(String.format("الإجمالي: %.2f", sum));
    }

    private void saveInvoice() {
        if (invoiceItems.isEmpty()) {
            Toast.makeText(this, "أضف صنفًا واحدًا على الأقل", Toast.LENGTH_SHORT).show();
            return;
        }
        String clientName = (selectedClientId == -1) ? "زبون نقدي" : clientNames.get(spinnerClient.getSelectedItemPosition());
        String date = tvDate.getText().toString();
        double total = 0;
        for (InvoiceItem it : invoiceItems) total += it.getTotal();
        String notes = etNotes.getText().toString();

        long invoiceId = db.addInvoice(clientName, date, total, notes);
        if (invoiceId == -1) {
            Toast.makeText(this, "حدث خطأ أثناء حفظ الفاتورة", Toast.LENGTH_SHORT).show();
            return;
        }
        boolean ok = true;
        for (InvoiceItem it : invoiceItems) {
            boolean r = db.addInvoiceDetail(invoiceId, it.itemId, it.quantity, it.price);
            if (!r) ok = false;
        }
        if (ok) {
            Toast.makeText(this, "تم حفظ الفاتورة بنجاح", Toast.LENGTH_SHORT).show();
            // clear UI
            invoiceItems.clear();
            adapter.notifyDataSetChanged();
            recalcTotal();
            etNotes.setText("");
            tvInvoiceNo.setText("INV-" + System.currentTimeMillis()/1000);
        } else {
            Toast.makeText(this, "حصل خطأ أثناء حفظ تفاصيل الفاتورة", Toast.LENGTH_SHORT).show();
        }
    }
}
