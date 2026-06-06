package com.example.pincam;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;

import androidx.appcompat.app.AppCompatActivity;

public class EnterNumberActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_enter_number);

        Button btnContinue =
                findViewById(R.id.btn_continue);

        btnContinue.setOnClickListener(v -> {

            Intent intent =
                    new Intent(
                            EnterNumberActivity.this,
                            MainActivity.class);

            startActivity(intent);
            finish();
        });
    }
}