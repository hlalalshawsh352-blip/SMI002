package com.example.smi002;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;

public class DatabaseHelper extends SQLiteOpenHelper {

    private static final String DB_NAME = "SMIvTow";
    private static final int DB_VERSION = 2;

    // ===== Users Table =====
    public static final String TABLE_USERS = "users";
    public static final String COL_USER_ID = "user_id";
    public static final String COL_USER_NAME = "user_name";
    public static final String COL_USER_USERNAME = "user_username";
    public static final String COL_USER_PASSWORD = "user_password";
    public static final String COL_USER_VALIDITY = "user_validity"; // 1=Admin, 0=User
    public static final String COL_USER_NOTES = "user_notes";

    // ===== Suppliers Table =====
    public static final String TABLE_SUPPLIERS = "suppliers";
    public static final String COL_SUPPLIER_ID = "supplier_id";
    public static final String COL_SUPPLIER_NAME = "supplier_name";
    public static final String COL_SUPPLIER_NATIONA = "supplier_nationa"; // رقم الهوية
    public static final String COL_SUPPLIER_ADDRESS = "supplier_address";
    public static final String COL_SUPPLIER_NOTES = "supplier_notes";

    // ===== Items Table =====
    public static final String TABLE_ITEMS = "items";
    public static final String COL_ITEM_ID = "item_id";
    public static final String COL_ITEM_NAME = "item_name";
    public static final String COL_ITEM_SELLING = "item_selling";
    public static final String COL_ITEM_BUYING = "item_buying";
    public static final String COL_ITEM_SUPPLIER = "item_supplier";
    public static final String COL_ITEM_NOTE = "item_note";

    // ===== Clients Table =====
    public static final String TABLE_CLIENTS = "clients";
    public static final String COL_CLIENT_ID = "client_id";
    public static final String COL_CLIENT_NAME = "client_name";
    public static final String COL_CLIENT_NATIONA = "client_nationa";
    public static final String COL_CLIENT_ADDRESS = "client_address";
    public static final String COL_CLIENT_NOTE = "client_note";

    // ===== Invoices Table =====
    public static final String TABLE_INVOICES = "invoices";
    public static final String COL_INVOICE_ID = "invoice_id";
    public static final String COL_INVOICE_CLIENT = "invoice_client";
    public static final String COL_INVOICE_DATE = "invoice_date";
    public static final String COL_INVOICE_TOTAL = "invoice_total";
    public static final String COL_INVOICE_NOTES = "invoice_notes";

    // ===== Invoice Details Table =====
    public static final String TABLE_INVOICE_DETAILS = "invoice_details";
    public static final String COL_DETAIL_ID = "detail_id";
    public static final String COL_DETAIL_INVOICE_ID = "invoice_id";
    public static final String COL_DETAIL_ITEM_ID = "item_id";
    public static final String COL_DETAIL_QUANTITY = "quantity";
    public static final String COL_DETAIL_PRICE = "price";
    public static final String COL_DETAIL_TOTAL = "total";

    public DatabaseHelper(Context context) {
        super(context, DB_NAME, null, DB_VERSION);
    }

