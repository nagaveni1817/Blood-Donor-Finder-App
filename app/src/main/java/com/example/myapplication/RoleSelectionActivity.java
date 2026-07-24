package com.example.myapplication;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;

import androidx.appcompat.app.AppCompatActivity;

public class RoleSelectionActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_role_selection);

        // DONOR
        Button donor = findViewById(R.id.donorBtn);
        donor.setOnClickListener(v -> {
            startActivity(new Intent(this, DonorRegistrationActivity.class));
        });

        // HOSPITAL
        Button hospital = findViewById(R.id.hospitalBtn);
        hospital.setOnClickListener(v -> {
            startActivity(new Intent(this, HospitalRegistrationActivity.class));
        });

        // BLOOD BANK
        Button bloodBank = findViewById(R.id.bloodBankBtn);
        bloodBank.setOnClickListener(v -> {
            startActivity(new Intent(this, BloodBankRegistrationActivity.class));
        });


    }
}