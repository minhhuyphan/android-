package com.example.tvphim.activity;

import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.widget.Button;
import android.widget.CheckBox;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.example.tvphim.R;
import com.example.tvphim.data.DatabaseHelper;

public class LoginActivity extends AppCompatActivity {

    private EditText editTextTaiKhoan, editTextMatKhau;
    private CheckBox checkboxLuuThongTin;
    private Button buttonDangNhap;
    private TextView textViewDangKy;
    private SharedPreferences sharedPreferences;
    private DatabaseHelper dbHelper;

    private static final String PREFS_NAME = "prefs";
    private static final String KEY_REMEMBER = "remember";
    private static final String KEY_USERNAME = "username";
    private static final String KEY_PASSWORD = "password";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_login);

        dbHelper = new DatabaseHelper(this);
        sharedPreferences = getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE);

        editTextTaiKhoan = findViewById(R.id.editTextTaiKhoan);
        editTextMatKhau = findViewById(R.id.editTextMatKhau);
        checkboxLuuThongTin = findViewById(R.id.checkboxLuuThongTin);
        buttonDangNhap = findViewById(R.id.buttonDangNhap);
        textViewDangKy = findViewById(R.id.textViewDangKy);

        loadPreferences();

        buttonDangNhap.setOnClickListener(v -> login());

        textViewDangKy.setOnClickListener(v -> {
            Intent intent = new Intent(LoginActivity.this, RegisterActivity.class);
            startActivity(intent);
        });
    }

    private void loadPreferences() {
        boolean remember = sharedPreferences.getBoolean(KEY_REMEMBER, false);
        if (remember) {
            editTextTaiKhoan.setText(sharedPreferences.getString(KEY_USERNAME, ""));
            editTextMatKhau.setText(sharedPreferences.getString(KEY_PASSWORD, ""));
            checkboxLuuThongTin.setChecked(true);
        }
    }

    private void login() {
        String username = editTextTaiKhoan.getText().toString().trim();
        String password = editTextMatKhau.getText().toString().trim();

        if (username.isEmpty() || password.isEmpty()) {
            Toast.makeText(this, "Vui lòng điền đầy đủ thông tin", Toast.LENGTH_SHORT).show();
            return;
        }

        if (dbHelper.checkUser(username, password)) {
            savePreferences(username, password);
            setLoggedIn(true);

            Intent intent = new Intent(LoginActivity.this, MainActivity.class);
            startActivity(intent);
            finish(); // Finish LoginActivity so user can't go back to it
        } else {
            Toast.makeText(this, "Tài khoản hoặc mật khẩu không đúng", Toast.LENGTH_SHORT).show();
        }
    }

    private void savePreferences(String username, String password) {
        SharedPreferences.Editor editor = sharedPreferences.edit();
        if (checkboxLuuThongTin.isChecked()) {
            editor.putBoolean(KEY_REMEMBER, true);
            editor.putString(KEY_USERNAME, username);
            editor.putString(KEY_PASSWORD, password);
        } else {
            editor.remove(KEY_REMEMBER);
            editor.remove(KEY_USERNAME);
            editor.remove(KEY_PASSWORD);
        }
        editor.apply();
    }

    private void setLoggedIn(boolean isLoggedIn) {
        SharedPreferences.Editor editor = sharedPreferences.edit();
        editor.putBoolean("isLoggedIn", isLoggedIn);
        editor.apply();
    }
}
