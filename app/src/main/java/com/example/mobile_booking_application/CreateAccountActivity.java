package com.example.mobile_booking_application;

import android.os.Bundle;
import android.widget.ArrayAdapter;
import android.widget.AutoCompleteTextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.google.android.material.button.MaterialButton;
import com.google.android.material.textfield.TextInputEditText;

import org.json.JSONObject;

public class CreateAccountActivity extends AppCompatActivity {

    TextInputEditText etUsername, etPassword, etFirstname, etLastname, etEmail, etContact;
    AutoCompleteTextView spUserRole;
    MaterialButton btnRegister;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_create_account);

        etUsername = findViewById(R.id.etUsername);
        etPassword = findViewById(R.id.etPassword);
        etFirstname = findViewById(R.id.etFirstname);
        etLastname = findViewById(R.id.etLastname);
        etEmail = findViewById(R.id.etEmail);
        etContact = findViewById(R.id.etContact);
        spUserRole = findViewById(R.id.spUserRole);
        btnRegister = findViewById(R.id.btnRegister);

        String[] roles = {"Employee", "Manager"};

        ArrayAdapter<String> roleAdapter = new ArrayAdapter<>(
                this,
                android.R.layout.simple_dropdown_item_1line,
                roles
        );
        spUserRole.setAdapter(roleAdapter);
        spUserRole.setText("Employee", false);
        spUserRole.setOnClickListener(v -> spUserRole.showDropDown());

        btnRegister.setOnClickListener(v -> registerAccount());
    }

    private void registerAccount() {

        String username = getInputValue(etUsername);
        String password = getInputValue(etPassword);
        String firstname = getInputValue(etFirstname);
        String lastname = getInputValue(etLastname);
        String email = getInputValue(etEmail);
        String contact = getInputValue(etContact);
        String userRole = spUserRole.getText() != null ? spUserRole.getText().toString().trim() : "Employee";

        if (username.isEmpty() || password.isEmpty()) {
            Toast.makeText(this, "Username and Password are required", Toast.LENGTH_SHORT).show();
            return;
        }

        try {
            JSONObject user = new JSONObject();
            user.put("username", username);
            user.put("password", password);
            user.put("firstname", firstname);
            user.put("lastname", lastname);
            user.put("email", email);
            user.put("contact", contact);
            user.put("usertype", userRole);

            btnRegister.setEnabled(false);

            ApiClient.register(CreateAccountActivity.this, user, (success, message) -> runOnUiThread(() -> {
                btnRegister.setEnabled(true);
                Toast.makeText(CreateAccountActivity.this, message, Toast.LENGTH_LONG).show();

                if (success) {
                    finish();
                }
            }));

        } catch (Exception e) {
            Toast.makeText(this, "Error preparing account data", Toast.LENGTH_SHORT).show();
        }
    }

    private String getInputValue(TextInputEditText editText) {
        return editText != null && editText.getText() != null
                ? editText.getText().toString().trim()
                : "";
    }
}
