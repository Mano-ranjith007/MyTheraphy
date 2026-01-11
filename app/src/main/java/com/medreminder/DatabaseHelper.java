package com.medreminder;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;
import java.util.ArrayList;
import java.util.List;

public class DatabaseHelper extends SQLiteOpenHelper {

    private static final String DATABASE_NAME = "MedicineReminder.db";
    private static final int DATABASE_VERSION = 1;

    // Users Table
    private static final String TABLE_USERS = "users";
    private static final String COL_USER_ID = "id";
    private static final String COL_USER_NAME = "name";
    private static final String COL_USER_EMAIL = "email";
    private static final String COL_USER_PASSWORD = "password";
    private static final String COL_USER_PHONE = "phone";
    private static final String COL_USER_AGE = "age";

    // Medicines Table
    private static final String TABLE_MEDICINES = "medicines";
    private static final String COL_MED_ID = "id";
    private static final String COL_MED_NAME = "name";
    private static final String COL_MED_DOSAGE = "dosage";
    private static final String COL_MED_TIME = "time";
    private static final String COL_MED_FREQUENCY = "frequency";
    private static final String COL_MED_BEFORE_AFTER = "before_after_food";
    private static final String COL_MED_INSTRUCTIONS = "instructions";
    private static final String COL_MED_USER_ID = "user_id";
    private static final String COL_MED_ACTIVE = "is_active";

    public DatabaseHelper(Context context) {
        super(context, DATABASE_NAME, null, DATABASE_VERSION);
    }

    @Override
    public void onCreate(SQLiteDatabase db) {
        String createUsersTable = "CREATE TABLE " + TABLE_USERS + "("
                + COL_USER_ID + " INTEGER PRIMARY KEY AUTOINCREMENT,"
                + COL_USER_NAME + " TEXT,"
                + COL_USER_EMAIL + " TEXT UNIQUE,"
                + COL_USER_PASSWORD + " TEXT,"
                + COL_USER_PHONE + " TEXT,"
                + COL_USER_AGE + " INTEGER"
                + ")";

        String createMedicinesTable = "CREATE TABLE " + TABLE_MEDICINES + "("
                + COL_MED_ID + " INTEGER PRIMARY KEY AUTOINCREMENT,"
                + COL_MED_NAME + " TEXT,"
                + COL_MED_DOSAGE + " TEXT,"
                + COL_MED_TIME + " TEXT,"
                + COL_MED_FREQUENCY + " TEXT,"
                + COL_MED_BEFORE_AFTER + " TEXT,"
                + COL_MED_INSTRUCTIONS + " TEXT,"
                + COL_MED_USER_ID + " INTEGER,"
                + COL_MED_ACTIVE + " INTEGER DEFAULT 1,"
                + "FOREIGN KEY(" + COL_MED_USER_ID + ") REFERENCES "
                + TABLE_USERS + "(" + COL_USER_ID + ")"
                + ")";

        db.execSQL(createUsersTable);
        db.execSQL(createMedicinesTable);
    }

    @Override
    public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {
        db.execSQL("DROP TABLE IF EXISTS " + TABLE_MEDICINES);
        db.execSQL("DROP TABLE IF EXISTS " + TABLE_USERS);
        onCreate(db);
    }

    // User Methods
    public long addUser(User user) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put(COL_USER_NAME, user.getName());
        values.put(COL_USER_EMAIL, user.getEmail());
        values.put(COL_USER_PASSWORD, user.getPassword());
        values.put(COL_USER_PHONE, user.getPhone());
        values.put(COL_USER_AGE, user.getAge());

