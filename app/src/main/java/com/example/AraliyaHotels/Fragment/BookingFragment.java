package com.example.AraliyaHotels.Fragment;

import android.app.DatePickerDialog;
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.AutoCompleteTextView;
import android.widget.Button;
import android.widget.CheckBox;
import android.widget.EditText;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;

import androidx.fragment.app.Fragment;

import com.example.AraliyaHotels.CarddetailsActivity;
import com.example.AraliyaHotels.R;
import com.example.AraliyaHotels.SupabaseClientManager;
import com.example.AraliyaHotels.model.Room;
import com.google.android.material.textfield.TextInputEditText;

import org.json.JSONArray;
import org.json.JSONObject;

import java.io.IOException;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.List;
import java.util.Locale;

import okhttp3.Call;
import okhttp3.OkHttpClient;
import okhttp3.Request;
import okhttp3.RequestBody;
import okhttp3.Response;

public class BookingFragment extends Fragment {

    private static final String TAG = "BookingFragment";

    private AutoCompleteTextView autoCompleteTextView, guestCount, extraServices, nationality, journeyHotel, journeyTourist;
    private Spinner spinnerRoom;
    private TextInputEditText checkinDate, checkoutDate;
    private EditText etSelectedRoomName, etRoomPrice, etBreakfastPrice;
    private CheckBox cbIncludeBreakfast;
    private TextView bookingSummary, tvTotalPrice;
    private Button confirmBookingBtn;

    private List<Room> roomList;
    private ArrayAdapter<Room> roomAdapter;
    private Room selectedRoom;

    private String selectedHotel = "";
    private String selectedRoomType = "";
    private String selectedGuestCount = "";
    private String selectedExtraServices = "";
    private String selectedNationality = "";
    private String selectedJourneyHotel = "";
    private String selectedJourneyTourist = "";
    private String selectedCheckinDate = "";
    private String selectedCheckoutDate = "";

    private OkHttpClient client;

    // --- UUID as string ---
    private String customerId = "";
    private String username = "";

    private final String[] hotelItems = {"Araliya Beach Resort", "Araliya Green City", "Araliya Green Hills", "Araliya Red", "Hotel Sudu Araliya"};
    private final String[] guestCountItems = {"1 Person", "2 Person", "3 Person", "4 Person", "Other"};
    private final String[] extraServicesItems = {"None", "Yoga and meditation", "PADI Approved Diving School", "Water Sport"};
    private final String[] nationalityItems = {"Sri Lankan", "Non Sri Lankan"};
    private final String[] journeyHotelItems = {"Book your airport transfer", "Car rental"};
    private final String[] journeyTouristItems = {"Bike scooter", "Car", "Three wheeler", "Bus"};