    @Override
    public void onCreate(SQLiteDatabase db) {

        // ===== Create Users Table =====
        String sql_users = "CREATE TABLE " + TABLE_USERS + "("
                + COL_USER_ID + " INTEGER PRIMARY KEY AUTOINCREMENT, "
                + COL_USER_USERNAME + " TEXT UNIQUE NOT NULL, "
                + COL_USER_NAME + " TEXT NOT NULL, "
                + COL_USER_PASSWORD + " TEXT NOT NULL, "
                + COL_USER_VALIDITY + " NUMERIC NOT NULL, "
                + COL_USER_NOTES + " TEXT)";

        // ===== Create Suppliers Table =====
        String sql_suppliers = "CREATE TABLE " + TABLE_SUPPLIERS + "("
                + COL_SUPPLIER_ID + " INTEGER PRIMARY KEY AUTOINCREMENT, "
                + COL_SUPPLIER_NAME + " TEXT NOT NULL, "
                + COL_SUPPLIER_NATIONA + " TEXT UNIQUE NOT NULL, "

                + COL_SUPPLIER_ADDRESS + " TEXT, "
                + COL_SUPPLIER_NOTES + " TEXT)";

        // ===== Create Items Table =====
        String sql_items = "CREATE TABLE " + TABLE_ITEMS + "("
                + COL_ITEM_ID + " INTEGER PRIMARY KEY AUTOINCREMENT, "
                + COL_ITEM_NAME + " TEXT UNIQUE NOT NULL, "
                + COL_ITEM_SELLING + " REAL, "
                + COL_ITEM_BUYING + " REAL, "
                + COL_ITEM_SUPPLIER + " TEXT NOT NULL, "
                + COL_ITEM_NOTE + " TEXT)";

        // ===== Create Clients Table =====
        String sql_clients = "CREATE TABLE " + TABLE_CLIENTS + "("
                + COL_CLIENT_ID + " INTEGER PRIMARY KEY AUTOINCREMENT, "
                + COL_CLIENT_NAME + " TEXT NOT NULL, "
                + COL_CLIENT_NATIONA + " TEXT UNIQUE NOT NULL, "
                + COL_CLIENT_ADDRESS + " TEXT, "
                + COL_CLIENT_NOTE + " TEXT)";

        // ===== Create Invoices Table =====
        String sql_invoices = "CREATE TABLE " + TABLE_INVOICES + "("
                + COL_INVOICE_ID + " INTEGER PRIMARY KEY AUTOINCREMENT, "
                + COL_INVOICE_CLIENT + " TEXT NOT NULL, "
                + COL_INVOICE_DATE + " TEXT NOT NULL, "
                + COL_INVOICE_TOTAL + " REAL NOT NULL, "
                + COL_INVOICE_NOTES + " TEXT)";

        // ===== Create Invoice Details Table =====
        String sql_invoice_details = "CREATE TABLE " + TABLE_INVOICE_DETAILS + "("
                + COL_DETAIL_ID + " INTEGER PRIMARY KEY AUTOINCREMENT, "
                + COL_DETAIL_INVOICE_ID + " INTEGER NOT NULL, "
                + COL_DETAIL_ITEM_ID + " INTEGER NOT NULL, "
                + COL_DETAIL_QUANTITY + " REAL NOT NULL, "
                + COL_DETAIL_PRICE + " REAL NOT NULL, "
                + COL_DETAIL_TOTAL + " REAL NOT NULL, "
                + "FOREIGN KEY(" + COL_DETAIL_INVOICE_ID + ") REFERENCES " + TABLE_INVOICES + "(" + COL_INVOICE_ID + "), "
                + "FOREIGN KEY(" + COL_DETAIL_ITEM_ID + ") REFERENCES " + TABLE_ITEMS + "(" + COL_ITEM_ID + "))";

        // تنفيذ إنشاء الجداول
        db.execSQL(sql_users);
        db.execSQL(sql_suppliers);
        db.execSQL(sql_items);
        db.execSQL(sql_clients);
        db.execSQL(sql_invoices);
        db.execSQL(sql_invoice_details);

        // ===== Insert Fake Data (محاكاة بيانات) =====
        db.execSQL("INSERT INTO users (user_username, user_name, user_password, user_validity, user_notes) " +
                "VALUES ('admin','مدير النظام','12345',1,'حساب المدير الرئيسي')," +
                "('user1','أحمد علي','1111',0,'مستخدم تجريبي')," +
                "('user2','خالد محمد','2222',0,'مستخدم تجريبي')");

        db.execSQL("INSERT INTO suppliers (  supplier_nationa, supplier_name, supplier_address, supplier_notes) " +
                "VALUES ('1001','مؤسسة اليماني','صنعاء - الستين','أفضل مورد')," +
                "('1002','شركة المستقبل','تعز - التحرير','مورد جديد')");

        db.execSQL("INSERT INTO items (item_name, item_selling, item_buying, item_supplier, item_note) VALUES\n" +
                "('سلك USB', 1200, 800, 1, 'جودة ممتازة'),\n" +
                "('شاحن Type-C', 2500, 1800, 2, 'يدعم الشحن السريع'),\n" +
                "('شاشة 24 بوصة', 65000, 52000, 1, 'LED عالية الدقة');\n");

        db.execSQL("INSERT INTO clients (client_name, client_nationa, client_address, client_note) " +
                "VALUES ('محمد عبدالله','2001','صنعاء - الجامعة','زبون دائم')," +
                "('عبدالله سعيد','2002','الحديدة - الرمال','زبون جديد')," +
                "('جميلة أحمد','2003','إب - السحول','مهتمة بالعروض')");
    }

