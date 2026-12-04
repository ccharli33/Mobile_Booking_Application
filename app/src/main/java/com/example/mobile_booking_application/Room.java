package com.example.mobile_booking_application;

public class Room {

    private int roomId;
    private String name;
    private String location;
    private String type;
    private int capacity;
    private boolean available;

    public Room(int roomId, String name, String location,
                String type, int capacity, boolean available) {

        this.roomId = roomId;
        this.name = name;
        this.location = location;
        this.type = type;
        this.capacity = capacity;
        this.available = available;
    }

    // Get room ID
    public int getRoomId() {
        return roomId;
    }

    // Get room name
    public String getName() {
        return name;
    }

    // Get location
    public String getLocation() {
        return location;
    }

    // Get room type
    public String getType() {
        return type;
    }

    // Get capacity
    public int getCapacity() {
        return capacity;
    }

    // Check availability
    public boolean isAvailable() {
        return available;
    }

    // Set availability
    public void setAvailable(boolean available) {
        this.available = available;
    }
}
