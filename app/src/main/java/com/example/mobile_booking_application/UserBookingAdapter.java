package com.example.mobile_booking_application;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import java.util.List;

public class UserBookingAdapter extends RecyclerView.Adapter<UserBookingAdapter.BookingViewHolder> {

    public interface OnCancelBookingListener {
        void onCancelBooking(UserBooking booking);
    }

    private List<UserBooking> bookingList;
    private OnCancelBookingListener listener;

    public UserBookingAdapter(List<UserBooking> bookingList, OnCancelBookingListener listener) {
        this.bookingList = bookingList;
        this.listener = listener;
    }

    @NonNull
    @Override
    public BookingViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_user_booking, parent, false);
        return new BookingViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull BookingViewHolder holder, int position) {
        UserBooking booking = bookingList.get(position);

        holder.tvBookingRoomName.setText(booking.getRoomName());
        holder.tvBookingDateTime.setText("Date: " + booking.getDate() + " • Time: " + booking.getTime());

        holder.btnCancelBooking.setOnClickListener(v -> {
            if (listener != null) {
                listener.onCancelBooking(booking);
            }
        });
    }

    @Override
    public int getItemCount() {
        return bookingList.size();
    }

    public static class BookingViewHolder extends RecyclerView.ViewHolder {

        TextView tvBookingRoomName, tvBookingDateTime;
        Button btnCancelBooking;

        public BookingViewHolder(@NonNull View itemView) {
            super(itemView);
            tvBookingRoomName = itemView.findViewById(R.id.tvBookingRoomName);
            tvBookingDateTime = itemView.findViewById(R.id.tvBookingDateTime);
            btnCancelBooking = itemView.findViewById(R.id.btnCancelBooking);
        }
    }
}
