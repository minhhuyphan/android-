package com.example.tvphim.activity;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Spinner;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.recyclerview.widget.GridLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.tvphim.R;
import com.example.tvphim.adapter.MovieAdapter;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

public class MainActivity extends AppCompatActivity {

    private RecyclerView recyclerPhim;
    private MovieAdapter movieAdapter;
    private List<Movie> movieList;
    private EditText edtSearch;
    private Button btnSearch, btnLogout;
    private Spinner spinnerTheLoai;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_main);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        initViews();
        setupMovieList();
        setupGenreSpinner();
        setupSearch();
        setupLogout();
    }

    private void initViews() {
        recyclerPhim = findViewById(R.id.recyclerPhim);
        edtSearch = findViewById(R.id.edtSearch);
        btnSearch = findViewById(R.id.btnSearch);
        btnLogout = findViewById(R.id.btnLogout);
        spinnerTheLoai = findViewById(R.id.spinnerTheLoai);
        recyclerPhim.setLayoutManager(new GridLayoutManager(this, 2));
    }

    private void setupMovieList() {
        movieList = new ArrayList<>();
        movieList.add(new Movie(1, R.drawable.anh1, "Rebel Moon", "Đang chiếu", "Hành động"));
        movieList.add(new Movie(2, R.drawable.anh2, "Rebel Moon 2", "Đang chiếu", "Siêu anh hùng"));
        movieList.add(new Movie(3, R.drawable.anh3, "Avengers", "Sắp chiếu", "Hành động"));
        movieList.add(new Movie(4, R.drawable.anh6, "Dune 2", "Sắp chiếu", "Viễn tưởng"));
        movieList.add(new Movie(5, R.drawable.anh7, "Avengers 2", "Đang chiếu", "Hài"));
        movieList.add(new Movie(6, R.drawable.anh8, "Avengers 3", "Đang chiếu", "Phiêu lưu"));
        movieList.add(new Movie(7, R.drawable.anh9, "Avengers 4", "Sắp chiếu", "Khoa học viễn tưởng"));
        movieList.add(new Movie(8, R.drawable.anh10, "Deadpool", "Đang chiếu", "Hài, Hành động"));

        movieAdapter = new MovieAdapter(this, new ArrayList<>(movieList));
        recyclerPhim.setAdapter(movieAdapter);
    }

    private void setupGenreSpinner() {
        Set<String> genres = new HashSet<>();
        genres.add("Tất cả");
        for (Movie movie : movieList) {
            genres.add(movie.getGenre());
        }

        ArrayAdapter<String> spinnerAdapter = new ArrayAdapter<>(this, android.R.layout.simple_spinner_item, new ArrayList<>(genres));
        spinnerAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spinnerTheLoai.setAdapter(spinnerAdapter);

        spinnerTheLoai.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {
                filterMovies();
            }

            @Override
            public void onNothingSelected(AdapterView<?> parent) {
                // Do nothing
            }
        });
    }

    private void setupSearch() {
        btnSearch.setOnClickListener(v -> filterMovies());
    }

    private void setupLogout() {
        btnLogout.setOnClickListener(v -> {
            Intent intent = new Intent(MainActivity.this, LoginActivity.class);
            startActivity(intent);
            finish();
        });
    }

    private void filterMovies() {
        String searchQuery = edtSearch.getText().toString().toLowerCase().trim();
        String selectedGenre = spinnerTheLoai.getSelectedItem().toString();

        List<Movie> filteredList = new ArrayList<>();
        for (Movie movie : movieList) {
            boolean matchesGenre = selectedGenre.equals("Tất cả") || movie.getGenre().equalsIgnoreCase(selectedGenre);
            boolean matchesSearch = searchQuery.isEmpty() || movie.getName().toLowerCase().contains(searchQuery);

            if (matchesGenre && matchesSearch) {
                filteredList.add(movie);
            }
        }
        movieAdapter.updateList(filteredList);
    }
}
