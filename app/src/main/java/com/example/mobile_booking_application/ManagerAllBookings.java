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

import java.util.ArrayList;

public class ManagerAllBookings extends AppCompatActivity {

    DrawerLayout drawerLayout;
    NavigationView navigationView;
    MaterialToolbar toolbar;

    RecyclerView rvAllBookings;
    TextView tvEmptyAllBookings;

    private DatabaseActivity dbHelper;
    private String currentUserId;
    private String userRole;
    private String username;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_manager_all_bookings);

        SharedPreferences preferences =
                getSharedPreferences("OfficeBookingPrefs", MODE_PRIVATE);

        userRole = getIntent().getStringExtra("USER_ROLE");
        if (userRole == null) {
            userRole = preferences.getString("USER_ROLE", "Employee");
        }

        currentUserId = getIntent().getStringExtra("USER_ID");
        if (currentUserId == null || currentUserId.isEmpty()) {
            currentUserId = preferences.getString("USER_ID", "user1");
        }

        username = getIntent().getStringExtra("USERNAME");
        if (username == null || username.isEmpty()) {
            username = preferences.getString("USERNAME", "User");
        }

        // Verify Manager access
        if (!userRole.equalsIgnoreCase("Manager")) {
            Toast.makeText(this, "Access restricted to Managers", Toast.LENGTH_SHORT).show();
            finish();
            return;
        }

        // Connect drawer and toolbar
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
                    openPage(MakeBookingActivity.class);
                } else if (id == R.id.nav_my_bookings) {
                    openPage(BookingsActivity.class);
                } else if (id == R.id.nav_all_bookings) {
                    drawerLayout.closeDrawers();
                } else if (id == R.id.nav_logout) {
                    preferences.edit().clear().apply();
                    Intent intent = new Intent(ManagerAllBookings.this, MainActivity.class);
                    intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
                    startActivity(intent);
                    finish();
                } else if (id == R.id.nav_delete_account) {
                    openPage(DeleteAccountActivity.class);
                }
                return true;
            });
        }

        dbHelper = new DatabaseActivity(this);

        rvAllBookings = findViewById(R.id.rvAllBookings);
        tvEmptyAllBookings = findViewById(R.id.tvEmptyAllBookings);

        rvAllBookings.setLayoutManager(new LinearLayoutManager(this));

        loadAllUsersBookings();
    }

    private void openPage(Class<?> destination) {
        Intent intent = new Intent(ManagerAllBookings.this, destination);
        intent.putExtra("USER_ROLE", userRole);
        intent.putExtra("USER_ID", currentUserId);
        intent.putExtra("USERNAME", username);
        startActivity(intent);
        if (drawerLayout != null) {
            drawerLayout.closeDrawers();
        }
    }

    private void loadAllUsersBookings() {
        ArrayList<UserBooking> allBookingsList = new ArrayList<>();
        Cursor cursor = dbHelper.getAllBookings();

        if (cursor != null) {
            try {
                int bIdIdx = cursor.getColumnIndex("booking_id");
                int uIdIdx = cursor.getColumnIndex("user_id");
                int dateIdx = cursor.getColumnIndex("booking_date");
                int timeIdx = cursor.getColumnIndex("booking_time");
                int rIdIdx = cursor.getColumnIndex("room_id");
                int nameIdx = cursor.getColumnIndex("room_name");

                while (cursor.moveToNext()) {
                    int bookingId = bIdIdx != -1 ? cursor.getInt(bIdIdx) : 0;
                    String userId = uIdIdx != -1 ? cursor.getString(uIdIdx) : "User";
                    String date = dateIdx != -1 ? cursor.getString(dateIdx) : "";
                    String time = timeIdx != -1 ? cursor.getString(timeIdx) : "";
                    int roomId = rIdIdx != -1 ? cursor.getInt(rIdIdx) : 0;
                    String roomName = nameIdx != -1 ? cursor.getString(nameIdx) : "Room";

                    allBookingsList.add(new UserBooking(bookingId, userId, date, time, roomId, roomName));
                }
            } finally {
                cursor.close();
            }
        }

        if (allBookingsList.isEmpty()) {
            tvEmptyAllBookings.setVisibility(View.VISIBLE);
            rvAllBookings.setVisibility(View.GONE);
        } else {
            tvEmptyAllBookings.setVisibility(View.GONE);
            rvAllBookings.setVisibility(View.VISIBLE);

            ManagerBookingAdapter adapter = new ManagerBookingAdapter(allBookingsList, booking -> {
                int deleted = dbHelper.deleteAnyBooking(booking.getBookingId());
                if (deleted > 0) {
                    Toast.makeText(ManagerAllBookings.this, "Canceled booking for user " + booking.getUserId() + " (" + booking.getRoomName() + ")", Toast.LENGTH_SHORT).show();
                    loadAllUsersBookings();
                } else {
                    Toast.makeText(ManagerAllBookings.this, "Failed to cancel booking", Toast.LENGTH_SHORT).show();
                }
            });

            rvAllBookings.setAdapter(adapter);
        }
    }
}
