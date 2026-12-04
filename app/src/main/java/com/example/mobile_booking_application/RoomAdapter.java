package com.example.mobile_booking_application;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import java.util.List;

public class RoomAdapter extends RecyclerView.Adapter<RoomAdapter.RoomViewHolder> {

    public interface OnRoomBookListener {
        void onBookRoom(Room room);
    }

    private List<Room> roomList;
    private OnRoomBookListener listener;

    public RoomAdapter(List<Room> roomList) {
        this.roomList = roomList;
        this.listener = null;
    }

    public RoomAdapter(List<Room> roomList, OnRoomBookListener listener) {
        this.roomList = roomList;
        this.listener = listener;
    }

    @NonNull
    @Override
    public RoomViewHolder onCreateViewHolder(
            @NonNull ViewGroup parent, int viewType) {

        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_room, parent, false);

        return new RoomViewHolder(view);
    }

    @Override
    public void onBindViewHolder(
            @NonNull RoomViewHolder holder, int position) {

        Room room = roomList.get(position);

        holder.tvRoomName.setText(room.getName());
        holder.tvRoomLocation.setText(room.getLocation());
        holder.tvRoomCapacity.setText(
                "👥 " + room.getCapacity() + " People");
        holder.tvRoomType.setText(room.getType());

        holder.btnBookRoom.setEnabled(room.isAvailable());

        holder.btnBookRoom.setText(
                room.isAvailable() ? "Book this room" : "Unavailable");

        holder.btnBookRoom.setOnClickListener(v -> {
            if (listener != null && room.isAvailable()) {
                listener.onBookRoom(room);
            }
        });
    }

    @Override
    public int getItemCount() {
        return roomList.size();
    }

    public static class RoomViewHolder extends RecyclerView.ViewHolder {

        TextView tvRoomName, tvRoomLocation;
        TextView tvRoomCapacity, tvRoomType;
        Button btnBookRoom;

        public RoomViewHolder(@NonNull View itemView) {
            super(itemView);

            tvRoomName = itemView.findViewById(R.id.tvRoomName);
            tvRoomLocation = itemView.findViewById(R.id.tvRoomLocation);
            tvRoomCapacity = itemView.findViewById(R.id.tvRoomCapacity);
            tvRoomType = itemView.findViewById(R.id.tvRoomType);
            btnBookRoom = itemView.findViewById(R.id.btnBookRoom);
        }
    }
}