    @Override
    public void onUpgrade(SQLiteDatabase db, int oldV, int newV) {
        db.execSQL("DROP TABLE IF EXISTS " + TABLE_INVOICE_DETAILS);
        db.execSQL("DROP TABLE IF EXISTS " + TABLE_INVOICES);
        db.execSQL("DROP TABLE IF EXISTS " + TABLE_USERS);
        db.execSQL("DROP TABLE IF EXISTS " + TABLE_SUPPLIERS);
        db.execSQL("DROP TABLE IF EXISTS " + TABLE_ITEMS);
        db.execSQL("DROP TABLE IF EXISTS " + TABLE_CLIENTS);
        onCreate(db);
    }

    // ===========================
    // ===== INSERT METHODS =====
    // ===========================
    public boolean addUser(String name, String username, String password, Boolean validity, String notes) {
        SQLiteDatabase db = getWritableDatabase();
        ContentValues cv = new ContentValues();
        cv.put(COL_USER_NAME, name);
        cv.put(COL_USER_USERNAME, username);
        cv.put(COL_USER_PASSWORD, password);
        cv.put(COL_USER_VALIDITY, validity != null && validity ? 1 : 0);
        cv.put(COL_USER_NOTES, notes);
        long result = db.insert(TABLE_USERS, null, cv);
        db.close();
        return result != -1;
    }

    public boolean addSupplier(String name, String nationa, String address, String notes) {
        SQLiteDatabase db = getWritableDatabase();
        ContentValues cv = new ContentValues();
        cv.put(COL_SUPPLIER_NAME, name);
        cv.put(COL_SUPPLIER_NATIONA, nationa);
        cv.put(COL_SUPPLIER_ADDRESS, address);
        cv.put(COL_SUPPLIER_NOTES, notes);
        long result = db.insert(TABLE_SUPPLIERS, null, cv);
        db.close();
        return result != -1;
    }

    public boolean addItem(String name, String sellingPrice, String buyingPrice, int supplierId, String notes) {
        SQLiteDatabase db = getWritableDatabase();
        ContentValues cv = new ContentValues();
        cv.put(COL_ITEM_NAME, name);
        cv.put(COL_ITEM_SELLING, sellingPrice);
        cv.put(COL_ITEM_BUYING, buyingPrice);
        cv.put(COL_ITEM_SUPPLIER, supplierId);
        cv.put(COL_ITEM_NOTE, notes);
        long result = db.insert(TABLE_ITEMS, null, cv);
        db.close();
        return result != -1;
    }

    public boolean addClient(String name, String nationa, String address, String note) {
        SQLiteDatabase db = getWritableDatabase();
        ContentValues cv = new ContentValues();
        cv.put(COL_CLIENT_NAME, name);
        cv.put(COL_CLIENT_NATIONA, nationa);
        cv.put(COL_CLIENT_ADDRESS, address);
        cv.put(COL_CLIENT_NOTE, note);
        long result = db.insert(TABLE_CLIENTS, null, cv);
        db.close();
        return result != -1;
    }

    public long addInvoice(String client, String date, double total, String notes) {
        SQLiteDatabase db = getWritableDatabase();
        ContentValues cv = new ContentValues();
        cv.put(COL_INVOICE_CLIENT, client);
        cv.put(COL_INVOICE_DATE, date);
        cv.put(COL_INVOICE_TOTAL, total);
        cv.put(COL_INVOICE_NOTES, notes);
        long invoiceId = db.insert(TABLE_INVOICES, null, cv);
        db.close();
        return invoiceId;
    }

