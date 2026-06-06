package com.example.pincam;

import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

public class RegisterActivity extends AppCompatActivity {

    private EditText name;
    private EditText dob;
    private EditText passcode;
    private EditText city;
    private EditText state;
    private EditText pincode;
    private EditText phoneNumber;
    private DBHelper dbHelper;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_register);

        dbHelper = new DBHelper(this);

        name = findViewById(R.id.et_name);
        dob = findViewById(R.id.et_dob);
        passcode = findViewById(R.id.et_passcode);
        city = findViewById(R.id.et_city);
        state = findViewById(R.id.et_state);
        pincode = findViewById(R.id.et_pincode);
        phoneNumber = findViewById(R.id.et_phone_number);
        Button btnDone = findViewById(R.id.btn_register_done);

        btnDone.setOnClickListener(v -> {
            String userName = name.getText().toString().trim();
            String birthDate = dob.getText().toString().trim();
            String userPasscode = passcode.getText().toString().trim();
            String userCity = city.getText().toString().trim();
            String userState = state.getText().toString().trim();
            String userPincode = pincode.getText().toString().trim();
            String userPhone = phoneNumber.getText().toString().trim();

            if (userName.isEmpty() || birthDate.isEmpty() || userPasscode.isEmpty()
                    || userCity.isEmpty() || userState.isEmpty()
                    || userPincode.isEmpty() || userPhone.isEmpty()) {
                Toast.makeText(this, "Fill all the fields", Toast.LENGTH_SHORT).show();
                return;
            }

            if (dbHelper.checkPasscode(userPasscode) || dbHelper.checkPhone(userPhone)) {
                Toast.makeText(this, "User already exists. Please login.", Toast.LENGTH_SHORT).show();
                Intent intent = new Intent(RegisterActivity.this, LoginActivity.class);
                startActivity(intent);
                finish();
                return;
            }

            boolean inserted = dbHelper.insertData(
                    userName,
                    birthDate,
                    userPasscode,
                    userCity,
                    userState,
                    userPincode,
                    userPhone
            );

            if (inserted) {
                SharedPreferences preferences = getSharedPreferences("PinCamSession", MODE_PRIVATE);
                preferences.edit().putString("logged_phone", userPhone).apply();

                Toast.makeText(this, "Registration successful!", Toast.LENGTH_SHORT).show();
                Intent intent = new Intent(RegisterActivity.this, MainActivity.class);
                intent.putExtra("logged_phone", userPhone);
                startActivity(intent);
                finish();
            } else {
                Toast.makeText(this, "Registration failed!", Toast.LENGTH_SHORT).show();
            }
        });
    }
}
