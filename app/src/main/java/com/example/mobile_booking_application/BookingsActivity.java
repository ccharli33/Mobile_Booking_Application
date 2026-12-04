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

public class BookingsActivity extends AppCompatActivity {

    DrawerLayout drawerLayout;
    NavigationView navigationView;
    MaterialToolbar toolbar;

    RecyclerView rvMyBookings;
    TextView tvEmptyBookings;

    private DatabaseActivity dbHelper;
    private String currentUserId;
    private String userRole;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_bookings);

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
                    openPage(MakeBookingActivity.class);
                } else if (id == R.id.nav_my_bookings) {
                    drawerLayout.closeDrawers();
                } else if (id == R.id.nav_all_bookings && isManager) {
                    openPage(ManagerAllBookings.class);
                } else if (id == R.id.nav_logout) {
                    preferences.edit().clear().apply();
                    Intent intent = new Intent(BookingsActivity.this, MainActivity.class);
                    intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
                    startActivity(intent);
                    finish();
                }
                return true;
            });
        }

        dbHelper = new DatabaseActivity(this);

        rvMyBookings = findViewById(R.id.rvMyBookings);
        tvEmptyBookings = findViewById(R.id.tvEmptyBookings);

        rvMyBookings.setLayoutManager(new LinearLayoutManager(this));

        loadUserBookings();
    }

    private void openPage(Class<?> destination) {
        Intent intent = new Intent(BookingsActivity.this, destination);
        intent.putExtra("USER_ROLE", userRole);
        intent.putExtra("USER_ID", currentUserId);
        startActivity(intent);
        if (drawerLayout != null) {
            drawerLayout.closeDrawers();
        }
    }

    private void loadUserBookings() {
        ArrayList<UserBooking> userBookings = new ArrayList<>();
        Cursor cursor = dbHelper.getUserBookings(currentUserId);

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
                    String userId = uIdIdx != -1 ? cursor.getString(uIdIdx) : currentUserId;
                    String date = dateIdx != -1 ? cursor.getString(dateIdx) : "";
                    String time = timeIdx != -1 ? cursor.getString(timeIdx) : "";
                    int roomId = rIdIdx != -1 ? cursor.getInt(rIdIdx) : 0;
                    String roomName = nameIdx != -1 ? cursor.getString(nameIdx) : "Room";

                    userBookings.add(new UserBooking(bookingId, userId, date, time, roomId, roomName));
                }
            } finally {
                cursor.close();
            }
        }

        if (userBookings.isEmpty()) {
            tvEmptyBookings.setVisibility(View.VISIBLE);
            rvMyBookings.setVisibility(View.GONE);
        } else {
            tvEmptyBookings.setVisibility(View.GONE);
            rvMyBookings.setVisibility(View.VISIBLE);

            UserBookingAdapter adapter = new UserBookingAdapter(userBookings, booking -> {
                int deleted = dbHelper.deleteBooking(booking.getBookingId(), currentUserId);
                if (deleted > 0) {
                    Toast.makeText(BookingsActivity.this, "Booking canceled", Toast.LENGTH_SHORT).show();
                    loadUserBookings();
                } else {
                    Toast.makeText(BookingsActivity.this, "Failed to cancel booking", Toast.LENGTH_SHORT).show();
                }
            });

            rvMyBookings.setAdapter(adapter);
        }
    }
}