    public boolean addInvoiceDetail(long invoiceId, int itemId, double quantity, double price) {
        SQLiteDatabase db = getWritableDatabase();
        ContentValues cv = new ContentValues();
        cv.put(COL_DETAIL_INVOICE_ID, invoiceId);
        cv.put(COL_DETAIL_ITEM_ID, itemId);
        cv.put(COL_DETAIL_QUANTITY, quantity);
        cv.put(COL_DETAIL_PRICE, price);
        cv.put(COL_DETAIL_TOTAL, quantity * price);
        long result = db.insert(TABLE_INVOICE_DETAILS, null, cv);
        db.close();
        return result != -1;
    }

    // CHECK METHODS
    // تحقق من وجود المستخدم
    public boolean userExists(String username) {
        SQLiteDatabase db = getReadableDatabase();
        Cursor c = db.query(TABLE_USERS, new String[]{COL_USER_ID}, COL_USER_USERNAME + "=?",
                new String[]{username}, null, null, null);
        boolean exists = c.getCount() > 0;
        c.close();
        db.close();
        return exists;
    }

    // تحقق من وجود المورد
    public boolean supplierExists(String nationa) {
        SQLiteDatabase db = getReadableDatabase();
        Cursor c = db.query(TABLE_SUPPLIERS, new String[]{COL_SUPPLIER_ID}, COL_SUPPLIER_NATIONA + "=?",
                new String[]{nationa}, null, null, null);
        boolean exists = c.getCount() > 0;
        c.close();
        db.close();
        return exists;
    }

    // تحقق من وجود الصنف
    public boolean itemExists(String name) {
        SQLiteDatabase db = getReadableDatabase();
        Cursor c = db.query(TABLE_ITEMS, new String[]{COL_ITEM_ID}, COL_ITEM_NAME + "=?",
                new String[]{name}, null, null, null);
        boolean exists = c.getCount() > 0;
        c.close();
        db.close();
        return exists;
    }

    // تحقق من وجود العميل
    public boolean clientExists(String nationa) {
        SQLiteDatabase db = getReadableDatabase();
        Cursor c = db.query(TABLE_CLIENTS, new String[]{COL_CLIENT_ID}, COL_CLIENT_NATIONA + "=?",
                new String[]{nationa}, null, null, null);
        boolean exists = c.getCount() > 0;
        c.close();
        db.close();
        return exists;
    }

    // ===== SELECT / HELPERS =====
    public Cursor getAllClients() {
        SQLiteDatabase db = this.getReadableDatabase();
        return db.rawQuery("SELECT * FROM " + TABLE_CLIENTS + " ORDER BY " + COL_CLIENT_NAME, null);
    }

    public Cursor getAllItems() {
        SQLiteDatabase db = this.getReadableDatabase();
//        return db.rawQuery("SELECT it.item_id, it.item_name, it.item_selling, it.item_buying, \n" +
//                "       s.supplier_name AS supplierName, it.item_note FROM " + TABLE_ITEMS + " it ORDER BY it." + COL_ITEM_NAME , null);
        return db.rawQuery("SELECT it.item_id, it.item_name, it.item_selling, it.item_buying, \n" +
                "       s.supplier_name AS supplierName, it.item_note\n" +
                "FROM " + TABLE_ITEMS + " it\n" +
                "LEFT JOIN suppliers s ON it.item_supplier = s.supplier_id\n" +
                "ORDER BY it.item_name",null);
    }

    public double getItemPriceById(int itemId) {
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor c = db.rawQuery("SELECT " + COL_ITEM_SELLING + " FROM " + TABLE_ITEMS + " WHERE " + COL_ITEM_ID + "=?", new String[]{String.valueOf(itemId)});
        double price = 0;
        if (c != null) {
            if (c.moveToFirst()) price = c.getDouble(0);
            c.close();
        }
        db.close();
        return price;
    }

