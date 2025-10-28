package com.example.tvphim.adapter;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.example.tvphim.R;

import java.util.ArrayList;
import java.util.List;

public class SeatAdapter extends RecyclerView.Adapter<SeatAdapter.SeatViewHolder> {

    private Context context;
    private List<String> seatList;
    private List<String> selectedSeats = new ArrayList<>();
    private List<String> soldSeats;
    private OnSeatSelectionChangedListener listener;

    public interface OnSeatSelectionChangedListener {
        void onSeatSelectionChanged(List<String> selectedSeats);
    }

    public SeatAdapter(Context context, List<String> seatList, List<String> soldSeats, OnSeatSelectionChangedListener listener) {
        this.context = context;
        this.seatList = seatList;
        this.soldSeats = soldSeats;
        this.listener = listener;
    }

    @NonNull
    @Override
    public SeatViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(context).inflate(R.layout.item_seat, parent, false);
        return new SeatViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull SeatViewHolder holder, int position) {
        String seat = seatList.get(position);
        holder.tvSeatNumber.setText(seat);

        if (soldSeats.contains(seat)) {
            holder.itemView.setBackgroundResource(R.drawable.seat_sold);
            holder.itemView.setEnabled(false);
        } else if (selectedSeats.contains(seat)) {
            holder.itemView.setBackgroundResource(R.drawable.seat_selected);
        } else {
            holder.itemView.setBackgroundResource(R.drawable.seat_available);
        }

        holder.itemView.setOnClickListener(v -> {
            if (!soldSeats.contains(seat)) {
                if (selectedSeats.contains(seat)) {
                    selectedSeats.remove(seat);
                    holder.itemView.setBackgroundResource(R.drawable.seat_available);
                } else {
                    selectedSeats.add(seat);
                    holder.itemView.setBackgroundResource(R.drawable.seat_selected);
                }
                if (listener != null) {
                    listener.onSeatSelectionChanged(selectedSeats);
                }
            }
        });
    }

    @Override
    public int getItemCount() {
        return seatList.size();
    }

    public List<String> getSelectedSeats() {
        return selectedSeats;
    }

    public static class SeatViewHolder extends RecyclerView.ViewHolder {
        TextView tvSeatNumber;

        public SeatViewHolder(@NonNull View itemView) {
            super(itemView);
            tvSeatNumber = itemView.findViewById(R.id.tvSeatNumber);
        }
    }
}
