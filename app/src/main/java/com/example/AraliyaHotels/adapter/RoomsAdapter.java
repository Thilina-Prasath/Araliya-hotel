package com.example.AraliyaHotels.adapter;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.example.AraliyaHotels.R;
import com.example.AraliyaHotels.model.Room;
import com.bumptech.glide.Glide;

import java.util.List;

public class RoomsAdapter extends RecyclerView.Adapter<RoomsAdapter.RoomViewHolder> {

    private Context context;
    private List<Room> roomList;
    private OnRoomClickListener onRoomClickListener;
    private OnBookNowClickListener onBookNowClickListener; // New interface for button click

    public interface OnRoomClickListener {
        void onRoomClick(Room room);
    }

    // New interface for book now button click
    public interface OnBookNowClickListener {
        void onBookNowClick(Room room);
    }

    public RoomsAdapter(Context context, List<Room> roomList) {
        this.context = context;
        this.roomList = roomList;
    }

    public RoomsAdapter(Context context, List<Room> roomList, OnRoomClickListener listener) {
        this.context = context;
        this.roomList = roomList;
        this.onRoomClickListener = listener;
    }

    // New constructor with both listeners
    public RoomsAdapter(Context context, List<Room> roomList, OnRoomClickListener roomClickListener, OnBookNowClickListener bookNowClickListener) {
        this.context = context;
        this.roomList = roomList;
        this.onRoomClickListener = roomClickListener;
        this.onBookNowClickListener = bookNowClickListener;
    }

    @NonNull
    @Override
    public RoomViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(context).inflate(R.layout.item_room_customer, parent, false);
        return new RoomViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull RoomViewHolder holder, int position) {
        Room room = roomList.get(position);

        holder.roomNameTv.setText(room.getName());
        holder.roomPriceTv.setText(room.getFormattedPrice());
        holder.roomPriceBreakfastTv.setText(room.getFormattedBreakfastPrice());

        // Description
        if (room.getDescription() != null && !room.getDescription().trim().isEmpty()) {
            holder.roomDescriptionTv.setText(room.getDescription());
            holder.roomDescriptionTv.setVisibility(View.VISIBLE);
        } else {
            holder.roomDescriptionTv.setVisibility(View.GONE);
        }

        // Image
        if (room.hasImage()) {
            Glide.with(context)
                    .load(room.getImageUrl())
                    .placeholder(android.R.drawable.ic_menu_gallery)
                    .error(android.R.drawable.ic_menu_gallery)
                    .centerCrop()
                    .into(holder.roomImageView);
        } else {
            holder.roomImageView.setImageResource(android.R.drawable.ic_menu_gallery);
        }

        // Item Click
        if (onRoomClickListener != null) {
            holder.itemView.setOnClickListener(v -> onRoomClickListener.onRoomClick(room));
        }

        // Book Now Button Click
        if (onBookNowClickListener != null) {
            holder.bookNowBtn.setOnClickListener(v -> onBookNowClickListener.onBookNowClick(room));
        }
    }

    @Override
    public int getItemCount() {
        return roomList != null ? roomList.size() : 0;
    }

    static class RoomViewHolder extends RecyclerView.ViewHolder {
        TextView roomNameTv, roomPriceTv, roomPriceBreakfastTv, roomDescriptionTv;
        ImageView roomImageView;
        Button bookNowBtn; // Added button reference

        public RoomViewHolder(@NonNull View itemView) {
            super(itemView);
            roomNameTv = itemView.findViewById(R.id.roomNameTv);
            roomPriceTv = itemView.findViewById(R.id.roomPriceTv);
            roomPriceBreakfastTv = itemView.findViewById(R.id.roomPricebrackfastTv);
            roomDescriptionTv = itemView.findViewById(R.id.roomDescriptionTv);
            roomImageView = itemView.findViewById(R.id.roomImageView);
            bookNowBtn = itemView.findViewById(R.id.bookNowBtn); // Initialize button
        }
    }
}