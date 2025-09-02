package com.example.AraliyaHotels;

import android.content.Intent;
import android.content.SharedPreferences;
import android.os.AsyncTask;
import android.os.Bundle;
import android.text.InputType;
import android.text.TextUtils;
import android.text.method.HideReturnsTransformationMethod;
import android.text.method.PasswordTransformationMethod;
import android.util.Patterns;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import com.example.AraliyaHotels.Fragment.HomeFragment;

import org.json.JSONObject;

import java.io.BufferedReader;
import java.io.DataOutputStream;
import java.io.InputStreamReader;
import java.net.HttpURLConnection;
import java.net.URL;

public class SignActivity extends AppCompatActivity {

    private EditText USERNAME, email, password, Confirmpassword;
    private Button signInText;
    private ImageView togglePasswordVisibility, toggleConfirmPasswordVisibility;

    private boolean isPasswordVisible = false;
    private boolean isConfirmPasswordVisible = false;

    private static final String SUPABASE_URL = "https://gcpaddkwnqmikrdesnvf.supabase.co";
    private static final String SUPABASE_ANON_KEY =
            "eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9.eyJpc3MiOiJzdXBhYmFzZSIsInJlZiI6ImdjcGFkZGt3bnFtaWtyZGVzbnZmIiwicm9sZSI6ImFub24iLCJpYXQiOjE3NTUxOTk2NjEsImV4cCI6MjA3MDc3NTY2MX0.cki-AIVjOicQNJxiwoR-OHhHmHS2BfZENvCgqbw1-kA";

