package com.example.pincam;

import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

public class LoginActivity extends AppCompatActivity {

    private EditText phoneNumber;
    private EditText passcode;
    private DBHelper dbHelper;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_login);

        dbHelper = new DBHelper(this);

        phoneNumber = findViewById(R.id.et_phone_number);
        passcode = findViewById(R.id.et_passcode);

        Button btnLogin = findViewById(R.id.btn_login);
        Button btnRegister = findViewById(R.id.btn_register);

        btnLogin.setOnClickListener(v -> {
            String phone = phoneNumber.getText().toString().trim();
            String code = passcode.getText().toString().trim();

            if (phone.isEmpty() || code.isEmpty()) {
                Toast.makeText(this, "Enter phone number and passcode", Toast.LENGTH_SHORT).show();
                return;
            }

            boolean isValidUser = dbHelper.checkUserCredentials(phone, code);
            if (isValidUser) {
                SharedPreferences preferences = getSharedPreferences("PinCamSession", MODE_PRIVATE);
                preferences.edit().putString("logged_phone", phone).apply();

                Toast.makeText(this, "Login successful!", Toast.LENGTH_SHORT).show();
                Intent intent = new Intent(LoginActivity.this, MainActivity.class);
                intent.putExtra("logged_phone", phone);
                startActivity(intent);
                finish();
            } else {
                Toast.makeText(this, "User does not exist or passcode is incorrect. Kindly register.", Toast.LENGTH_SHORT).show();
                Intent intent = new Intent(LoginActivity.this, RegisterActivity.class);
                startActivity(intent);
            }
        });

        btnRegister.setOnClickListener(v -> {
            Intent intent = new Intent(LoginActivity.this, RegisterActivity.class);
            startActivity(intent);
        });
    }
}
