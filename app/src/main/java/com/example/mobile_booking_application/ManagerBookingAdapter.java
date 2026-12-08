package com.example.mobile_booking_application;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import java.util.List;

public class ManagerBookingAdapter extends RecyclerView.Adapter<ManagerBookingAdapter.ManagerViewHolder> {

    public interface OnManagerCancelListener {
        void onCancelBooking(UserBooking booking);
    }

    private List<UserBooking> bookingList;
    private OnManagerCancelListener listener;

    public ManagerBookingAdapter(List<UserBooking> bookingList, OnManagerCancelListener listener) {
        this.bookingList = bookingList;
        this.listener = listener;
    }

    @NonNull
    @Override
    public ManagerViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_manager_booking, parent, false);
        return new ManagerViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ManagerViewHolder holder, int position) {
        UserBooking booking = bookingList.get(position);

        holder.tvManagerRoomName.setText(booking.getRoomName());
        holder.tvManagerBookedBy.setText("Booked by User ID / Name: " + booking.getUserId());
        holder.tvManagerDateTime.setText("Date: " + booking.getDate() + " • Time: " + booking.getTime());

        holder.btnManagerCancel.setOnClickListener(v -> {
            if (listener != null) {
                listener.onCancelBooking(booking);
            }
        });
    }

    @Override
    public int getItemCount() {
        return bookingList.size();
    }

    public static class ManagerViewHolder extends RecyclerView.ViewHolder {

        TextView tvManagerRoomName, tvManagerBookedBy, tvManagerDateTime;
        Button btnManagerCancel;

        public ManagerViewHolder(@NonNull View itemView) {
            super(itemView);
            tvManagerRoomName = itemView.findViewById(R.id.tvManagerRoomName);
            tvManagerBookedBy = itemView.findViewById(R.id.tvManagerBookedBy);
            tvManagerDateTime = itemView.findViewById(R.id.tvManagerDateTime);
            btnManagerCancel = itemView.findViewById(R.id.btnManagerCancel);
        }
    }
}