    private final SimpleDateFormat isoDateFormat = new SimpleDateFormat("yyyy-MM-dd", Locale.US);

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container, Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_booking, container, false);

        autoCompleteTextView = view.findViewById(R.id.auto_complete_textview);
        spinnerRoom = view.findViewById(R.id.spinner_room);
        guestCount = view.findViewById(R.id.guest_count);
        extraServices = view.findViewById(R.id.extra_services);
        nationality = view.findViewById(R.id.nationality);
        journeyHotel = view.findViewById(R.id.journey_hotel);
        journeyTourist = view.findViewById(R.id.journey_tourist);
        checkinDate = view.findViewById(R.id.checkin_date);
        checkoutDate = view.findViewById(R.id.checkout_date);

        etSelectedRoomName = view.findViewById(R.id.et_selected_room_name);
        etRoomPrice = view.findViewById(R.id.et_room_price);
        etBreakfastPrice = view.findViewById(R.id.et_breakfast_price);
        cbIncludeBreakfast = view.findViewById(R.id.cb_include_breakfast);
        tvTotalPrice = view.findViewById(R.id.tv_total_price);

        bookingSummary = view.findViewById(R.id.booking_summary);
        confirmBookingBtn = view.findViewById(R.id.btn_confirm_booking);

        client = SupabaseClientManager.getClient();
        roomList = new ArrayList<>();

        fetchCurrentUser();
        setupDropdowns();
        setupRoomSpinner();
        setupDatePickers();
        setupBreakfastCheckbox();
        setupConfirmButton();
        loadRooms();

        return view;
    }

    private void fetchCurrentUser() {
        try {
            SharedPreferences prefs = requireContext().getSharedPreferences("user_session", Context.MODE_PRIVATE);

            // FIXED: Changed from "customer_id" to "user_id" to match LoginActivity
            customerId = prefs.getString("user_id", "");      // Fixed key name
            username = prefs.getString("username", "");

            if (customerId.isEmpty() || username.isEmpty()) {
                Toast.makeText(requireContext(), "User not logged in", Toast.LENGTH_SHORT).show();
                Log.w(TAG, "User not logged in - missing credentials");
            } else {
                Log.d(TAG, "Fetched user - UUID: " + customerId + ", Username: " + username);
            }
        } catch (Exception e) {
            Log.e(TAG, "Error fetching user: " + e.getMessage());
            e.printStackTrace();
            Toast.makeText(requireContext(), "Error fetching user session", Toast.LENGTH_SHORT).show();
        }
    }

    private void setupDropdowns() {
        setupDropdown(autoCompleteTextView, hotelItems, "hotel");
        setupDropdown(guestCount, guestCountItems, "guests");
        setupDropdown(extraServices, extraServicesItems, "services");
        setupDropdown(nationality, nationalityItems, "nationality");
        setupDropdown(journeyHotel, journeyHotelItems, "journey_hotel");
        setupDropdown(journeyTourist, journeyTouristItems, "journey_tourist");
    }

    private void setupDropdown(AutoCompleteTextView dropdown, String[] items, String type) {
        ArrayAdapter<String> adapter = new ArrayAdapter<>(requireContext(), android.R.layout.simple_dropdown_item_1line, items);
        dropdown.setAdapter(adapter);

        dropdown.setOnItemClickListener((parent, view, position, id) -> {
            String selectedItem = parent.getItemAtPosition(position).toString();
            switch (type) {
                case "hotel": selectedHotel = selectedItem; break;
                case "guests": selectedGuestCount = selectedItem; break;
                case "services": selectedExtraServices = selectedItem; break;
                case "nationality": selectedNationality = selectedItem; break;
                case "journey_hotel": selectedJourneyHotel = selectedItem; break;
                case "journey_tourist": selectedJourneyTourist = selectedItem; break;
            }
            updateBookingSummary();
        });
    }

    private void setupRoomSpinner() {
        roomAdapter = new ArrayAdapter<Room>(requireContext(), android.R.layout.simple_spinner_item, roomList) {
            @Override
            public View getView(int position, View convertView, ViewGroup parent) {
                TextView view = (TextView) super.getView(position, convertView, parent);
                Room room = getItem(position);
                if (room != null) view.setText(room.getName());
                return view;
            }

            @Override
            public View getDropDownView(int position, View convertView, ViewGroup parent) {
                TextView view = (TextView) super.getDropDownView(position, convertView, parent);
                Room room = getItem(position);
                if (room != null) view.setText(room.getName() + " - Rs." + String.format("%.2f", room.getPrice()));
                return view;
            }
        };

        roomAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spinnerRoom.setAdapter(roomAdapter);

        spinnerRoom.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {
                selectedRoom = roomList.get(position);
                autoFillRoomDetails(selectedRoom);
                selectedRoomType = selectedRoom.getName();
                updateBookingSummary();
            }

            @Override
            public void onNothingSelected(AdapterView<?> parent) {
                clearRoomDetails();
            }
        });
    }

    private void loadRooms() {
        try {
            Request request = new Request.Builder()
                    .url(SupabaseClientManager.getSupabaseUrl() + "/rest/v1/rooms?select=*")
                    .get()
                    .addHeader("apikey", SupabaseClientManager.getSupabaseKey())
                    .addHeader("Authorization", "Bearer " + SupabaseClientManager.getSupabaseKey())
                    .build();

            client.newCall(request).enqueue(new okhttp3.Callback() {
                @Override
                public void onFailure(Call call, IOException e) {
                    requireActivity().runOnUiThread(() -> Toast.makeText(requireContext(), "Failed to load rooms", Toast.LENGTH_SHORT).show());
                    Log.e(TAG, "Failed to load rooms", e);
                }

                @Override
                public void onResponse(Call call, Response response) throws IOException {
                    final String responseBody = response.body() != null ? response.body().string() : "";
                    if (response.isSuccessful()) {
                        try {
                            JSONArray roomsArray = new JSONArray(responseBody);
                            roomList.clear();

                            for (int i = 0; i < roomsArray.length(); i++) {
                                JSONObject roomObj = roomsArray.getJSONObject(i);
                                Room room = new Room(
                                        roomObj.optString("id"),
                                        roomObj.optString("name"),
                                        roomObj.optString("description"),
                                        roomObj.optDouble("price", 0.0),
                                        roomObj.optDouble("breakfastprice", 0.0),
                                        roomObj.optString("image_url")
                                );
                                roomList.add(room);
                            }

                            requireActivity().runOnUiThread(() -> roomAdapter.notifyDataSetChanged());
                            Log.d(TAG, "Loaded " + roomList.size() + " rooms");
                        } catch (Exception e) {
                            Log.e(TAG, "Error parsing rooms: " + e.getMessage());
                        }
                    } else {
                        Log.e(TAG, "Room loading failed: " + response.code() + " - " + responseBody);
                    }
                    response.close();
                }
            });
        } catch (Exception e) {
            Log.e(TAG, "Exception loading rooms: " + e.getMessage());
        }
    }

    private void autoFillRoomDetails(Room room) {
        if (room != null) {
            etSelectedRoomName.setText(room.getName());
            etRoomPrice.setText("Rs. " + String.format("%.2f", room.getPrice()));
            etBreakfastPrice.setText("Rs. " + String.format("%.2f", room.getBreakfastPrice()));
            updateTotalPrice();
        }
    }

    private void clearRoomDetails() {
        etSelectedRoomName.setText("");
        etRoomPrice.setText("");
        etBreakfastPrice.setText("");
        tvTotalPrice.setText("Total Price: Rs. 0.00");
        selectedRoom = null;
    }

    private void setupBreakfastCheckbox() {
        cbIncludeBreakfast.setOnCheckedChangeListener((buttonView, isChecked) -> {
            updateTotalPrice();
            updateBookingSummary();
        });
    }

    private void updateTotalPrice() {
        if (selectedRoom != null) {
            double totalPrice = selectedRoom.getPrice();
            if (cbIncludeBreakfast.isChecked()) totalPrice += selectedRoom.getBreakfastPrice();
            tvTotalPrice.setText("Total Price: $ " + String.format("%.2f", totalPrice));
        }
    }

    private void setupDatePickers() {
        checkinDate.setOnClickListener(v -> showDatePicker(true));
        checkoutDate.setOnClickListener(v -> showDatePicker(false));
    }

    private void showDatePicker(boolean isCheckinDate) {
        Calendar calendar = Calendar.getInstance();
        int year = calendar.get(Calendar.YEAR);
        int month = calendar.get(Calendar.MONTH);
        int day = calendar.get(Calendar.DAY_OF_MONTH);

        DatePickerDialog datePickerDialog = new DatePickerDialog(requireContext(),
                (view, year1, monthOfYear, dayOfMonth) -> {
                    calendar.set(year1, monthOfYear, dayOfMonth);
                    String formattedDate = isoDateFormat.format(calendar.getTime());

                    if (isCheckinDate) {
                        checkinDate.setText(formattedDate);
                        selectedCheckinDate = formattedDate;
                    } else {
                        checkoutDate.setText(formattedDate);
                        selectedCheckoutDate = formattedDate;
                    }
                    updateBookingSummary();
                }, year, month, day);

        datePickerDialog.getDatePicker().setMinDate(System.currentTimeMillis() - 1000);
        datePickerDialog.show();
    }

    private void setupConfirmButton() {
        confirmBookingBtn.setOnClickListener(v -> {
            if (!validateBooking()) return;

            confirmBookingBtn.setEnabled(false);
            confirmBookingBtn.setText("Processing...");

            try {
                JSONObject bookingJson = new JSONObject();
                bookingJson.put("customer_id", customerId); // UUID string
                bookingJson.put("username", username);
                bookingJson.put("hotel", selectedHotel);
                bookingJson.put("room_type", selectedRoomType);
                bookingJson.put("check_in", selectedCheckinDate);
                bookingJson.put("check_out", selectedCheckoutDate);
                bookingJson.put("number_of_guest", selectedGuestCount);
                bookingJson.put("service", selectedExtraServices);
                bookingJson.put("nationality", selectedNationality);
                bookingJson.put("journey_plan", selectedJourneyHotel);
                bookingJson.put("spot_journey", selectedJourneyTourist);

                if (selectedRoom != null) {
                    bookingJson.put("breakfastprice", selectedRoom.getBreakfastPrice());
                    bookingJson.put("include_breakfast", cbIncludeBreakfast.isChecked());

                    double totalPrice = selectedRoom.getPrice();
                    if (cbIncludeBreakfast.isChecked()) totalPrice += selectedRoom.getBreakfastPrice();
                    bookingJson.put("total_price", totalPrice);
                }

                RequestBody body = RequestBody.create(bookingJson.toString(), okhttp3.MediaType.parse("application/json"));

                Request request = new Request.Builder()
                        .url(SupabaseClientManager.getSupabaseUrl() + "/rest/v1/booking")
                        .post(body)
                        .addHeader("apikey", SupabaseClientManager.getSupabaseKey())
                        .addHeader("Authorization", "Bearer " + SupabaseClientManager.getSupabaseKey())
                        .addHeader("Content-Type", "application/json")
                        .addHeader("Prefer", "return=minimal")
                        .build();

                client.newCall(request).enqueue(new okhttp3.Callback() {
                    @Override
                    public void onFailure(Call call, IOException e) {
                        requireActivity().runOnUiThread(() -> {
                            confirmBookingBtn.setEnabled(true);
                            confirmBookingBtn.setText("Confirm Booking");
                            Toast.makeText(requireContext(), "Booking Failed: " + e.getMessage(), Toast.LENGTH_LONG).show();
                        });
                    }

                    @Override
                    public void onResponse(Call call, Response response) throws IOException {
                        final String responseBody = response.body() != null ? response.body().string() : "";
                        requireActivity().runOnUiThread(() -> {
                            confirmBookingBtn.setEnabled(true);
                            confirmBookingBtn.setText("Confirm Booking");

                            if (response.isSuccessful()) {
                                Toast.makeText(requireContext(), "Booking Confirmed Successfully!", Toast.LENGTH_SHORT).show();
                                Intent intent = new Intent(requireContext(), CarddetailsActivity.class);
                                intent.putExtra("hotel", selectedHotel);
                                intent.putExtra("roomType", selectedRoomType);
                                intent.putExtra("checkinDate", selectedCheckinDate);
                                intent.putExtra("checkoutDate", selectedCheckoutDate);
                                intent.putExtra("guests", selectedGuestCount);
                                intent.putExtra("services", selectedExtraServices);
                                intent.putExtra("nationality", selectedNationality);
                                intent.putExtra("journeyHotel", selectedJourneyHotel);
                                intent.putExtra("journeyTourist", selectedJourneyTourist);
                                intent.putExtra("customerId", customerId);
                                intent.putExtra("username", username);

                                if (selectedRoom != null) {
                                    intent.putExtra("breakfastPrice", selectedRoom.getBreakfastPrice());
                                    intent.putExtra("includeBreakfast", cbIncludeBreakfast.isChecked());
                                    double totalPrice = selectedRoom.getPrice();
                                    if (cbIncludeBreakfast.isChecked()) totalPrice += selectedRoom.getBreakfastPrice();
                                    intent.putExtra("totalPrice", totalPrice);
                                }

                                startActivity(intent);
                            } else {
                                Toast.makeText(requireContext(), "Booking failed: " + responseBody, Toast.LENGTH_LONG).show();
                                Log.e(TAG, "Supabase error: " + response.code() + " - " + responseBody);
                            }
                        });
                        response.close();
                    }
                });

            } catch (Exception e) {
                confirmBookingBtn.setEnabled(true);
                confirmBookingBtn.setText("Confirm Booking");
                Toast.makeText(requireContext(), "Error creating booking: " + e.getMessage(), Toast.LENGTH_LONG).show();
                Log.e(TAG, "Exception in booking", e);
            }
        });
    }

    private boolean validateBooking() {
        if (selectedHotel.isEmpty()) {
            Toast.makeText(requireContext(), "Please select a hotel", Toast.LENGTH_SHORT).show();
            return false;
        }
        if (selectedRoom == null) {
            Toast.makeText(requireContext(), "Please select a room", Toast.LENGTH_SHORT).show();
            return false;
        }
        if (selectedCheckinDate.isEmpty()) {
            Toast.makeText(requireContext(), "Please select check-in date", Toast.LENGTH_SHORT).show();
            return false;
        }
        if (selectedCheckoutDate.isEmpty()) {
            Toast.makeText(requireContext(), "Please select check-out date", Toast.LENGTH_SHORT).show();
            return false;
        }
        if (selectedGuestCount.isEmpty()) {
            Toast.makeText(requireContext(), "Please select number of guests", Toast.LENGTH_SHORT).show();
            return false;
        }
        if (customerId.isEmpty()) {
            Toast.makeText(requireContext(), "User not logged in", Toast.LENGTH_SHORT).show();
            return false;
        }
        return true;
    }

    private void updateBookingSummary() {
        StringBuilder summary = new StringBuilder("Booking Summary:\n\n");
        if (!selectedHotel.isEmpty()) summary.append("Hotel: ").append(selectedHotel).append("\n");
        if (selectedRoom != null) {
            summary.append("Room: ").append(selectedRoom.getName()).append("\n");
            summary.append("Only Room Price: $ ").append(String.format("%.2f", selectedRoom.getPrice())).append("\n");
            if (cbIncludeBreakfast.isChecked()) {
                summary.append("Bed and Breakfast price: Rs.").append(String.format("%.2f", selectedRoom.getBreakfastPrice())).append("\n");
                summary.append("Total: $ ").append(String.format("%.2f", selectedRoom.getPrice() + selectedRoom.getBreakfastPrice())).append("\n");
            } else {
                summary.append("Total: $ ").append(String.format("%.2f", selectedRoom.getPrice())).append("\n");
            }
        }
        if (!selectedCheckinDate.isEmpty()) summary.append("Check-in: ").append(selectedCheckinDate).append("\n");
        if (!selectedCheckoutDate.isEmpty()) summary.append("Check-out: ").append(selectedCheckoutDate).append("\n");
        if (!selectedGuestCount.isEmpty()) summary.append("Guests: ").append(selectedGuestCount).append("\n");
        if (!selectedExtraServices.isEmpty()) summary.append("Services: ").append(selectedExtraServices).append("\n");
        if (!selectedNationality.isEmpty()) summary.append("Nationality: ").append(selectedNationality).append("\n");
        if (!selectedJourneyHotel.isEmpty()) summary.append("Hotel Transfer: ").append(selectedJourneyHotel).append("\n");
        if (!selectedJourneyTourist.isEmpty()) summary.append("Tourist Transport: ").append(selectedJourneyTourist).append("\n");

        bookingSummary.setText(summary.length() > 20 ? summary.toString() : "Booking Summary will appear here");
    }
}