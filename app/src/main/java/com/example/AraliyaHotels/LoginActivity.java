package com.example.AraliyaHotels;

import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.text.InputType;
import android.text.TextUtils;
import android.util.Patterns;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;
import android.net.Uri;

import androidx.appcompat.app.AppCompatActivity;

import org.json.JSONObject;

import java.io.BufferedReader;
import java.io.DataOutputStream;
import java.io.InputStreamReader;
import java.net.HttpURLConnection;
import java.net.URL;

public class LoginActivity extends AppCompatActivity {

    private EditText usernameInput, emailInput, passwordInput;
    private Button loginBtn;
    private TextView ForgetPassword, signInText;

    private ImageView togglePassword,google,facebook;

    private boolean isPasswordVisible = false;


    private static final String SUPABASE_URL = "https://gcpaddkwnqmikrdesnvf.supabase.co";
    private static final String SUPABASE_ANON_KEY = "eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9.eyJpc3MiOiJzdXBhYmFzZSIsInJlZiI6ImdjcGFkZGt3bnFtaWtyZGVzbnZmIiwicm9sZSI6ImFub24iLCJpYXQiOjE3NTUxOTk2NjEsImV4cCI6MjA3MDc3NTY2MX0.cki-AIVjOicQNJxiwoR-OHhHmHS2BfZENvCgqbw1-kA";

    private static final String[] ADMIN_EMAILS = {"prasaththilina98@gmail.com"};

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_login);

        usernameInput = findViewById(R.id.username);
        emailInput = findViewById(R.id.emailInput);
        passwordInput = findViewById(R.id.passwordInput);
        loginBtn = findViewById(R.id.loginBtn);
        ForgetPassword = findViewById(R.id.ForgetPassword);
        signInText = findViewById(R.id.signInText);
        togglePassword = findViewById(R.id.togglePassword);
        google = findViewById(R.id.google);
        facebook = findViewById(R.id.facebook);

        togglePassword.setOnClickListener(v -> {
            if (isPasswordVisible) {
                passwordInput.setInputType(InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_VARIATION_PASSWORD);
                togglePassword.setImageResource(R.drawable.ic_eye_off);
                isPasswordVisible = false;
            } else {
                passwordInput.setInputType(InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_VARIATION_VISIBLE_PASSWORD);
                togglePassword.setImageResource(R.drawable.ic_eye_on);
                isPasswordVisible = true;
            }
            passwordInput.setSelection(passwordInput.getText().length());
        });

        loginBtn.setOnClickListener(v -> attemptLogin());
        signInText.setOnClickListener(v -> startActivity(new Intent(LoginActivity.this, SignActivity.class)));
        ForgetPassword.setOnClickListener(v -> startActivity(new Intent(LoginActivity.this, ForgetPasswordActivity.class)));
        google.setOnClickListener(view -> {
            String url = "https://www.araliyaresorts.com/";
            Intent intent = new Intent(Intent.ACTION_VIEW);
            intent.setData(Uri.parse(url));
            startActivity(intent);
        });
        facebook.setOnClickListener(view -> {
            String url = "https://www.facebook.com/araliyaresorts";
            Intent intent = new Intent(Intent.ACTION_VIEW);
            intent.setData(Uri.parse(url));
            startActivity(intent);
        });
    }

    private void attemptLogin() {
        String username = usernameInput.getText().toString().trim();
        String email = emailInput.getText().toString().trim();
        String password = passwordInput.getText().toString().trim();

        if (TextUtils.isEmpty(username)) {
            usernameInput.setError("Enter username");
            return;
        }
        if (TextUtils.isEmpty(email)) {
            emailInput.setError("Enter email");
            return;
        }
        if (!Patterns.EMAIL_ADDRESS.matcher(email).matches()) {
            emailInput.setError("Invalid email");
            return;
        }
        if (TextUtils.isEmpty(password)) {
            passwordInput.setError("Enter password");
            return;
        }

        if (isAdminEmail(email)) {
            Toast.makeText(this, "Please use the Admin app to login", Toast.LENGTH_SHORT).show();
            return;
        }

        new Thread(() -> login(username, email, password)).start();
    }

    private boolean isAdminEmail(String email) {
        for (String adminEmail : ADMIN_EMAILS) {
            if (email.equals(adminEmail)) return true;
        }
        return false;
    }

    private void login(String username, String email, String password) {
        try {
            URL url = new URL(SUPABASE_URL + "/auth/v1/token?grant_type=password");
            HttpURLConnection conn = (HttpURLConnection) url.openConnection();
            conn.setRequestMethod("POST");
            conn.setRequestProperty("Content-Type", "application/json");
            conn.setRequestProperty("apikey", SUPABASE_ANON_KEY);
            conn.setDoOutput(true);

            JSONObject json = new JSONObject();
            json.put("email", email);
            json.put("password", password);

            DataOutputStream out = new DataOutputStream(conn.getOutputStream());
            out.writeBytes(json.toString());
            out.flush();
            out.close();

            int responseCode = conn.getResponseCode();
            BufferedReader reader = new BufferedReader(
                    new InputStreamReader(responseCode >= 200 && responseCode < 300
                            ? conn.getInputStream() : conn.getErrorStream()));

            StringBuilder response = new StringBuilder();
            String line;
            while ((line = reader.readLine()) != null) {
                response.append(line);
            }
            reader.close();

            if (responseCode >= 200 && responseCode < 300) {
                JSONObject responseJson = new JSONObject(response.toString());
                JSONObject user = responseJson.getJSONObject("user");
                String userEmail = user.getString("email");
                String userId = user.getString("id");

                if (!isAdminEmail(userEmail)) {
                    // Save user session with username and other details
                    SharedPreferences prefs = getSharedPreferences("user_session", MODE_PRIVATE);
                    SharedPreferences.Editor editor = prefs.edit();
                    editor.putString("user_id", userId);
                    editor.putString("username", username);  // Save the entered username
                    editor.putString("email", userEmail);    // Save email separately
                    editor.apply();

                    runOnUiThread(() -> {
                        Toast.makeText(LoginActivity.this, "Welcome " + username + "!", Toast.LENGTH_SHORT).show();
                        startActivity(new Intent(LoginActivity.this, MainActivity.class));
                        finish();
                    });
                } else {
                    runOnUiThread(() ->
                            Toast.makeText(LoginActivity.this, "Please use Admin app", Toast.LENGTH_SHORT).show()
                    );
                }

            } else {
                runOnUiThread(() ->
                        Toast.makeText(LoginActivity.this, "Invalid credentials", Toast.LENGTH_SHORT).show()
                );
            }

        } catch (Exception e) {
            e.printStackTrace();
            runOnUiThread(() ->
                    Toast.makeText(LoginActivity.this, "Error: " + e.getMessage(), Toast.LENGTH_SHORT).show()
            );
        }
    }
}