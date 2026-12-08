package com.example.mobile_booking_application;

import android.content.Intent;
import android.content.SharedPreferences;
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

import com.google.android.material.appbar.MaterialToolbar;
import com.google.android.material.button.MaterialButton;
import com.google.android.material.navigation.NavigationView;
import com.google.android.material.textfield.TextInputEditText;

public class DeleteAccountActivity extends AppCompatActivity {

    DrawerLayout drawerLayout;
    NavigationView navigationView;
    MaterialToolbar toolbar;

    TextInputEditText etConfirmPassword;
    MaterialButton btnConfirmDelete, btnCancelDelete;

    private String userId;
    private String username;
    private String userRole;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_delete_account);

        SharedPreferences preferences =
                getSharedPreferences("OfficeBookingPrefs", MODE_PRIVATE);

        userRole = getIntent().getStringExtra("USER_ROLE");
        if (userRole == null) {
            userRole = preferences.getString("USER_ROLE", "Employee");
        }

        userId = getIntent().getStringExtra("USER_ID");
        if (userId == null) {
            userId = preferences.getString("USER_ID", "");
        }

        username = getIntent().getStringExtra("USERNAME");
        if (username == null) {
            username = preferences.getString("USERNAME", "");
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
                } else if (id == R.id.nav_all_bookings && isManager) {
                    openPage(ManagerAllBookings.class);
                } else if (id == R.id.nav_logout) {
                    preferences.edit().clear().apply();
                    Intent intent = new Intent(DeleteAccountActivity.this, MainActivity.class);
                    intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
                    startActivity(intent);
                    finish();
                } else if (id == R.id.nav_delete_account) {
                    drawerLayout.closeDrawers();
                }
                return true;
            });
        }

        etConfirmPassword = findViewById(R.id.etConfirmPassword);
        btnConfirmDelete = findViewById(R.id.btnConfirmDelete);
        btnCancelDelete = findViewById(R.id.btnCancelDelete);

        btnConfirmDelete.setOnClickListener(v -> {
            String enteredPassword = etConfirmPassword.getText() != null
                    ? etConfirmPassword.getText().toString().trim()
                    : "";

            if (enteredPassword.isEmpty()) {
                Toast.makeText(this, "Please enter your password to confirm deletion", Toast.LENGTH_SHORT).show();
                return;
            }

            btnConfirmDelete.setEnabled(false);

            ApiClient.deleteAccount(DeleteAccountActivity.this, userId, username, (success, message) -> {
                runOnUiThread(() -> {
                    btnConfirmDelete.setEnabled(true);
                    Toast.makeText(DeleteAccountActivity.this, message, Toast.LENGTH_LONG).show();

                    if (success) {
                        preferences.edit().clear().apply();

                        Intent intent = new Intent(DeleteAccountActivity.this, MainActivity.class);
                        intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
                        startActivity(intent);
                        finish();
                    }
                });
            });
        });

        btnCancelDelete.setOnClickListener(v -> finish());
    }

    private void openPage(Class<?> destination) {
        Intent intent = new Intent(DeleteAccountActivity.this, destination);
        intent.putExtra("USER_ROLE", userRole);
        intent.putExtra("USER_ID", userId);
        intent.putExtra("USERNAME", username);
        startActivity(intent);
        if (drawerLayout != null) {
            drawerLayout.closeDrawers();
        }
    }
}
