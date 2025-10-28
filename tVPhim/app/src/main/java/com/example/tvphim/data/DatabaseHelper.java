package com.example.tvphim.data;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;

import java.util.ArrayList;
import java.util.List;

public class DatabaseHelper extends SQLiteOpenHelper {

    private static final String DATABASE_NAME = "tvphim.db";
    private static final int DATABASE_VERSION = 4; // Incremented version

    // Table Names
    public static final String TABLE_FAVORITES = "favorites";
    public static final String TABLE_BOOKINGS = "bookings";
    public static final String TABLE_USERS = "users";

    // Common column names
    public static final String KEY_ID = "id";
    public static final String KEY_MOVIE_ID = "movie_id";

    // FAVORITES Table - column names
    public static final String KEY_TITLE = "title";
    public static final String KEY_POSTER_PATH = "poster_path";
    public static final String KEY_OVERVIEW = "overview";

    // BOOKINGS Table - column names
    public static final String KEY_SEAT_NUMBER = "seat_number";

    // USERS Table - column names
    public static final String KEY_PHONE_NUMBER = "phone_number";
    public static final String KEY_USERNAME = "username";
    public static final String KEY_PASSWORD = "password";


    // Table Create Statements
    private static final String CREATE_TABLE_FAVORITES = "CREATE TABLE "
            + TABLE_FAVORITES + "("
            + KEY_ID + " INTEGER PRIMARY KEY,"
            + KEY_MOVIE_ID + " INTEGER,"
            + KEY_TITLE + " TEXT,"
            + KEY_POSTER_PATH + " TEXT,"
            + KEY_OVERVIEW + " TEXT" + ")";

    private static final String CREATE_TABLE_BOOKINGS = "CREATE TABLE "
            + TABLE_BOOKINGS + "("
            + KEY_ID + " INTEGER PRIMARY KEY,"
            + KEY_MOVIE_ID + " INTEGER,"
            + KEY_SEAT_NUMBER + " TEXT" + ")";

    private static final String CREATE_TABLE_USERS = "CREATE TABLE "
            + TABLE_USERS + "("
            + KEY_ID + " INTEGER PRIMARY KEY,"
            + KEY_PHONE_NUMBER + " TEXT UNIQUE,"
            + KEY_USERNAME + " TEXT,"
            + KEY_PASSWORD + " TEXT" + ")";


    public DatabaseHelper(Context context) {
        super(context, DATABASE_NAME, null, DATABASE_VERSION);
    }

    @Override
    public void onCreate(SQLiteDatabase db) {
        db.execSQL(CREATE_TABLE_FAVORITES);
        db.execSQL(CREATE_TABLE_BOOKINGS);
        db.execSQL(CREATE_TABLE_USERS);
    }

    @Override
    public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {
        // on upgrade drop older tables
        db.execSQL("DROP TABLE IF EXISTS " + TABLE_FAVORITES);
        db.execSQL("DROP TABLE IF EXISTS " + TABLE_BOOKINGS);
        db.execSQL("DROP TABLE IF EXISTS " + TABLE_USERS);

        // create new tables
        onCreate(db);
    }

    // --- Users ---
    public boolean addUser(String phoneNumber, String username, String password) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put(KEY_PHONE_NUMBER, phoneNumber);
        values.put(KEY_USERNAME, username);
        values.put(KEY_PASSWORD, password); // In a real app, hash the password!

        // Check if phone number already exists
        Cursor cursor = db.query(TABLE_USERS, new String[]{KEY_ID}, KEY_PHONE_NUMBER + " = ?",
                new String[]{phoneNumber}, null, null, null);
        if (cursor.moveToFirst()) {
            cursor.close();
            return false; // Phone number already exists
        }
        cursor.close();

        long result = db.insert(TABLE_USERS, null, values);
        return result != -1;
    }

    public boolean checkUser(String username, String password) {
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = db.query(TABLE_USERS, new String[]{KEY_ID},
                KEY_USERNAME + " = ? AND " + KEY_PASSWORD + " = ?",
                new String[]{username, password}, null, null, null);

        int cursorCount = cursor.getCount();
        cursor.close();
        return cursorCount > 0;
    }


    // --- Bookings ---
    public void addBooking(int movieId, String seatNumber) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put(KEY_MOVIE_ID, movieId);
        values.put(KEY_SEAT_NUMBER, seatNumber);
        db.insert(TABLE_BOOKINGS, null, values);
    }

    public List<String> getSoldSeats(int movieId) {
        List<String> soldSeats = new ArrayList<>();
        String selectQuery = "SELECT " + KEY_SEAT_NUMBER + " FROM " + TABLE_BOOKINGS + " WHERE " + KEY_MOVIE_ID + " = " + movieId;

        SQLiteDatabase db = this.getReadableDatabase();
        Cursor c = db.rawQuery(selectQuery, null);

        if (c.moveToFirst()) {
            do {
                soldSeats.add(c.getString(c.getColumnIndexOrThrow(KEY_SEAT_NUMBER)));
            } while (c.moveToNext());
        }
        c.close();
        return soldSeats;
    }
}
