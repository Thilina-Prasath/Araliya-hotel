package com.example.AraliyaHotels.Fragment;

import android.app.Activity;
import android.content.ActivityNotFoundException;
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.speech.RecognizerIntent;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.view.inputmethod.EditorInfo;
import android.view.inputmethod.InputMethodManager;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.cardview.widget.CardView;
import androidx.fragment.app.Fragment;

import com.example.AraliyaHotels.AraliyaRedActivity;
import com.example.AraliyaHotels.BeachResortActivity;
import com.example.AraliyaHotels.GreenCityActivity;
import com.example.AraliyaHotels.GreenHillsActivity;
import com.example.AraliyaHotels.MainActivity;
import com.example.AraliyaHotels.R;
import com.example.AraliyaHotels.SuduAraliyaActivity;

import java.util.ArrayList;
import java.util.Locale;

public class HomeFragment extends Fragment {

    TextView ab1, hs1, ag1, gc1, arl1, usernameTextView;

    private EditText searchEditText;
    private ImageView clearSearchButton;

    private CardView araliyaBeachCard;
    private CardView hotelSuduAraliyaCard;
    private CardView araliyaGreenHillsCard;
    private CardView araliyaGreenCityCard;
    private CardView araliyaRedCard;

    private LinearLayout wifiAmenity;
    private LinearLayout poolAmenity;
    private LinearLayout spaAmenity;
    private LinearLayout restaurantAmenity;

    private static final int VOICE_SEARCH_REQUEST_CODE = 1001;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {

        View view = inflater.inflate(R.layout.fragment_home, container, false);

        initializeViews(view);
        setupSearchBar();
        setupHotelCards();
        setupAmenities();
        displayUsername();

        return view;
    }

    private void initializeViews(View view) {
        searchEditText = view.findViewById(R.id.searchEditText);
        usernameTextView = view.findViewById(R.id.usernameTextView);
        ab1 = view.findViewById(R.id.ab1);
        hs1 = view.findViewById(R.id.hs1);
        ag1 = view.findViewById(R.id.ag1);
        gc1 = view.findViewById(R.id.gc1);
        arl1 = view.findViewById(R.id.arl1);
    }

    private void displayUsername() {
        // Get username from SharedPreferences
        if (getActivity() != null) {
            SharedPreferences prefs = getActivity().getSharedPreferences("user_session", Context.MODE_PRIVATE);
            String username = prefs.getString("username", "Guest");
            usernameTextView.setText(username);
        } else {
            usernameTextView.setText("Guest");
        }
    }

    private void setupSearchBar() {
        searchEditText.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {}

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
                if (s.length() > 2) {
                    showSearchSuggestions(s.toString());
                }
            }

