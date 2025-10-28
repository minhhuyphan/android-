package com.example.tvphim.adapter;

import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.example.tvphim.R;
import com.example.tvphim.activity.BookingActivity;
import com.example.tvphim.activity.LoginActivity;
import com.example.tvphim.activity.Movie;

import java.util.List;

public class MovieAdapter extends RecyclerView.Adapter<MovieAdapter.MovieViewHolder> {

    private Context context;
    private List<Movie> movieList;

    public MovieAdapter(Context context, List<Movie> movieList) {
        this.context = context;
        this.movieList = movieList;
    }

    @NonNull
    @Override
    public MovieViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(context).inflate(R.layout.item_phim, parent, false);
        return new MovieViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull MovieViewHolder holder, int position) {
        Movie movie = movieList.get(position);
        holder.tvTenPhim.setText(movie.getName());
        holder.tvTrangThai.setText(movie.getStatus());
        holder.imgPhim.setImageResource(movie.getImageRes());

        holder.itemView.setOnClickListener(v -> {
            SharedPreferences sharedPreferences = context.getSharedPreferences("prefs", Context.MODE_PRIVATE);
            boolean isLoggedIn = sharedPreferences.getBoolean("isLoggedIn", false);

            if (isLoggedIn) {
                Intent intent = new Intent(context, BookingActivity.class);
                intent.putExtra("movie_id", movie.getId());
                intent.putExtra("movie_title", movie.getName());
                context.startActivity(intent);
            } else {
                Toast.makeText(context, "Vui lòng đăng nhập để đặt vé", Toast.LENGTH_SHORT).show();
                Intent intent = new Intent(context, LoginActivity.class);
                context.startActivity(intent);
            }
        });
    }

    @Override
    public int getItemCount() {
        return movieList.size();
    }

    public void updateList(List<Movie> newList) {
        movieList.clear();
        movieList.addAll(newList);
        notifyDataSetChanged();
    }

    public static class MovieViewHolder extends RecyclerView.ViewHolder {
        ImageView imgPhim;
        TextView tvTenPhim, tvTrangThai;

        public MovieViewHolder(@NonNull View itemView) {
            super(itemView);
            imgPhim = itemView.findViewById(R.id.imgPhim);
            tvTenPhim = itemView.findViewById(R.id.tvTenPhim);
            tvTrangThai = itemView.findViewById(R.id.tvTrangThai);
        }
    }
}
