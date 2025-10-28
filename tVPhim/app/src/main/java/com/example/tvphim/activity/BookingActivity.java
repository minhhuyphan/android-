package com.example.tvphim.activity;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.GridLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.tvphim.R;
import com.example.tvphim.adapter.SeatAdapter;
import com.example.tvphim.data.DatabaseHelper;

import java.text.NumberFormat;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

public class BookingActivity extends AppCompatActivity implements SeatAdapter.OnSeatSelectionChangedListener {

    private static final int TICKET_PRICE = 75000;

    private RecyclerView recyclerSeats;
    private SeatAdapter seatAdapter;
    private List<String> seatList;
    private TextView tvMovieTitleHeader, tvSelectedSeats, tvTotalPrice;
    private Button btnCheckout;

    private DatabaseHelper dbHelper;
    private int movieId;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_booking);

        dbHelper = new DatabaseHelper(this);

        initViews();
        getIntentData();
        setupSeatRecycler();
        setupCheckoutButton();
    }

    private void initViews() {
        tvMovieTitleHeader = findViewById(R.id.tvMovieTitleHeader);
        recyclerSeats = findViewById(R.id.recyclerSeats);
        tvSelectedSeats = findViewById(R.id.tvSelectedSeats);
        tvTotalPrice = findViewById(R.id.tvTotalPrice);
        btnCheckout = findViewById(R.id.btnCheckout);
    }

    private void getIntentData() {
        movieId = getIntent().getIntExtra("movie_id", -1);
        String movieTitle = getIntent().getStringExtra("movie_title");

        if (movieTitle != null) {
            tvMovieTitleHeader.setText("CGV Hùng Vương | Phòng 3 | " + movieTitle);
        }
    }

    private void setupSeatRecycler() {
        recyclerSeats.setLayoutManager(new GridLayoutManager(this, 10));

        seatList = new ArrayList<>();
        for (char c = 'A'; c <= 'J'; c++) {
            for (int i = 1; i <= 10; i++) {
                seatList.add(c + String.valueOf(i));
            }
        }

        List<String> soldSeats = dbHelper.getSoldSeats(movieId);
        seatAdapter = new SeatAdapter(this, seatList, soldSeats, this);
        recyclerSeats.setAdapter(seatAdapter);
    }

    private void setupCheckoutButton() {
        btnCheckout.setOnClickListener(v -> {
            List<String> selectedSeats = seatAdapter.getSelectedSeats();
            if (selectedSeats.isEmpty()) {
                Toast.makeText(this, "Vui lòng chọn ghế", Toast.LENGTH_SHORT).show();
                return;
            }

            showPaymentMethodDialog();
        });
    }

    private void showPaymentMethodDialog() {
        AlertDialog.Builder builder = new AlertDialog.Builder(this);
        builder.setTitle("Chọn phương thức thanh toán");
        builder.setItems(new CharSequence[]{"Momo", "Thẻ ngân hàng"}, (dialog, which) -> {
            switch (which) {
                case 0: // Momo
                    showMomoPaymentDialog();
                    break;
                case 1: // Bank Card
                    showBankPaymentDialog();
                    break;
            }
        });
        builder.create().show();
    }

    private void showMomoPaymentDialog() {
        AlertDialog.Builder builder = new AlertDialog.Builder(this);
        LayoutInflater inflater = getLayoutInflater();
        View dialogView = inflater.inflate(R.layout.dialog_momo_payment, null);
        builder.setView(dialogView);

        final EditText edtMomoAccountNumber = dialogView.findViewById(R.id.edtMomoAccountNumber);

        builder.setTitle("Thanh toán Momo");
        builder.setPositiveButton("Thanh toán", (dialog, which) -> {
            String accountNumber = edtMomoAccountNumber.getText().toString();
            if (accountNumber.isEmpty()) {
                Toast.makeText(this, "Vui lòng nhập số điện thoại", Toast.LENGTH_SHORT).show();
                return;
            }

            processPayment();
        });
        builder.setNegativeButton("Hủy", null);

        builder.create().show();
    }

    private void showBankPaymentDialog() {
        AlertDialog.Builder builder = new AlertDialog.Builder(this);
        LayoutInflater inflater = getLayoutInflater();
        View dialogView = inflater.inflate(R.layout.dialog_bank_payment, null);
        builder.setView(dialogView);

        final EditText edtBankAccountNumber = dialogView.findViewById(R.id.edtBankAccountNumber);
        final Spinner spinnerBank = dialogView.findViewById(R.id.spinnerBank);
        final EditText edtPassword = dialogView.findViewById(R.id.edtPassword);

        ArrayAdapter<CharSequence> adapter = ArrayAdapter.createFromResource(this, R.array.banks, android.R.layout.simple_spinner_item);
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spinnerBank.setAdapter(adapter);

        builder.setTitle("Thanh toán qua ngân hàng");
        builder.setPositiveButton("Thanh toán", (dialog, which) -> {
            String accountNumber = edtBankAccountNumber.getText().toString();
            String password = edtPassword.getText().toString();

            if (accountNumber.isEmpty() || password.isEmpty()) {
                Toast.makeText(this, "Vui lòng điền đầy đủ thông tin", Toast.LENGTH_SHORT).show();
                return;
            }

            processPayment();
        });
        builder.setNegativeButton("Hủy", null);

        builder.create().show();
    }

    private void processPayment() {
        List<String> selectedSeats = seatAdapter.getSelectedSeats();
        for (String seat : selectedSeats) {
            dbHelper.addBooking(movieId, seat);
        }

        Toast.makeText(this, "Thanh toán thành công!", Toast.LENGTH_SHORT).show();

        // Refresh the activity to show updated sold seats
        finish();
        startActivity(getIntent());
    }

    @Override
    public void onSeatSelectionChanged(List<String> selectedSeats) {
        tvSelectedSeats.setText("Ghế đã chọn: " + String.join(", ", selectedSeats));

        int totalPrice = selectedSeats.size() * TICKET_PRICE;
        NumberFormat formatter = NumberFormat.getCurrencyInstance(new Locale("vi", "VN"));
        tvTotalPrice.setText("Tổng tiền: " + formatter.format(totalPrice));
    }
}