            @Override
            public void afterTextChanged(Editable s) {}
        });

        searchEditText.setOnEditorActionListener((v, actionId, event) -> {
            if (actionId == EditorInfo.IME_ACTION_SEARCH) {
                performSearch(searchEditText.getText().toString());
                hideKeyboard();
                return true;
            }
            return false;
        });
    }

    private void setupHotelCards() {
        ab1.setOnClickListener(v -> {
            Intent intent = new Intent(getActivity(), BeachResortActivity.class);
            startActivity(intent);
        });

        hs1.setOnClickListener(v -> {
            Intent intent = new Intent(getActivity(), SuduAraliyaActivity.class);
            startActivity(intent);
        });

        // Araliya Green Hills
        ag1.setOnClickListener(v -> {
            Intent intent = new Intent(getActivity(), GreenHillsActivity.class);
            startActivity(intent);
        });

        gc1.setOnClickListener(v -> {
            Intent intent = new Intent(getActivity(), GreenCityActivity.class);
            startActivity(intent);
        });

        arl1.setOnClickListener(v -> {
            Intent intent = new Intent(getActivity(), AraliyaRedActivity.class);
            startActivity(intent);
        });
    }

    private void setupAmenities() {
        // Add setup code for amenities when they are initialized
        /*
        if (wifiAmenity != null) {
            wifiAmenity.setOnClickListener(v -> {
                showAmenityDetails("WiFi", "Free high-speed internet access");
            });
        }

        if (poolAmenity != null) {
            poolAmenity.setOnClickListener(v -> {
                showAmenityDetails("Swimming Pool", "Olympic-sized pool with bar and lounge");
            });
        }

        if (spaAmenity != null) {
            spaAmenity.setOnClickListener(v -> {
                showAmenityDetails("Spa", "Full-service spa with traditional treatments");
            });
        }

        if (restaurantAmenity != null) {
            restaurantAmenity.setOnClickListener(v -> {
                showAmenityDetails("Restaurant", "Multiple restaurants with local and international cuisine");
            });
        }
        */
    }

    private void performSearch(String query) {
        if (query.trim().isEmpty()) {
            Toast.makeText(getContext(), "Please enter a search term", Toast.LENGTH_SHORT).show();
            return;
        }

        Toast.makeText(getContext(), "Searching for: " + query, Toast.LENGTH_SHORT).show();

        String lowerQuery = query.toLowerCase();

        if (lowerQuery.contains("room") || lowerQuery.contains("suite")) {
            navigateToRooms();
        } else if (lowerQuery.contains("spa") || lowerQuery.contains("wellness")) {
            showAmenityDetails("Spa and Wellness", "Full-service spa with traditional treatments");
        } else if (lowerQuery.contains("restaurant") || lowerQuery.contains("food")) {
            showAmenityDetails("Dining", "Multiple restaurants with local and international cuisine");
        } else if (lowerQuery.contains("pool") || lowerQuery.contains("swimming")) {
            showAmenityDetails("Swimming Pool", "Olympic-sized pool with bar and lounge");
        } else {
            showGeneralSearchResults(query);
        }
    }

    private void showSearchSuggestions(String query) {
        // Implement search suggestions logic
    }

    private void navigateToHotelDetails(String hotelName, String location) {
        Toast.makeText(getContext(), "Opening " + hotelName + " details", Toast.LENGTH_SHORT).show();
    }

    private void showAmenityDetails(String amenityName, String description) {
        Toast.makeText(getContext(), amenityName + ": " + description, Toast.LENGTH_LONG).show();
    }

    private void navigateToRooms() {
        Toast.makeText(getContext(), "Opening Rooms page", Toast.LENGTH_SHORT).show();
    }

    private void showGeneralSearchResults(String query) {
        Toast.makeText(getContext(), "Showing search results for: " + query, Toast.LENGTH_SHORT).show();
    }

    private void startVoiceSearch() {
        Intent intent = new Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH);
        intent.putExtra(RecognizerIntent.EXTRA_LANGUAGE_MODEL, RecognizerIntent.LANGUAGE_MODEL_FREE_FORM);
        intent.putExtra(RecognizerIntent.EXTRA_LANGUAGE, Locale.getDefault());
        intent.putExtra(RecognizerIntent.EXTRA_PROMPT, "Speak to search...");

        try {
            startActivityForResult(intent, VOICE_SEARCH_REQUEST_CODE);
        } catch (ActivityNotFoundException e) {
            Toast.makeText(getContext(), "Voice search not supported on this device", Toast.LENGTH_SHORT).show();
        }
    }

    private void hideKeyboard() {
        if (getActivity() != null) {
            InputMethodManager imm = (InputMethodManager) getActivity().getSystemService(Context.INPUT_METHOD_SERVICE);
            if (imm != null && searchEditText != null) {
                imm.hideSoftInputFromWindow(searchEditText.getWindowToken(), 0);
            }
        }
    }

    @Override
    public void onActivityResult(int requestCode, int resultCode, @Nullable Intent data) {
        super.onActivityResult(requestCode, resultCode, data);

        if (requestCode == VOICE_SEARCH_REQUEST_CODE && resultCode == Activity.RESULT_OK && data != null) {
            ArrayList<String> results = data.getStringArrayListExtra(RecognizerIntent.EXTRA_RESULTS);
            if (results != null && !results.isEmpty()) {
                String spokenText = results.get(0);
                searchEditText.setText(spokenText);
                performSearch(spokenText);
            }
        }
    }

    @Override
    public void onResume() {
        super.onResume();
        // Refresh username display when fragment becomes visible again
        displayUsername();
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
    }
}