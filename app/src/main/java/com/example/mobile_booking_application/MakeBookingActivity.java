package com.example.mobile_booking_application;

import android.app.DatePickerDialog;
import android.content.Intent;
import android.content.SharedPreferences;
import android.database.Cursor;
import android.os.Bundle;
import android.view.View;
import android.widget.ArrayAdapter;
import android.widget.AutoCompleteTextView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.ActionBarDrawerToggle;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.GravityCompat;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.drawerlayout.widget.DrawerLayout;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.android.material.appbar.MaterialToolbar;
import com.google.android.material.button.MaterialButton;
import com.google.android.material.navigation.NavigationView;
import com.google.android.material.textfield.TextInputEditText;

import java.util.ArrayList;
import java.util.Calendar;
import java.util.Locale;

public class MakeBookingActivity extends AppCompatActivity {

    DrawerLayout drawerLayout;
    NavigationView navigationView;
    MaterialToolbar toolbar;

    TextInputEditText etBookingDate;
    AutoCompleteTextView spStartTime, spEndTime, spRoomType;

    RecyclerView rvAvailableRooms;
    TextView tvRoomCount;
    MaterialButton btnSearchRooms;

    ArrayList<Room> allRooms = new ArrayList<>();
    RoomAdapter roomAdapter;

    private DatabaseActivity dbHelper;
    private String currentUserId;
    private String userRole;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_make_booking);

        SharedPreferences preferences =
                getSharedPreferences("OfficeBookingPrefs", MODE_PRIVATE);

        // Get logged-in user's role and ID
        userRole = getIntent().getStringExtra("USER_ROLE");
        if (userRole == null) {
            userRole = preferences.getString("USER_ROLE", "Employee");
        }

        currentUserId = getIntent().getStringExtra("USER_ID");
        if (currentUserId == null || currentUserId.isEmpty()) {
            currentUserId = preferences.getString("USER_ID", "user1");
        }

        // Connect drawer and toolbar elements
        drawerLayout = findViewById(R.id.drawer_layout);
        navigationView = findViewById(R.id.navigation_view);
        toolbar = findViewById(R.id.toolbar);

        if (drawerLayout != null) {
            ViewCompat.setOnApplyWindowInsetsListener(drawerLayout, (v, insets) -> {
                Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
                v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
                return insets;
            });
        }

        if (drawerLayout != null && toolbar != null && navigationView != null) {
            boolean isManager = userRole.equalsIgnoreCase("Manager");

            navigationView.getMenu()
                    .findItem(R.id.nav_all_bookings)
                    .setVisible(isManager);

            navigationView.getMenu()
                    .findItem(R.id.nav_cancel_bookings)
                    .setVisible(isManager);

            View headerView = navigationView.getHeaderView(0);
            if (headerView != null) {
                TextView tvUserRole = headerView.findViewById(R.id.nav_user_role);
                if (tvUserRole != null) {
                    tvUserRole.setText(getString(R.string.user_role_format, userRole));
                }
            }

            ActionBarDrawerToggle toggle = new ActionBarDrawerToggle(
                    this, drawerLayout, toolbar,
                    R.string.navigation_drawer_open,
                    R.string.navigation_drawer_close
            );
            drawerLayout.addDrawerListener(toggle);
            toggle.syncState();

            toolbar.setNavigationOnClickListener(v ->
                    drawerLayout.openDrawer(GravityCompat.START)
            );

            navigationView.setNavigationItemSelectedListener(item -> {
                int id = item.getItemId();

                if (id == R.id.nav_home) {
                    openPage(HomeActivity.class);
                } else if (id == R.id.nav_make_booking) {
                    drawerLayout.closeDrawers();
                } else if (id == R.id.nav_my_bookings) {
                    openPage(BookingsActivity.class);
                } else if (id == R.id.nav_all_bookings && isManager) {
                    openPage(ManagerAllBookings.class);
                } else if (id == R.id.nav_logout) {
                    preferences.edit().clear().apply();
                    Intent intent = new Intent(MakeBookingActivity.this, MainActivity.class);
                    intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
                    startActivity(intent);
                    finish();
                }
                return true;
            });
        }

        dbHelper = new DatabaseActivity(this);

        // Insert default rooms if they do not already exist
        dbHelper.addDefaultRooms();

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

        // Load rooms from SQLite database
        loadRoomsFromDatabase();

        roomAdapter = new RoomAdapter(new ArrayList<>(allRooms));
        rvAvailableRooms.setAdapter(roomAdapter);

        updateRoomCount(allRooms.size());

        btnSearchRooms.setOnClickListener(v -> searchRooms());
    }

    private void openPage(Class<?> destination) {
        Intent intent = new Intent(MakeBookingActivity.this, destination);
        intent.putExtra("USER_ROLE", userRole);
        intent.putExtra("USER_ID", currentUserId);
        startActivity(intent);
        if (drawerLayout != null) {
            drawerLayout.closeDrawers();
        }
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
                "Conference Room",
                "Training Room",
                "Private Office"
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

    private void loadRoomsFromDatabase() {

        allRooms.clear();

        Cursor cursor = dbHelper.getAllRooms();

        if (cursor != null) {

            try {
                while (cursor.moveToNext()) {

                    int roomId = cursor.getInt(
                            cursor.getColumnIndexOrThrow("room_id"));

                    String roomName = cursor.getString(
                            cursor.getColumnIndexOrThrow("room_name"));

                    // Create Room object using database information
                    allRooms.add(new Room(
                            roomId,
                            roomName,
                            "",
                            roomName,
                            0,
                            true
                    ));
                }
            } finally {
                cursor.close();
            }
        }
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
