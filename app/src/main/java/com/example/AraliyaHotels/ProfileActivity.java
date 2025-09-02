package com.example.AraliyaHotels;

import android.content.SharedPreferences;
import android.os.AsyncTask;
import android.os.Bundle;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import org.json.JSONObject;

import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.net.HttpURLConnection;
import java.net.URL;

public class ProfileActivity extends AppCompatActivity {

    private TextView usernameTextView, emailTextView;

    // Supabase configuration
    private static final String SUPABASE_URL = "https://gcpaddkwnqmikrdesnvf.supabase.co";
    private static final String SUPABASE_ANON_KEY = "eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9.eyJpc3MiOiJzdXBhYmFzZSIsInJlZiI6ImdjcGFkZGt3bnFtaWtyZGVzbnZmIiwicm9sZSI6ImFub24iLCJpYXQiOjE3NTUxOTk2NjEsImV4cCI6MjA3MDc3NTY2MX0.cki-AIVjOicQNJxiwoR-OHhHmHS2BfZENvCgqbw1-kA";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_profile);

        // Apply window insets
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        // Initialize views
        initializeViews();

        // Load user profile data
        loadUserProfile();
    }

    private void initializeViews() {
        usernameTextView = findViewById(R.id.usernameTextView);
        emailTextView = findViewById(R.id.emailTextView);
    }

    private void loadUserProfile() {
        // First try to get data from SharedPreferences (if stored during sign-in)
        SharedPreferences prefs = getSharedPreferences("user_prefs", MODE_PRIVATE);
        String storedUsername = prefs.getString("username", "");
        String storedEmail = prefs.getString("email", "");
        String accessToken = prefs.getString("access_token", "");

        if (!storedUsername.isEmpty() && !storedEmail.isEmpty()) {
            // Display stored user data
            displayUserInfo(storedUsername, storedEmail);
        } else if (!accessToken.isEmpty()) {
            // Fetch user data from Supabase using access token
            new GetUserProfileTask().execute(accessToken);
        } else {
            // No user data available - show default message
            usernameTextView.setText("Username not available");
            emailTextView.setText("Email not available");
            Toast.makeText(this, "Please sign in again", Toast.LENGTH_SHORT).show();
        }
    }

    private void displayUserInfo(String username, String email) {
        usernameTextView.setText(username);
        emailTextView.setText(email);
    }

    private class GetUserProfileTask extends AsyncTask<String, Void, String> {

        @Override
        protected String doInBackground(String... params) {
            try {
                String accessToken = params[0];

                // Create HTTP connection to get user profile
                URL url = new URL(SUPABASE_URL + "/auth/v1/user");
                HttpURLConnection connection = (HttpURLConnection) url.openConnection();
                connection.setRequestMethod("GET");
                connection.setRequestProperty("Content-Type", "application/json");
                connection.setRequestProperty("apikey", SUPABASE_ANON_KEY);
                connection.setRequestProperty("Authorization", "Bearer " + accessToken);

                // Read response
                int responseCode = connection.getResponseCode();
                BufferedReader reader;

                if (responseCode >= 200 && responseCode < 300) {
                    reader = new BufferedReader(new InputStreamReader(connection.getInputStream()));
                } else {
                    reader = new BufferedReader(new InputStreamReader(connection.getErrorStream()));
                    return "ERROR";
                }

                StringBuilder response = new StringBuilder();
                String line;
                while ((line = reader.readLine()) != null) {
                    response.append(line);
                }
                reader.close();

                if (responseCode >= 200 && responseCode < 300) {
                    return response.toString();
                } else {
                    return "ERROR";
                }

            } catch (Exception e) {
                e.printStackTrace();
                return "ERROR";
            }
        }

        @Override
        protected void onPostExecute(String result) {
            if (!result.equals("ERROR")) {
                try {
                    JSONObject userObject = new JSONObject(result);
                    String email = userObject.optString("email", "Email not available");

                    // Try to get username from user metadata
                    String username = "Username not available";
                    if (userObject.has("user_metadata")) {
                        JSONObject metadata = userObject.getJSONObject("user_metadata");
                        username = metadata.optString("username", username);
                    }

                    displayUserInfo(username, email);

                    // Store in SharedPreferences for future use
                    SharedPreferences prefs = getSharedPreferences("user_prefs", MODE_PRIVATE);
                    SharedPreferences.Editor editor = prefs.edit();
                    editor.putString("username", username);
                    editor.putString("email", email);
                    editor.apply();

                } catch (Exception e) {
                    e.printStackTrace();
                    usernameTextView.setText("Username not available");
                    emailTextView.setText("Email not available");
                }
            } else {
                usernameTextView.setText("Username not available");
                emailTextView.setText("Email not available");
                Toast.makeText(ProfileActivity.this, "Failed to load profile data", Toast.LENGTH_SHORT).show();
            }
        }
    }
}