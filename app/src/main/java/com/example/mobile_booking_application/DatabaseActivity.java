package com.example.mobile_booking_application;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;

import java.util.HashSet;

public class DatabaseActivity extends SQLiteOpenHelper {

    private static final String DATABASE_NAME = "OfficeBooking.db";
    private static final int DATABASE_VERSION = 2;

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

        // Create rooms table with detailed fields
        db.execSQL(
                "CREATE TABLE IF NOT EXISTS rooms (" +
                        "room_id INTEGER PRIMARY KEY AUTOINCREMENT, " +
                        "room_name TEXT NOT NULL UNIQUE, " +
                        "location TEXT, " +
                        "type TEXT, " +
                        "capacity INTEGER)"
        );

        // Create bookings table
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

    // Insert default rooms with complete information
    private void insertDefaultRooms(SQLiteDatabase db) {
        insertRoom(db, "Seminar Room 1", "First Floor • East Wing", "Seminar Room", 12);
        insertRoom(db, "Seminar Room 2", "Second Floor • West Wing", "Seminar Room", 8);
        insertRoom(db, "Meeting Room 1", "Ground Floor • Main Building", "Meeting Room", 20);
        insertRoom(db, "Meeting Room 2", "First Floor • North Wing", "Meeting Room", 10);
        insertRoom(db, "Meeting Room 3", "Second Floor • East Wing", "Meeting Room", 6);
        insertRoom(db, "Meeting Room 4", "Third Floor • West Wing", "Meeting Room", 15);
    }

    // Insert a room with details
    private void insertRoom(SQLiteDatabase db, String roomName, String location, String type, int capacity) {

        ContentValues values = new ContentValues();
        values.put("room_name", roomName);
        values.put("location", location);
        values.put("type", type);
        values.put("capacity", capacity);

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
        ensureColumnsExist(db);
        insertDefaultRooms(db);
    }

    private void ensureColumnsExist(SQLiteDatabase db) {
        try {
            db.execSQL("ALTER TABLE rooms ADD COLUMN location TEXT;");
        } catch (Exception ignored) {}
        try {
            db.execSQL("ALTER TABLE rooms ADD COLUMN type TEXT;");
        } catch (Exception ignored) {}
        try {
            db.execSQL("ALTER TABLE rooms ADD COLUMN capacity INTEGER;");
        } catch (Exception ignored) {}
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

    // Get set of room IDs booked for a given date and time
    public HashSet<Integer> getBookedRoomIds(String date, String time) {
        HashSet<Integer> bookedIds = new HashSet<>();
        SQLiteDatabase db = getReadableDatabase();

        String query = "SELECT room_id FROM bookings WHERE booking_date = ?";
        String[] args;

        if (time != null && !time.isEmpty()) {
            query += " AND booking_time = ?";
            args = new String[]{date, time};
        } else {
            args = new String[]{date};
        }

        Cursor cursor = db.rawQuery(query, args);

        if (cursor != null) {
            try {
                int colIndex = cursor.getColumnIndex("room_id");
                while (cursor.moveToNext()) {
                    bookedIds.add(cursor.getInt(colIndex));
                }
            } finally {
                cursor.close();
            }
        }
        return bookedIds;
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

    // Retrieve all bookings for all users (Manager View)
    public Cursor getAllBookings() {

        SQLiteDatabase db = getReadableDatabase();

        return db.rawQuery(
                "SELECT b.booking_id, b.user_id, " +
                        "b.booking_date, b.booking_time, " +
                        "b.room_id, r.room_name " +
                        "FROM bookings b " +
                        "INNER JOIN rooms r ON b.room_id = r.room_id " +
                        "ORDER BY b.booking_date, b.booking_time",
                null
        );
    }

    // Retrieve all rooms
    public Cursor getAllRooms() {

        SQLiteDatabase db = getReadableDatabase();

        try {
            return db.rawQuery(
                    "SELECT room_id, room_name, location, type, capacity FROM rooms",
                    null
            );
        } catch (Exception e) {
            return db.rawQuery(
                    "SELECT room_id, room_name FROM rooms",
                    null
            );
        }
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

    // Delete any booking by booking_id (Manager Function)
    public int deleteAnyBooking(int bookingId) {

        SQLiteDatabase db = getWritableDatabase();

        return db.delete(
                "bookings",
                "booking_id = ?",
                new String[]{
                        String.valueOf(bookingId)
                }
        );
    }

    @Override
    public void onUpgrade(SQLiteDatabase db,
                          int oldVersion, int newVersion) {

        ensureColumnsExist(db);
        insertDefaultRooms(db);
    }
}
