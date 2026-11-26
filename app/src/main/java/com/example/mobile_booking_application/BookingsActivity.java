package com.example.mobile_booking_application;


import android.app.DatePickerDialog;
import android.os.Bundle;
import android.widget.ArrayAdapter;
import android.widget.AutoCompleteTextView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.android.material.button.MaterialButton;
import com.google.android.material.textfield.TextInputEditText;

import java.util.ArrayList;
import java.util.Calendar;
import java.util.List;
import java.util.Locale;

public class BookingsActivity extends AppCompatActivity {

    TextInputEditText etBookingDate;
    AutoCompleteTextView spStartTime, spEndTime, spRoomType;

    RecyclerView rvAvailableRooms;
    TextView tvRoomCount;
    MaterialButton btnSearchRooms;

    ArrayList<Room> allRooms = new ArrayList<>();
    RoomAdapter roomAdapter;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_bookings);

        etBookingDate = findViewById(R.id.etBookingDate);
        spStartTime = findViewById(R.id.spStartTime);
        spEndTime = findViewById(R.id.spEndTime);
        spRoomType = findViewById(R.id.spRoomType);

        rvAvailableRooms = findViewById(R.id.rvAvailableRooms);
        tvRoomCount = findViewById(R.id.tvRoomCount);
        btnSearchRooms = findViewById(R.id.btnSearchRooms);

        rvAvailableRooms.setLayoutManager(
                new LinearLayoutManager(this));

        setupDropdowns();
        setupDatePicker();
        loadDummyRooms();

        roomAdapter = new RoomAdapter(new ArrayList<>(allRooms));
        rvAvailableRooms.setAdapter(roomAdapter);

        updateRoomCount(allRooms.size());

        btnSearchRooms.setOnClickListener(v -> searchRooms());
    }

    private void setupDropdowns() {

        String[] times = {
                "08:00", "09:00", "10:00", "11:00",
                "12:00", "13:00", "14:00", "15:00",
                "16:00", "17:00", "18:00"
        };

        String[] roomTypes = {
                "All Rooms",
                "Meeting Room",
                "Seminar Room"
        };

        setDropdown(spStartTime, times);
        setDropdown(spEndTime, times);
        setDropdown(spRoomType, roomTypes);

        spRoomType.setText("All Rooms", false);
        spStartTime.setText("09:00", false);
        spEndTime.setText("10:00", false);
    }

    private void setDropdown(
            AutoCompleteTextView view, String[] items) {

        ArrayAdapter<String> adapter =
                new ArrayAdapter<>(
                        this,
                        android.R.layout.simple_dropdown_item_1line,
                        items
                );

        view.setAdapter(adapter);
        view.setOnClickListener(v -> view.showDropDown());
    }

    private void setupDatePicker() {

        etBookingDate.setOnClickListener(v -> {

            Calendar calendar = Calendar.getInstance();

            DatePickerDialog dialog = new DatePickerDialog(
                    this,
                    (view, year, month, day) -> {

                        String date = String.format(
                                Locale.UK,
                                "%02d/%02d/%04d",
                                day, month + 1, year
                        );

                        etBookingDate.setText(date);
                    },
                    calendar.get(Calendar.YEAR),
                    calendar.get(Calendar.MONTH),
                    calendar.get(Calendar.DAY_OF_MONTH)
            );

            dialog.getDatePicker().setMinDate(
                    System.currentTimeMillis() - 1000
            );

            dialog.show();
        });
    }

    private void loadDummyRooms() {

        allRooms.clear();

        allRooms.add(new Room(
                1,
                "Seminar Room 1",
                "First Floor • East Wing",
                "Conference Room", 12, true));

        allRooms.add(new Room(
                2,
                "Seminar Room 2",
                "Second Floor • West Wing",
                "Meeting Room", 8, true));

        allRooms.add(new Room(
                3,
                "Meeting Room 1",
                "Ground Floor • Main Building",
                "Training Room", 20, true));

        allRooms.add(new Room(
                4,
                "Meeting Room 2",
                "First Floor • North Wing",
                "Private Office", 2, true));

        allRooms.add(new Room(
                5,
                "Meeting Room 3",
                "Second Floor • East Wing",
                "Meeting Room", 6, true));
    }

    private void searchRooms() {

        String date = etBookingDate.getText().toString();
        String start = spStartTime.getText().toString();
        String end = spEndTime.getText().toString();
        String type = spRoomType.getText().toString();

        if (date.isEmpty()) {
            etBookingDate.setError("Please select a date");
            return;
        }

        if (start.isEmpty() || end.isEmpty()) {
            Toast.makeText(this,
                    "Please select start and end times",
                    Toast.LENGTH_SHORT).show();
            return;
        }

        if (start.compareTo(end) >= 0) {
            Toast.makeText(this,
                    "End time must be after start time",
                    Toast.LENGTH_SHORT).show();
            return;
        }

        ArrayList<Room> filteredRooms = new ArrayList<>();

        for (Room room : allRooms) {

            boolean matchesType =
                    type.equals("All Rooms") ||
                            room.getType().equals(type);

            // Dummy availability:
            // All rooms are currently considered available.
            if (matchesType && room.isAvailable()) {
                filteredRooms.add(room);
            }
        }

        roomAdapter = new RoomAdapter(filteredRooms);
        rvAvailableRooms.setAdapter(roomAdapter);

        updateRoomCount(filteredRooms.size());

        if (filteredRooms.isEmpty()) {
            Toast.makeText(this,
                    "No available rooms found",
                    Toast.LENGTH_SHORT).show();
        }
    }

    private void updateRoomCount(int count) {
        tvRoomCount.setText(
                count + (count == 1 ? " room found" : " rooms found")
        );
    }
}

