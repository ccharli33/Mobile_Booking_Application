package com.example.mobile_booking_application;

import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.view.MenuItem;

import androidx.appcompat.app.AppCompatActivity;
import androidx.drawerlayout.widget.DrawerLayout;

import com.google.android.material.appbar.MaterialToolbar;
import com.google.android.material.navigation.NavigationView;

public class HomeActivity extends AppCompatActivity {

    // Declare variables
    DrawerLayout drawerLayout;
    NavigationView navigationView;
    MaterialToolbar toolbar;

    String userRole;

    // Load home page
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_home);

        // Connect to XML elements
        drawerLayout = findViewById(R.id.drawer_layout);
        navigationView = findViewById(R.id.navigation_view);
        toolbar = findViewById(R.id.toolbar);

        // Get the logged-in user's role
        SharedPreferences preferences =
                getSharedPreferences("OfficeBookingPrefs", MODE_PRIVATE);

        userRole = getIntent().getStringExtra("USER_ROLE");

        if (userRole == null) {
            userRole = preferences.getString("USER_ROLE", "Employee");
        }

        // Show or hide Manager options
        boolean isManager = userRole.equalsIgnoreCase("Manager");

        navigationView.getMenu()
                .findItem(R.id.nav_all_bookings)
                .setVisible(isManager);

        navigationView.getMenu()
                .findItem(R.id.nav_cancel_bookings)
                .setVisible(isManager);

        // Open drawer when menu icon is clicked
        toolbar.setNavigationOnClickListener(v ->
                drawerLayout.openDrawer(
                        androidx.core.view.GravityCompat.START
                )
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
    }

    private void openPage(Class<?> destination) {

        Intent intent = new Intent(HomeActivity.this, destination);

        intent.putExtra("USER_ROLE", userRole);

        startActivity(intent);

        drawerLayout.closeDrawers();
    }
}