    public Cursor getInvoiceAllWithDetails() {
        SQLiteDatabase db = this.getReadableDatabase();
        String q = "SELECT i." + COL_INVOICE_ID + ", i." + COL_INVOICE_CLIENT + ", i." + COL_INVOICE_DATE + ", i." + COL_INVOICE_TOTAL + ", d." + COL_DETAIL_ITEM_ID + ", it." + COL_ITEM_NAME + ", d." + COL_DETAIL_QUANTITY + ", d." + COL_DETAIL_PRICE + ", d." + COL_DETAIL_TOTAL +
                " FROM " + TABLE_INVOICES + " i" +
                " LEFT JOIN " + TABLE_INVOICE_DETAILS + " d ON i." + COL_INVOICE_ID + " = d." + COL_DETAIL_INVOICE_ID +
                " LEFT JOIN " + TABLE_ITEMS + " it ON d." + COL_DETAIL_ITEM_ID + " = it." + COL_ITEM_ID +
                " ORDER BY i." + COL_INVOICE_ID + " DESC";
        return db.rawQuery(q, null);
    }
    // دالة لإرجاع جميع الموردين
    public Cursor getSupplierAll() {
        SQLiteDatabase db = this.getReadableDatabase();
        return db.rawQuery("SELECT * FROM " + TABLE_SUPPLIERS + " ORDER BY " + COL_SUPPLIER_NAME, null);
    }

    // دالة لإرجاع جميع المستخدمين
    public Cursor getUserAll() {
        SQLiteDatabase db = this.getReadableDatabase();
        return db.rawQuery("SELECT user_id,user_name,user_username,user_validity,user_notes FROM " + TABLE_USERS + " ORDER BY " + COL_USER_ID, null);
    }

    // استعلام مستخدم واحد
    public Cursor getUserById(int userId){
        SQLiteDatabase db = this.getReadableDatabase();
        return db.rawQuery("SELECT * FROM " + TABLE_USERS + " WHERE "+COL_USER_ID+"=?",
                new String[]{String.valueOf(userId)});
    }

    // check user and password to login
    public boolean checkUser(String username, String password) {
        SQLiteDatabase db = getReadableDatabase();
        Cursor c = db.query(TABLE_USERS,
                new String[]{COL_USER_ID},
                COL_USER_USERNAME + "=? AND " + COL_USER_PASSWORD + "=?",
                new String[]{username, password},
                null, null, null);
        boolean valid = (c.getCount() > 0);
        c.close();
        db.close();
        return valid;
    }

    // لإرجاع صلاحية المستخدم (1=مدير, 0=مستخدم)
    public boolean isAdmin(String username) {
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor c = db.query(TABLE_USERS,
                new String[]{COL_USER_VALIDITY},
                COL_USER_USERNAME + "=?",
                new String[]{username},
                null, null, null);

        boolean isAdmin = false;
        if (c != null) {
            if (c.moveToFirst()) {
                isAdmin = c.getInt(0) == 1;
            }
            c.close();
        }
        db.close();
        return isAdmin;
    }

    //  DELETE

    // Delete user
    public boolean deleteUser(int id){
        SQLiteDatabase db = this.getWritableDatabase();
        int result = db.delete(TABLE_USERS,COL_USER_ID + "=?",
                new String[]{String.valueOf(id)});
        return result > 0;
    }

    //  UPDATE

    // Update user
    public boolean updateUser(int userId,
                              String name,
                              String username,
                              String passw,
                              boolean isAdmin,
                              String note) {

        SQLiteDatabase db = this.getWritableDatabase();

        ContentValues values = new ContentValues();
        values.put(COL_USER_NAME, name);
        values.put(COL_USER_USERNAME, username);
        values.put(COL_USER_PASSWORD,passw);
        values.put(COL_USER_VALIDITY, isAdmin ? 1 : 0);
        values.put(COL_USER_NOTES, note);

        int result = db.update(
                TABLE_USERS,
                values,
                COL_USER_ID + "=?",
                new String[]{String.valueOf(userId)}
        );

        db.close();
        return result > 0;
    }



}
