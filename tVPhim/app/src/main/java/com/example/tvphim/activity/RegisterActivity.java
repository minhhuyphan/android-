package com.example.tvphim.activity;

import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.example.tvphim.R;
import com.example.tvphim.data.DatabaseHelper;

public class RegisterActivity extends AppCompatActivity {

    private EditText editTextSoDienThoai, editTextTaiKhoan, editTextMatKhau;
    private Button buttonDangKy;
    private TextView textViewLogin;
    private DatabaseHelper dbHelper;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_register);

        dbHelper = new DatabaseHelper(this);

        editTextSoDienThoai = findViewById(R.id.editTextSoDienThoai);
        editTextTaiKhoan = findViewById(R.id.editTextTaiKhoan);
        editTextMatKhau = findViewById(R.id.editTextMatKhau);
        buttonDangKy = findViewById(R.id.buttonDangKy);
        textViewLogin = findViewById(R.id.textViewLogin);

        buttonDangKy.setOnClickListener(v -> registerUser());

        textViewLogin.setOnClickListener(v -> finish());
    }

    private void registerUser() {
        String phoneNumber = editTextSoDienThoai.getText().toString().trim();
        String username = editTextTaiKhoan.getText().toString().trim();
        String password = editTextMatKhau.getText().toString().trim();

        if (phoneNumber.isEmpty() || username.isEmpty() || password.isEmpty()) {
            Toast.makeText(this, "Vui lòng điền đầy đủ thông tin", Toast.LENGTH_SHORT).show();
            return;
        }

        if (dbHelper.addUser(phoneNumber, username, password)) {
            Toast.makeText(this, "Đăng ký thành công!", Toast.LENGTH_SHORT).show();
            finish(); // Go back to LoginActivity
        } else {
            Toast.makeText(this, "Số điện thoại đã tồn tại", Toast.LENGTH_SHORT).show();
        }
    }
}
