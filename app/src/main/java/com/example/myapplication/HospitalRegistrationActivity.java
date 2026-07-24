package com.example.myapplication;

import android.content.Intent;
import android.graphics.Color;
import android.os.Bundle;
import android.view.View;
import android.widget.*;

import androidx.appcompat.app.AppCompatActivity;

import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.database.*;

import java.util.HashMap;

public class HospitalRegistrationActivity extends AppCompatActivity {

    Spinner typeSpinner, countrySpinner, stateSpinner, districtSpinner, emergencySpinner;
    EditText nameInput, addressInput, emailInput, phoneInput;
    Button registerBtn;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_hospital_registration);

        // 🔥 CONNECT SPINNERS
        typeSpinner = findViewById(R.id.typeSpinner);
        countrySpinner = findViewById(R.id.countrySpinner);
        stateSpinner = findViewById(R.id.stateSpinner);
        districtSpinner = findViewById(R.id.districtSpinner);
        emergencySpinner = findViewById(R.id.emergencySpinner);

        // 🔥 CONNECT EDITTEXTS (MATCH YOUR XML)
        nameInput = findViewById(R.id.hospitalName);
        addressInput = findViewById(R.id.address);
        emailInput = findViewById(R.id.email);
        phoneInput = findViewById(R.id.phone);

        // 🔥 BUTTON
        registerBtn = findViewById(R.id.registerBtn);

        setupSpinners();

        // 🔥 CLICK LISTENER
        registerBtn.setOnClickListener(v -> registerHospital());
    }

    private void registerHospital() {

        String name = nameInput.getText().toString().trim();
        String address = addressInput.getText().toString().trim();
        String email = emailInput.getText().toString().trim();
        String phone = phoneInput.getText().toString().trim();

        String type = typeSpinner.getSelectedItem().toString();
        String country = countrySpinner.getSelectedItem().toString();
        String state = stateSpinner.getSelectedItem().toString();
        String district = districtSpinner.getSelectedItem().toString();
        String emergency = emergencySpinner.getSelectedItem().toString();

        // 🔥 BASIC VALIDATION
        if (name.isEmpty() || phone.isEmpty()) {
            Toast.makeText(this, "Fill required fields", Toast.LENGTH_SHORT).show();
            return;
        }

        FirebaseUser user = FirebaseAuth.getInstance().getCurrentUser();

        if (user == null) {
            Toast.makeText(this, "User not logged in", Toast.LENGTH_SHORT).show();
            return;
        }

        String uid = user.getUid();

        DatabaseReference ref = FirebaseDatabase.getInstance()
                .getReference("hospitals")
                .child(uid);

        HashMap<String, String> data = new HashMap<>();
        data.put("name", name);
        data.put("address", address);
        data.put("email", email);
        data.put("mobile", phone);
        data.put("type", type);
        data.put("country", country);
        data.put("state", state);
        data.put("district", district);
        data.put("emergency", emergency);
        data.put("role", "Hospital");

        // 🔥 SAVE TO FIREBASE
        ref.setValue(data).addOnCompleteListener(task -> {

            if (task.isSuccessful()) {

                Toast.makeText(this, "Registration Successful", Toast.LENGTH_SHORT).show();

                // 🚀 MOVE TO DASHBOARD
                startActivity(new Intent(this, HospitalDashboardActivity.class));
                finish();

            } else {
                Toast.makeText(this, "Error: " + task.getException().getMessage(), Toast.LENGTH_LONG).show();
            }
        });
    }

    private void setupSpinners() {

        setAdapter(typeSpinner, new String[]{"Hospital Type", "Government", "Private", "Clinic"});
        setAdapter(countrySpinner, new String[]{"Country", "India", "USA", "UK"});
        setAdapter(stateSpinner, new String[]{"State", "Karnataka", "Tamil Nadu", "Delhi"});
        setAdapter(districtSpinner, new String[]{"District", "Bangalore", "Chennai", "Delhi"});
        setAdapter(emergencySpinner, new String[]{"Emergency Available", "Yes", "No"});
    }

    private void setAdapter(Spinner spinner, String[] data) {

        ArrayAdapter<String> adapter = new ArrayAdapter<>(
                this,
                android.R.layout.simple_spinner_item,
                data
        );

        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spinner.setAdapter(adapter);

        spinner.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {
                TextView tv = (TextView) parent.getChildAt(0);
                if (tv != null) tv.setTextColor(Color.BLACK);
            }

            @Override
            public void onNothingSelected(AdapterView<?> parent) {}
        });
    }
}