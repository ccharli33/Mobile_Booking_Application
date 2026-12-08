package com.example.mobile_booking_application;

public class UserBooking {

    private int bookingId;
    private String userId;
    private String date;
    private String time;
    private int roomId;
    private String roomName;

    public UserBooking(int bookingId, String userId, String date, String time, int roomId, String roomName) {
        this.bookingId = bookingId;
        this.userId = userId;
        this.date = date;
        this.time = time;
        this.roomId = roomId;
        this.roomName = roomName;
    }

    public int getBookingId() {
        return bookingId;
    }

    public String getUserId() {
        return userId;
    }

    public String getDate() {
        return date;
    }

    public String getTime() {
        return time;
    }

    public int getRoomId() {
        return roomId;
    }

    public String getRoomName() {
        return roomName;
    }
}
