
package com.example.mobile_booking_application;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;

public class DatabaseActivity extends SQLiteOpenHelper {

    private static final String DATABASE_NAME = "OfficeBooking.db";
    private static final int DATABASE_VERSION = 1;

    public DatabaseActivity(Context context) {
        super(context, DATABASE_NAME, null, DATABASE_VERSION);
    }

    @Override
    public void onConfigure(SQLiteDatabase db) {
        super.onConfigure(db);
        db.setForeignKeyConstraintsEnabled(true);
    }

    @Override
    public void onCreate(SQLiteDatabase db) {

        // Create rooms table only if it does not already exist
        db.execSQL(
                "CREATE TABLE IF NOT EXISTS rooms (" +
                        "room_id INTEGER PRIMARY KEY AUTOINCREMENT, " +
                        "room_name TEXT NOT NULL UNIQUE)"
        );

        // Create bookings table only if it does not already exist
        db.execSQL(
                "CREATE TABLE IF NOT EXISTS bookings (" +
                        "booking_id INTEGER PRIMARY KEY AUTOINCREMENT, " +
                        "user_id TEXT NOT NULL, " +
                        "booking_date TEXT NOT NULL, " +
                        "booking_time TEXT NOT NULL, " +
                        "room_id INTEGER NOT NULL, " +
                        "FOREIGN KEY(room_id) REFERENCES rooms(room_id) " +
                        "ON DELETE RESTRICT)"
        );

        // Insert default rooms
        insertDefaultRooms(db);
    }

    // Insert default rooms without creating duplicates
    private void insertDefaultRooms(SQLiteDatabase db) {

        insertRoom(db, "Seminar Room 1");
        insertRoom(db, "Seminar Room 2");
        insertRoom(db, "Meeting Room 1");
        insertRoom(db, "Meeting Room 2");
        insertRoom(db, "Meeting Room 3");
        insertRoom(db, "Meeting Room 4");
    }

    // Insert a room
    private void insertRoom(SQLiteDatabase db, String roomName) {

        ContentValues values = new ContentValues();
        values.put("room_name", roomName);

        db.insertWithOnConflict(
                "rooms",
                null,
                values,
                SQLiteDatabase.CONFLICT_IGNORE
        );
    }

    // Add default rooms even when database already exists
    public void addDefaultRooms() {

        SQLiteDatabase db = getWritableDatabase();

        insertDefaultRooms(db);
    }

    // Add a booking
    public long addBooking(String userId, String date,
                           String time, int roomId) {

        SQLiteDatabase db = getWritableDatabase();

        ContentValues values = new ContentValues();
        values.put("user_id", userId);
        values.put("booking_date", date);
        values.put("booking_time", time);
        values.put("room_id", roomId);

        return db.insert("bookings", null, values);
    }

    // Retrieve bookings for one user
    public Cursor getUserBookings(String userId) {

        SQLiteDatabase db = getReadableDatabase();

        return db.rawQuery(
                "SELECT b.booking_id, b.user_id, " +
                        "b.booking_date, b.booking_time, " +
                        "b.room_id, r.room_name " +
                        "FROM bookings b " +
                        "INNER JOIN rooms r ON b.room_id = r.room_id " +
                        "WHERE b.user_id = ? " +
                        "ORDER BY b.booking_date, b.booking_time",
                new String[]{userId}
        );
    }

    // Retrieve all rooms
    public Cursor getAllRooms() {

        SQLiteDatabase db = getReadableDatabase();

        return db.rawQuery(
                "SELECT room_id, room_name FROM rooms",
                null
        );
    }

    // Delete a booking belonging to a specific user
    public int deleteBooking(int bookingId, String userId) {

        SQLiteDatabase db = getWritableDatabase();

        return db.delete(
                "bookings",
                "booking_id = ? AND user_id = ?",
                new String[]{
                        String.valueOf(bookingId),
                        userId
                }
        );
    }

    @Override
    public void onUpgrade(SQLiteDatabase db,
                          int oldVersion, int newVersion) {

        // Add database migration logic here when the schema changes.
    }
}