        long id = db.insert(TABLE_USERS, null, values);
        db.close();
        return id;
    }

    public User getUser(String email, String password) {
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = db.query(TABLE_USERS, null,
                COL_USER_EMAIL + "=? AND " + COL_USER_PASSWORD + "=?",
                new String[]{email, password}, null, null, null);

        User user = null;
        if (cursor != null && cursor.moveToFirst()) {
            user = new User();
            user.setId(cursor.getInt(cursor.getColumnIndexOrThrow(COL_USER_ID)));
            user.setName(cursor.getString(cursor.getColumnIndexOrThrow(COL_USER_NAME)));
            user.setEmail(cursor.getString(cursor.getColumnIndexOrThrow(COL_USER_EMAIL)));
            user.setPhone(cursor.getString(cursor.getColumnIndexOrThrow(COL_USER_PHONE)));
            user.setAge(cursor.getInt(cursor.getColumnIndexOrThrow(COL_USER_AGE)));
            cursor.close();
        }
        db.close();
        return user;
    }

    public boolean checkEmailExists(String email) {
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = db.query(TABLE_USERS, null, COL_USER_EMAIL + "=?",
                new String[]{email}, null, null, null);
        boolean exists = cursor != null && cursor.getCount() > 0;
        if (cursor != null) cursor.close();
        db.close();
        return exists;
    }

    // Medicine Methods
    public long addMedicine(Medicine medicine) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put(COL_MED_NAME, medicine.getName());
        values.put(COL_MED_DOSAGE, medicine.getDosage());
        values.put(COL_MED_TIME, medicine.getTime());
        values.put(COL_MED_FREQUENCY, medicine.getFrequency());
        values.put(COL_MED_BEFORE_AFTER, medicine.getBeforeAfterFood());
        values.put(COL_MED_INSTRUCTIONS, medicine.getInstructions());
        values.put(COL_MED_USER_ID, medicine.getUserId());
        values.put(COL_MED_ACTIVE, medicine.isActive() ? 1 : 0);

        long id = db.insert(TABLE_MEDICINES, null, values);
        db.close();
        return id;
    }

    public List<Medicine> getAllMedicines(int userId) {
        List<Medicine> medicines = new ArrayList<>();
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = db.query(TABLE_MEDICINES, null,
                COL_MED_USER_ID + "=? AND " + COL_MED_ACTIVE + "=1",
                new String[]{String.valueOf(userId)}, null, null, COL_MED_TIME);

        if (cursor != null && cursor.moveToFirst()) {
            do {
                Medicine medicine = new Medicine();
                medicine.setId(cursor.getInt(cursor.getColumnIndexOrThrow(COL_MED_ID)));
                medicine.setName(cursor.getString(cursor.getColumnIndexOrThrow(COL_MED_NAME)));
                medicine.setDosage(cursor.getString(cursor.getColumnIndexOrThrow(COL_MED_DOSAGE)));
                medicine.setTime(cursor.getString(cursor.getColumnIndexOrThrow(COL_MED_TIME)));
                medicine.setFrequency(cursor.getString(cursor.getColumnIndexOrThrow(COL_MED_FREQUENCY)));
                medicine.setBeforeAfterFood(cursor.getString(cursor.getColumnIndexOrThrow(COL_MED_BEFORE_AFTER)));
                medicine.setInstructions(cursor.getString(cursor.getColumnIndexOrThrow(COL_MED_INSTRUCTIONS)));
                medicine.setUserId(cursor.getInt(cursor.getColumnIndexOrThrow(COL_MED_USER_ID)));
                medicines.add(medicine);
            } while (cursor.moveToNext());
            cursor.close();
        }
        db.close();
        return medicines;
    }

    public void deleteMedicine(int medicineId) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put(COL_MED_ACTIVE, 0);
        db.update(TABLE_MEDICINES, values, COL_MED_ID + "=?",
                new String[]{String.valueOf(medicineId)});
        db.close();
    }

    public Medicine getMedicine(int medicineId) {
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = db.query(TABLE_MEDICINES, null, COL_MED_ID + "=?",
                new String[]{String.valueOf(medicineId)}, null, null, null);

        Medicine medicine = null;
        if (cursor != null && cursor.moveToFirst()) {
            medicine = new Medicine();
            medicine.setId(cursor.getInt(cursor.getColumnIndexOrThrow(COL_MED_ID)));
            medicine.setName(cursor.getString(cursor.getColumnIndexOrThrow(COL_MED_NAME)));
            medicine.setDosage(cursor.getString(cursor.getColumnIndexOrThrow(COL_MED_DOSAGE)));
            medicine.setTime(cursor.getString(cursor.getColumnIndexOrThrow(COL_MED_TIME)));
            medicine.setFrequency(cursor.getString(cursor.getColumnIndexOrThrow(COL_MED_FREQUENCY)));
            medicine.setBeforeAfterFood(cursor.getString(cursor.getColumnIndexOrThrow(COL_MED_BEFORE_AFTER)));
            medicine.setInstructions(cursor.getString(cursor.getColumnIndexOrThrow(COL_MED_INSTRUCTIONS)));
            cursor.close();
        }
        db.close();
        return medicine;
    }
}