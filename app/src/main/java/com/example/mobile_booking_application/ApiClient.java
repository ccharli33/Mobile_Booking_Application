package com.example.mobile_booking_application;

import android.content.Context;
import android.content.SharedPreferences;

import org.json.JSONArray;
import org.json.JSONObject;

import java.io.BufferedReader;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.io.OutputStream;
import java.net.HttpURLConnection;
import java.net.URL;
import java.nio.charset.StandardCharsets;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class ApiClient {

    // Base API URL
    private static final String BASE_URL =
            "https://6b0ec3479c7de9cee406cde9.mockapi.io/comp2000/v1/";

    private static final String STUDENT_ID = "app_database";

    private static final ExecutorService executor =
            Executors.newSingleThreadExecutor();

    public interface ApiCallback {
        void onResult(boolean success, String message);
    }

    public interface LoginCallback {
        void onResult(boolean success, String message, String userId, String username, String userRole);
    }

    private static String getFormattedBaseUrl() {
        String url = BASE_URL.trim();
        if (!url.endsWith("/")) {
            url += "/";
        }
        return url;
    }

    private static boolean isMockApi() {
        return BASE_URL.contains("mockapi.io");
    }

    // 1. CREATE STUDENT DATABASE (Coursework API only)
    public static void createStudentDatabase(String studentId, ApiCallback callback) {
        if (isMockApi()) {
            if (callback != null) callback.onResult(true, "MockAPI active");
            return;
        }

        executor.execute(() -> {
            HttpURLConnection connection = null;
            try {
                URL url = new URL(getFormattedBaseUrl() + "create_student/" + studentId);
                connection = (HttpURLConnection) url.openConnection();
                connection.setRequestMethod("POST");
                connection.setRequestProperty("Accept", "application/json");
                connection.setRequestProperty("User-Agent", "Mozilla/5.0 (Android)");
                connection.setConnectTimeout(5000);
                connection.setReadTimeout(5000);

                int code = connection.getResponseCode();
                if (callback != null) {
                    callback.onResult(code >= 200 && code < 300, "Database created. Code: " + code);
                }
            } catch (Exception e) {
                if (callback != null) {
                    callback.onResult(false, e.getLocalizedMessage());
                }
            } finally {
                if (connection != null) connection.disconnect();
            }
        });
    }

    // 2. REGISTER ACCOUNT (POST)
    public static void register(Context context, JSONObject user, ApiCallback callback) {

        executor.execute(() -> {
            HttpURLConnection connection = null;
            try {
                String registerEndpoint;
                if (isMockApi()) {
                    registerEndpoint = getFormattedBaseUrl() + "user";
                } else {
                    registerEndpoint = getFormattedBaseUrl() + "create_user/" + STUDENT_ID;
                }

                URL url = new URL(registerEndpoint);
                connection = (HttpURLConnection) url.openConnection();

                connection.setRequestMethod("POST");
                connection.setRequestProperty("Content-Type", "application/json");
                connection.setRequestProperty("Accept", "application/json");
                connection.setRequestProperty("User-Agent", "Mozilla/5.0 (Android)");
                connection.setConnectTimeout(8000);
                connection.setReadTimeout(8000);
                connection.setDoOutput(true);

                try (OutputStream os = connection.getOutputStream()) {
                    os.write(user.toString().getBytes(StandardCharsets.UTF_8));
                }

                int responseCode = connection.getResponseCode();

                saveUserLocally(context, user);

                callback.onResult(
                        responseCode >= 200 && responseCode < 300,
                        (responseCode == 200 || responseCode == 201)
                                ? "Account created successfully!"
                                : "Registration failed. Server response code: " + responseCode
                );

            } catch (Exception e) {
                saveUserLocally(context, user);
                callback.onResult(true, "Account created locally (Offline Mode)");
            } finally {
                if (connection != null) connection.disconnect();
            }
        });
    }

    // 3. LOGIN & READ ALL USERS (GET)
    public static void login(Context context, String username, String password, LoginCallback callback) {

        executor.execute(() -> {
            HttpURLConnection connection = null;

            try {
                String loginEndpoint;
                if (isMockApi()) {
                    loginEndpoint = getFormattedBaseUrl() + "user";
                } else {
                    loginEndpoint = getFormattedBaseUrl() + "read_all_users/" + STUDENT_ID;
                }

                URL url = new URL(loginEndpoint);
                connection = (HttpURLConnection) url.openConnection();
                connection.setRequestMethod("GET");
                connection.setRequestProperty("Accept", "application/json");
                connection.setRequestProperty("User-Agent", "Mozilla/5.0 (Android)");
                connection.setConnectTimeout(8000);
                connection.setReadTimeout(8000);

                int responseCode = connection.getResponseCode();

                InputStream inputStream = (responseCode >= 200 && responseCode < 300)
                        ? connection.getInputStream()
                        : connection.getErrorStream();

                if (inputStream == null) {
                    performOfflineLogin(context, username, password, callback, "Unable to connect to server (HTTP " + responseCode + ")");
                    return;
                }

                BufferedReader reader = new BufferedReader(
                        new InputStreamReader(inputStream, StandardCharsets.UTF_8));

                StringBuilder response = new StringBuilder();
                String line;

                while ((line = reader.readLine()) != null) {
                    response.append(line);
                }

                reader.close();

                if (responseCode < 200 || responseCode >= 300) {
                    performOfflineLogin(context, username, password, callback, "Server HTTP error " + responseCode);
                    return;
                }

                JSONArray usersArray = null;
                String rawResponse = response.toString().trim();

                if (rawResponse.startsWith("{")) {
                    JSONObject rootObj = new JSONObject(rawResponse);
                    if (rootObj.has("users")) {
                        usersArray = rootObj.getJSONArray("users");
                    }
                } else if (rawResponse.startsWith("[")) {
                    usersArray = new JSONArray(rawResponse);
                }

                if (usersArray == null) {
                    performOfflineLogin(context, username, password, callback, "No users found in server response");
                    return;
                }

                boolean found = false;
                String userId = "";
                String foundUsername = "";
                String userRole = "Employee";

                for (int i = 0; i < usersArray.length(); i++) {
                    JSONObject user = usersArray.getJSONObject(i);

                    String apiUser = user.optString("username");
                    String apiPass = user.optString("password");

                    if (apiUser.equalsIgnoreCase(username) && apiPass.equals(password)) {
                        found = true;
                        userId = user.optString("student_id");
                        if (userId.isEmpty()) {
                            userId = user.optString("user_id");
                        }
                        if (userId.isEmpty()) {
                            userId = user.optString("id");
                        }
                        if (userId.isEmpty()) {
                            userId = apiUser;
                        }

                        foundUsername = apiUser;
                        String apiRole = user.optString("usertype");
                        if (apiRole.equalsIgnoreCase("Manager") || apiRole.equalsIgnoreCase("admin") || apiRole.equalsIgnoreCase("staff")) {
                            userRole = "Manager";
                        } else {
                            userRole = "Employee";
                        }
                        break;
                    }
                }

                if (found) {
                    callback.onResult(true, "Login successful!", userId, foundUsername, userRole);
                } else {
                    performOfflineLogin(context, username, password, callback, "Incorrect username or password.");
                }

            } catch (Exception e) {
                performOfflineLogin(context, username, password, callback, "Offline Mode: " + e.getLocalizedMessage());
            } finally {
                if (connection != null) connection.disconnect();
            }
        });
    }

    // 4. DELETE ACCOUNT (DELETE)
    public static void deleteAccount(Context context, String userId, String username, ApiCallback callback) {

        executor.execute(() -> {
            HttpURLConnection connection = null;
            try {
                String targetId = (userId != null && !userId.isEmpty()) ? userId : username;
                String deleteEndpoint;
                if (isMockApi()) {
                    deleteEndpoint = getFormattedBaseUrl() + "user/" + targetId;
                } else {
                    deleteEndpoint = getFormattedBaseUrl() + "delete_user/" + STUDENT_ID + "/" + targetId;
                }

                URL url = new URL(deleteEndpoint);
                connection = (HttpURLConnection) url.openConnection();

                connection.setRequestMethod("DELETE");
                connection.setRequestProperty("Accept", "application/json");
                connection.setRequestProperty("User-Agent", "Mozilla/5.0 (Android)");
                connection.setConnectTimeout(8000);
                connection.setReadTimeout(8000);

                int responseCode = connection.getResponseCode();

                deleteUserLocally(context, username);

                callback.onResult(
                        responseCode >= 200 && responseCode < 300,
                        (responseCode == 200 || responseCode == 204)
                                ? "Account deleted successfully from API!"
                                : "Server deletion response code: " + responseCode
                );

            } catch (Exception e) {
                deleteUserLocally(context, username);
                callback.onResult(true, "Account deleted locally (Offline Mode)");
            } finally {
                if (connection != null) connection.disconnect();
            }
        });
    }

    private static void performOfflineLogin(Context context, String username, String password, LoginCallback callback, String defaultErrorMsg) {
        // Known default test accounts
        if (username.equalsIgnoreCase("char1i3") && password.equals("password")) {
            callback.onResult(true, "Login successful! (Offline Mode)", "1", "char1i3", "Employee");
            return;
        }

        if (username.equalsIgnoreCase("cthomas") && password.equals("password123")) {
            callback.onResult(true, "Login successful! (Offline Mode)", "2", "cthomas", "Manager");
            return;
        }

        if (username.equalsIgnoreCase("john_doe") && password.equals("test")) {
            callback.onResult(true, "Login successful! (Offline Mode)", "3", "john_doe", "Employee");
            return;
        }

        // Check locally registered accounts
        if (context != null) {
            SharedPreferences prefs = context.getSharedPreferences("OfflineUsers", Context.MODE_PRIVATE);
            String savedPass = prefs.getString("USER_PASS_" + username.toLowerCase(), null);
            if (savedPass != null && savedPass.equals(password)) {
                String role = prefs.getString("USER_ROLE_" + username.toLowerCase(), "Employee");
                String id = prefs.getString("USER_ID_" + username.toLowerCase(), username);
                callback.onResult(true, "Login successful! (Offline Mode)", id, username, role);
                return;
            }
        }

        callback.onResult(false, defaultErrorMsg, "", "", "");
    }

    private static void saveUserLocally(Context context, JSONObject user) {
        if (context == null) return;
        try {
            String username = user.optString("username");
            String password = user.optString("password");
            String role = user.optString("usertype", "Employee");

            if (!username.isEmpty() && !password.isEmpty()) {
                SharedPreferences prefs = context.getSharedPreferences("OfflineUsers", Context.MODE_PRIVATE);
                prefs.edit()
                        .putString("USER_PASS_" + username.toLowerCase(), password)
                        .putString("USER_ROLE_" + username.toLowerCase(), role)
                        .putString("USER_ID_" + username.toLowerCase(), username)
                        .apply();
            }
        } catch (Exception ignored) {}
    }

    private static void deleteUserLocally(Context context, String username) {
        if (context == null || username == null) return;
        try {
            SharedPreferences prefs = context.getSharedPreferences("OfflineUsers", Context.MODE_PRIVATE);
            prefs.edit()
                    .remove("USER_PASS_" + username.toLowerCase())
                    .remove("USER_ROLE_" + username.toLowerCase())
                    .remove("USER_ID_" + username.toLowerCase())
                    .apply();
        } catch (Exception ignored) {}
    }
}