    private static final String[] ADMIN_EMAILS = {"prasaththilina98@gmail.com"};

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_sign);

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        initializeViews();

        setupPasswordToggles();

        setupClickListeners();

        setupEditTextFocusListeners();
    }

    private void initializeViews() {
        USERNAME = findViewById(R.id.USERNAME);
        email = findViewById(R.id.email);
        password = findViewById(R.id.password);
        Confirmpassword = findViewById(R.id.Confirmpassword);
        signInText = findViewById(R.id.signInText);
        togglePasswordVisibility = findViewById(R.id.togglePasswordVisibility);
        toggleConfirmPasswordVisibility = findViewById(R.id.toggleConfirmPasswordVisibility);
    }

    private void setupPasswordToggles() {
        togglePasswordVisibility.setOnClickListener(v -> {
            if (isPasswordVisible) {
                password.setTransformationMethod(PasswordTransformationMethod.getInstance());
                password.setInputType(InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_VARIATION_PASSWORD);
                togglePasswordVisibility.setImageResource(R.drawable.ic_eye_off);
                isPasswordVisible = false;
            } else {
                password.setTransformationMethod(HideReturnsTransformationMethod.getInstance());
                password.setInputType(InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_VARIATION_VISIBLE_PASSWORD);
                togglePasswordVisibility.setImageResource(R.drawable.ic_eye_on);
                isPasswordVisible = true;
            }
            password.setSelection(password.getText().length());
        });

        toggleConfirmPasswordVisibility.setOnClickListener(v -> {
            if (isConfirmPasswordVisible) {
                Confirmpassword.setTransformationMethod(PasswordTransformationMethod.getInstance());
                Confirmpassword.setInputType(InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_VARIATION_PASSWORD);
                toggleConfirmPasswordVisibility.setImageResource(R.drawable.ic_eye_off);
                isConfirmPasswordVisible = false;
            } else {
                Confirmpassword.setTransformationMethod(HideReturnsTransformationMethod.getInstance());
                Confirmpassword.setInputType(InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_VARIATION_VISIBLE_PASSWORD);
                toggleConfirmPasswordVisibility.setImageResource(R.drawable.ic_eye_on);
                isConfirmPasswordVisible = true;
            }
            Confirmpassword.setSelection(Confirmpassword.getText().length());
        });
    }

    private void setupClickListeners() {
        signInText.setOnClickListener(v -> registerUser());
    }

    private void setupEditTextFocusListeners() {
        USERNAME.setOnFocusChangeListener((v, hasFocus) -> {
            if (hasFocus && USERNAME.getText().toString().equals("USERNAME")) {
                USERNAME.setText("");
            }
        });

        email.setOnFocusChangeListener((v, hasFocus) -> {
            if (hasFocus && email.getText().toString().equals("EMAIL")) {
                email.setText("");
            }
        });

        password.setOnFocusChangeListener((v, hasFocus) -> {
            if (hasFocus && password.getText().toString().equals("PASSWORD")) {
                password.setText("");
            }
        });

        Confirmpassword.setOnFocusChangeListener((v, hasFocus) -> {
            if (hasFocus && Confirmpassword.getText().toString().equals("CONFIRM PASSWORD")) {
                Confirmpassword.setText("");
            }
        });
    }

    private void registerUser() {
        String usernameStr = USERNAME.getText().toString().trim();
        String emailStr = email.getText().toString().trim();
        String passwordStr = password.getText().toString().trim();
        String confirmPasswordStr = Confirmpassword.getText().toString().trim();

        if (isAdminEmail(emailStr)) {
            Toast.makeText(this, "This email cannot be registered. Please use the Admin app.", Toast.LENGTH_LONG).show();
            return;
        }

        if (!validateInput(usernameStr, emailStr, passwordStr, confirmPasswordStr)) {
            return;
        }

        new RegisterUserTask().execute(emailStr, passwordStr, usernameStr);
    }

    private boolean isAdminEmail(String email) {
        for (String adminEmail : ADMIN_EMAILS) {
            if (email.equalsIgnoreCase(adminEmail)) {
                return true;
            }
        }
        return false;
    }

    private boolean validateInput(String username, String email, String password, String confirmPassword) {
        if (TextUtils.isEmpty(username) || username.equals("USERNAME")) {
            USERNAME.setError("Please enter a username");
            USERNAME.requestFocus();
            return false;
        }
        if (TextUtils.isEmpty(email) || email.equals("EMAIL")) {
            this.email.setError("Please enter an email address");
            this.email.requestFocus();
            return false;
        }
        if (!Patterns.EMAIL_ADDRESS.matcher(email).matches()) {
            this.email.setError("Please enter a valid email address");
            this.email.requestFocus();
            return false;
        }
        if (TextUtils.isEmpty(password) || password.equals("PASSWORD")) {
            this.password.setError("Please enter a password");
            this.password.requestFocus();
            return false;
        }
        if (password.length() < 8) {
            this.password.setError("Password must be at least 8 characters long");
            this.password.requestFocus();
            return false;
        }
        if (TextUtils.isEmpty(confirmPassword) || confirmPassword.equals("CONFIRM PASSWORD")) {
            Confirmpassword.setError("Please confirm your password");
            Confirmpassword.requestFocus();
            return false;
        }
        if (!password.equals(confirmPassword)) {
            Confirmpassword.setError("Passwords do not match");
            Confirmpassword.requestFocus();
            return false;
        }
        return true;
    }

    private class RegisterUserTask extends AsyncTask<String, Void, String> {
        private String registeredUsername;
        private String registeredEmail;

        @Override
        protected void onPreExecute() {
            signInText.setEnabled(false);
            signInText.setText("SIGNING UP...");
        }

        @Override
        protected String doInBackground(String... params) {
            try {
                String email = params[0];
                String password = params[1];
                String username = params[2];

                registeredUsername = username;
                registeredEmail = email;

                JSONObject jsonPayload = new JSONObject();
                jsonPayload.put("email", email);
                jsonPayload.put("password", password);

                JSONObject userMetadata = new JSONObject();
                userMetadata.put("username", username);
                jsonPayload.put("data", userMetadata);

                URL url = new URL(SUPABASE_URL + "/auth/v1/signup");
                HttpURLConnection connection = (HttpURLConnection) url.openConnection();
                connection.setRequestMethod("POST");
                connection.setRequestProperty("Content-Type", "application/json");
                connection.setRequestProperty("apikey", SUPABASE_ANON_KEY);
                connection.setRequestProperty("Authorization", "Bearer " + SUPABASE_ANON_KEY);
                connection.setDoOutput(true);

                DataOutputStream outputStream = new DataOutputStream(connection.getOutputStream());
                outputStream.writeBytes(jsonPayload.toString());
                outputStream.flush();
                outputStream.close();

                int responseCode = connection.getResponseCode();
                BufferedReader reader;
                if (responseCode >= 200 && responseCode < 300) {
                    reader = new BufferedReader(new InputStreamReader(connection.getInputStream()));
                } else {
                    reader = new BufferedReader(new InputStreamReader(connection.getErrorStream()));
                }

                StringBuilder response = new StringBuilder();
                String line;
                while ((line = reader.readLine()) != null) {
                    response.append(line);
                }
                reader.close();

                if (responseCode >= 200 && responseCode < 300) {
                    return "SUCCESS";
                } else {
                    try {
                        JSONObject errorResponse = new JSONObject(response.toString());
                        return "ERROR: " + errorResponse.optString("error_description",
                                errorResponse.optString("message", "Registration failed"));
                    } catch (Exception e) {
                        return "ERROR: Registration failed. Please try again.";
                    }
                }

            } catch (Exception e) {
                e.printStackTrace();
                return "ERROR: " + e.getMessage();
            }
        }

        @Override
        protected void onPostExecute(String result) {
            signInText.setEnabled(true);
            signInText.setText("SIGN UP");

            if (result.equals("SUCCESS")) {
                SharedPreferences prefs = getSharedPreferences("user_prefs", MODE_PRIVATE);
                SharedPreferences.Editor editor = prefs.edit();
                editor.putString("username", registeredUsername);
                editor.putString("email", registeredEmail);
                editor.apply();

                Toast.makeText(SignActivity.this,
                        "Registration successful! Please check your email to verify your account.",
                        Toast.LENGTH_LONG).show();

                Intent intent = new Intent(SignActivity.this, HomeFragment.class);
                startActivity(intent);
                finish();
            } else {
                String errorMessage = result.startsWith("ERROR: ") ?
                        result.substring(7) : "Registration failed. Please try again.";
                Toast.makeText(SignActivity.this, errorMessage, Toast.LENGTH_LONG).show();
            }
        }
    }
}
