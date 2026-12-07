package com.example.mobile_booking_application;

import android.content.Intent;
import android.content.SharedPreferences;
import android.database.Cursor;
import android.os.Bundle;
import android.view.View;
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
import com.google.android.material.navigation.NavigationView;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.HashSet;
import java.util.Locale;

public class HomeActivity extends AppCompatActivity {

    // Declare variables
    DrawerLayout drawerLayout;
    NavigationView navigationView;
    MaterialToolbar toolbar;

    TextView tvWelcomeName, tvTodayDate, tvTodayRoomCount, tvEmptyTodayRooms;
    RecyclerView rvTodayAvailableRooms;

    String userRole;
    String userId;
    String username;

    private DatabaseActivity dbHelper;
    private RoomAdapter roomAdapter;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_home);

        // Connect XML elements
        drawerLayout = findViewById(R.id.drawer_layout);
        navigationView = findViewById(R.id.navigation_view);
        toolbar = findViewById(R.id.toolbar);

        tvWelcomeName = findViewById(R.id.tvWelcomeName);
        tvTodayDate = findViewById(R.id.tvTodayDate);
        tvTodayRoomCount = findViewById(R.id.tvTodayRoomCount);
        tvEmptyTodayRooms = findViewById(R.id.tvEmptyTodayRooms);
        rvTodayAvailableRooms = findViewById(R.id.rvTodayAvailableRooms);

        rvTodayAvailableRooms.setLayoutManager(new LinearLayoutManager(this));

        // Ensure top toolbar does not collide with system status bar
        ViewCompat.setOnApplyWindowInsetsListener(drawerLayout, (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        // Get logged-in user credentials
        SharedPreferences preferences =
                getSharedPreferences("OfficeBookingPrefs", MODE_PRIVATE);

        userRole = getIntent().getStringExtra("USER_ROLE");
        if (userRole == null) {
            userRole = preferences.getString("USER_ROLE", "Employee");
        }

        userId = getIntent().getStringExtra("USER_ID");
        if (userId == null) {
            userId = preferences.getString("USER_ID", "user1");
        }

        username = getIntent().getStringExtra("USERNAME");
        if (username == null || username.isEmpty()) {
            username = preferences.getString("USERNAME", "User");
        }

        // Set personalized welcome heading
        tvWelcomeName.setText(getString(R.string.welcome_user_format, username));

        SimpleDateFormat dateFormat = new SimpleDateFormat("dd/MM/yyyy", Locale.UK);
        String todayDateStr = dateFormat.format(new Date());
        tvTodayDate.setText("Available Rooms Today (" + todayDateStr + ")");

        // Display user role in navigation header
        View headerView = navigationView.getHeaderView(0);
        if (headerView != null) {
            TextView tvUserRole = headerView.findViewById(R.id.nav_user_role);
            if (tvUserRole != null) {
                tvUserRole.setText(getString(R.string.user_role_format, userRole));
            }
        }

        // Show or hide Manager options
        boolean isManager = userRole.equalsIgnoreCase("Manager");

        navigationView.getMenu()
                .findItem(R.id.nav_all_bookings)
                .setVisible(isManager);

        navigationView.getMenu()
                .findItem(R.id.nav_cancel_bookings)
                .setVisible(isManager);

        // Configure ActionBarDrawerToggle for smooth navigation drawer integration
        ActionBarDrawerToggle toggle = new ActionBarDrawerToggle(
                this,
                drawerLayout,
                toolbar,
                R.string.navigation_drawer_open,
                R.string.navigation_drawer_close
        );
        drawerLayout.addDrawerListener(toggle);
        toggle.syncState();

        // Open drawer when menu icon is clicked
        toolbar.setNavigationOnClickListener(v ->
                drawerLayout.openDrawer(GravityCompat.START)
        );

        // Handle menu selections
        navigationView.setNavigationItemSelectedListener(item -> {

            int id = item.getItemId();

            if (id == R.id.nav_home) {
                drawerLayout.closeDrawers();
            }

            else if (id == R.id.nav_make_booking) {
                openPage(MakeBookingActivity.class);
            }

            else if (id == R.id.nav_my_bookings) {
                openPage(BookingsActivity.class);
            }

            else if (id == R.id.nav_all_bookings && isManager) {
                openPage(ManagerAllBookings.class);
            }

            else if (id == R.id.nav_logout) {

                preferences.edit().clear().apply();

                Intent intent = new Intent(
                        HomeActivity.this,
                        MainActivity.class
                );

                intent.setFlags(
                        Intent.FLAG_ACTIVITY_NEW_TASK |
                                Intent.FLAG_ACTIVITY_CLEAR_TASK
                );

                startActivity(intent);
                finish();
            }

            return true;
        });

        dbHelper = new DatabaseActivity(this);
        dbHelper.addDefaultRooms();

        loadTodayAvailableRooms(todayDateStr);
    }

    private void loadTodayAvailableRooms(String todayDateStr) {
        ArrayList<Room> allRooms = new ArrayList<>();
        Cursor cursor = dbHelper.getAllRooms();

        if (cursor != null) {
            try {
                int idIdx = cursor.getColumnIndex("room_id");
                int nameIdx = cursor.getColumnIndex("room_name");
                int locIdx = cursor.getColumnIndex("location");
                int typeIdx = cursor.getColumnIndex("type");
                int capIdx = cursor.getColumnIndex("capacity");

                while (cursor.moveToNext()) {
                    int roomId = idIdx != -1 ? cursor.getInt(idIdx) : 0;
                    String roomName = nameIdx != -1 ? cursor.getString(nameIdx) : "Room";

                    String location = (locIdx != -1 && !cursor.isNull(locIdx))
                            ? cursor.getString(locIdx)
                            : (roomName.contains("Seminar 1") ? "First Floor • East Wing"
                            : roomName.contains("Seminar 2") ? "Second Floor • West Wing"
                            : roomName.contains("1") ? "Ground Floor • Main Building"
                            : roomName.contains("2") ? "First Floor • North Wing"
                            : "Second Floor • East Wing");

                    String type = (typeIdx != -1 && !cursor.isNull(typeIdx))
                            ? cursor.getString(typeIdx)
                            : (roomName.contains("Seminar") ? "Seminar Room" : "Meeting Room");

                    int capacity = (capIdx != -1 && !cursor.isNull(capIdx))
                            ? cursor.getInt(capIdx)
                            : (roomName.contains("1") ? 12 : roomName.contains("2") ? 8 : 10);

                    allRooms.add(new Room(roomId, roomName, location, type, capacity, true));
                }
            } finally {
                cursor.close();
            }
        }

        HashSet<Integer> bookedIds = dbHelper.getBookedRoomIds(todayDateStr, "");
        ArrayList<Room> availableToday = new ArrayList<>();

        for (Room room : allRooms) {
            if (!bookedIds.contains(room.getRoomId())) {
                room.setAvailable(true);
                availableToday.add(room);
            }
        }

        if (availableToday.isEmpty()) {
            tvEmptyTodayRooms.setVisibility(View.VISIBLE);
            rvTodayAvailableRooms.setVisibility(View.GONE);
            tvTodayRoomCount.setText("0 rooms available");
        } else {
            tvEmptyTodayRooms.setVisibility(View.GONE);
            rvTodayAvailableRooms.setVisibility(View.VISIBLE);
            tvTodayRoomCount.setText(availableToday.size() + (availableToday.size() == 1 ? " room available" : " rooms available"));

            roomAdapter = new RoomAdapter(availableToday, room -> {
                long bookingId = dbHelper.addBooking(userId, todayDateStr, "09:00", room.getRoomId());
                if (bookingId != -1) {
                    Toast.makeText(HomeActivity.this, "Successfully booked " + room.getName() + " for today!", Toast.LENGTH_LONG).show();
                    loadTodayAvailableRooms(todayDateStr);
                } else {
                    Toast.makeText(HomeActivity.this, "Failed to book room", Toast.LENGTH_SHORT).show();
                }
            });

            rvTodayAvailableRooms.setAdapter(roomAdapter);
        }
    }

    private void openPage(Class<?> destination) {
        Intent intent = new Intent(HomeActivity.this, destination);
        intent.putExtra("USER_ROLE", userRole);
        intent.putExtra("USER_ID", userId);
        intent.putExtra("USERNAME", username);
        startActivity(intent);
        drawerLayout.closeDrawers();
    }
}
