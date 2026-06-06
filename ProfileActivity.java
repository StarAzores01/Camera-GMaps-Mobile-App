package com.example.pincam;

import android.content.Intent;
import android.content.SharedPreferences;
import android.database.Cursor;
import android.os.Bundle;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;

public class ProfileActivity extends AppCompatActivity {

    private DBHelper dbHelper;
    private TextView tvName;
    private TextView tvDob;
    private TextView tvPasscode;
    private TextView tvCity;
    private TextView tvState;
    private TextView tvPincode;
    private TextView tvPhone;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_profile);

        Toolbar toolbar = findViewById(R.id.profile_toolbar);
        setSupportActionBar(toolbar);
        if (getSupportActionBar() != null) {
            getSupportActionBar().setTitle("View Profile");
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
        }
        toolbar.setNavigationOnClickListener(v -> finish());

        dbHelper = new DBHelper(this);

        tvName = findViewById(R.id.tv_profile_name);
        tvDob = findViewById(R.id.tv_profile_dob);
        tvPasscode = findViewById(R.id.tv_profile_passcode);
        tvCity = findViewById(R.id.tv_profile_city);
        tvState = findViewById(R.id.tv_profile_state);
        tvPincode = findViewById(R.id.tv_profile_pincode);
        tvPhone = findViewById(R.id.tv_profile_phone);

        Button btnLogout = findViewById(R.id.btn_logout);
        btnLogout.setOnClickListener(v -> {
            getSharedPreferences("PinCamSession", MODE_PRIVATE)
                    .edit()
                    .remove("logged_phone")
                    .apply();

            Intent intent = new Intent(ProfileActivity.this, LoginActivity.class);
            intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
            startActivity(intent);
        });

        loadProfileFromDatabase();
    }

    private void loadProfileFromDatabase() {
        SharedPreferences preferences = getSharedPreferences("PinCamSession", MODE_PRIVATE);
        String loggedPhone = preferences.getString("logged_phone", null);

        if (loggedPhone == null || loggedPhone.trim().isEmpty()) {
            Toast.makeText(this, "No logged-in user found. Please login again.", Toast.LENGTH_SHORT).show();
            startActivity(new Intent(ProfileActivity.this, LoginActivity.class));
            finish();
            return;
        }

        Cursor cursor = dbHelper.getUserByPhone(loggedPhone);
        if (cursor != null && cursor.moveToFirst()) {
            tvName.setText(cursor.getString(cursor.getColumnIndexOrThrow(DBHelper.COL_NAME)));
            tvDob.setText(cursor.getString(cursor.getColumnIndexOrThrow(DBHelper.COL_DOB)));
            tvPasscode.setText(cursor.getString(cursor.getColumnIndexOrThrow(DBHelper.COL_PASSCODE)));
            tvCity.setText(cursor.getString(cursor.getColumnIndexOrThrow(DBHelper.COL_CITY)));
            tvState.setText(cursor.getString(cursor.getColumnIndexOrThrow(DBHelper.COL_STATE)));
            tvPincode.setText(cursor.getString(cursor.getColumnIndexOrThrow(DBHelper.COL_PINCODE)));
            tvPhone.setText(cursor.getString(cursor.getColumnIndexOrThrow(DBHelper.COL_PHONE)));
        } else {
            Toast.makeText(this, "Profile record not found in SQLite database.", Toast.LENGTH_SHORT).show();
        }

        if (cursor != null) {
            cursor.close();
        }
    }
}
