package com.example.AraliyaHotels.Fragment;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.AraliyaHotels.R;
import com.example.AraliyaHotels.adapter.RoomsAdapter;
import com.example.AraliyaHotels.model.Room;

import org.json.JSONArray;
import org.json.JSONObject;

import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.net.HttpURLConnection;
import java.net.URL;
import java.util.ArrayList;
import java.util.List;

public class RoomCategoriesFragment extends Fragment {

    private RecyclerView recyclerView;
    private RoomsAdapter adapter;
    private List<Room> roomList = new ArrayList<>();

    private static final String SUPABASE_URL = "https://gcpaddkwnqmikrdesnvf.supabase.co";
    private static final String SUPABASE_ANON_KEY = "eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9.eyJpc3MiOiJzdXBhYmFzZSIsInJlZiI6ImdjcGFkZGt3bnFtaWtyZGVzbnZmIiwicm9sZSI6ImFub24iLCJpYXQiOjE3NTUxOTk2NjEsImV4cCI6MjA3MDc3NTY2MX0.cki-AIVjOicQNJxiwoR-OHhHmHS2BfZENvCgqbw1-kA";

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {

        View view = inflater.inflate(R.layout.fragment_room_categories, container, false);

        recyclerView = view.findViewById(R.id.roomsRecyclerView);
        recyclerView.setLayoutManager(new LinearLayoutManager(getContext()));

        // Updated adapter initialization with button click listener
        adapter = new RoomsAdapter(getContext(), roomList,
                room -> {}, // item click listener (empty since we want button click)
                room -> navigateToBookingFragment(room) // book now button click listener
        );
        recyclerView.setAdapter(adapter);

        fetchRooms();

        return view;
    }

    // Updated method to pass room data to BookingFragment
    private void navigateToBookingFragment(Room selectedRoom) {
        BookingFragment bookingFragment = new BookingFragment();

        // Pass room data to BookingFragment
        Bundle bundle = new Bundle();
        bundle.putString("room_id", selectedRoom.getId());
        bundle.putString("room_name", selectedRoom.getName());
        bundle.putString("room_description", selectedRoom.getDescription());
        bundle.putDouble("room_price", selectedRoom.getPrice());
        bundle.putDouble("breakfast_price", selectedRoom.getBreakfastPrice());
        bundle.putString("room_image_url", selectedRoom.getImageUrl());
        bookingFragment.setArguments(bundle);

        // Get the container ID dynamically
        int containerId = ((ViewGroup) getView().getParent()).getId();

        getParentFragmentManager()
                .beginTransaction()
                .replace(containerId, bookingFragment)
                .addToBackStack("RoomCategoriesFragment")
                .commit();
    }

    private void fetchRooms() {
        new Thread(() -> {
            try {
                URL url = new URL(SUPABASE_URL + "/rest/v1/rooms?select=*");
                HttpURLConnection conn = (HttpURLConnection) url.openConnection();
                conn.setRequestMethod("GET");
                conn.setRequestProperty("apikey", SUPABASE_ANON_KEY);
                conn.setRequestProperty("Authorization", "Bearer " + SUPABASE_ANON_KEY);
                conn.setRequestProperty("Content-Type", "application/json");
                conn.setConnectTimeout(10000);
                conn.setReadTimeout(10000);

                int responseCode = conn.getResponseCode();
                BufferedReader reader = new BufferedReader(new InputStreamReader(
                        responseCode >= 200 && responseCode < 300 ? conn.getInputStream() : conn.getErrorStream()
                ));

                StringBuilder result = new StringBuilder();
                String line;
                while ((line = reader.readLine()) != null) {
                    result.append(line);
                }
                reader.close();

                if (responseCode >= 200 && responseCode < 300) {
                    JSONArray jsonArray = new JSONArray(result.toString());
                    roomList.clear();

                    for (int i = 0; i < jsonArray.length(); i++) {
                        JSONObject obj = jsonArray.getJSONObject(i);
                        String id = obj.optString("id", "");
                        String name = obj.optString("name", "Unknown Room");
                        String description = obj.optString("description", "No description available");
                        double price = obj.optDouble("price", 0.0);
                        double breakfastPrice = obj.optDouble("breakfastprice", 0.0);
                        String imageUrl = obj.optString("imageUrl", "");

                        roomList.add(new Room(id, name, description, price, breakfastPrice, imageUrl));
                    }

                    if (getActivity() != null) {
                        getActivity().runOnUiThread(() -> adapter.notifyDataSetChanged());
                    }
                }
            } catch (Exception e) {
                e.printStackTrace();
            }
        }).start();
    }
}