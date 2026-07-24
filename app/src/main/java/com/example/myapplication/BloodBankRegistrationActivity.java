package com.example.myapplication;

import android.content.Intent;
import android.graphics.Color;
import android.os.Bundle;
import android.widget.*;

import androidx.appcompat.app.AppCompatActivity;

import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.database.FirebaseDatabase;

import java.util.HashMap;

public class BloodBankRegistrationActivity extends AppCompatActivity {

    Spinner countrySpinner, stateSpinner, districtSpinner;

    EditText nameInput, phoneInput, addressInput;
    Button registerBtn;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_blood_bank_registration);

        // 🔥 CONNECT VIEWS
        countrySpinner = findViewById(R.id.countrySpinner);
        stateSpinner = findViewById(R.id.stateSpinner);
        districtSpinner = findViewById(R.id.districtSpinner);

        nameInput = findViewById(R.id.name);
        phoneInput = findViewById(R.id.mobile);
        addressInput = findViewById(R.id.address);

        registerBtn = findViewById(R.id.registerBtn);

        setupSpinners();

        registerBtn.setOnClickListener(v -> registerBloodBank());
    }

    private void registerBloodBank() {

        String name = nameInput.getText().toString().trim();
        String phone = phoneInput.getText().toString().trim();
        String address = addressInput.getText().toString().trim();

        String country = countrySpinner.getSelectedItem().toString();
        String state = stateSpinner.getSelectedItem().toString();
        String district = districtSpinner.getSelectedItem().toString();

        if (name.isEmpty() || phone.isEmpty()) {
            Toast.makeText(this, "Fill required fields", Toast.LENGTH_SHORT).show();
            return;
        }

        // 🔥 GET LOGGED-IN USER (OTP USER)
        FirebaseUser user = FirebaseAuth.getInstance().getCurrentUser();

        if (user == null) {
            Toast.makeText(this, "Session expired. Login again.", Toast.LENGTH_SHORT).show();
            startActivity(new Intent(this, RoleSelectionActivity.class));
            finish();
            return;
        }

        String uid = user.getUid();

        // 🔥 DATA MAP
        HashMap<String, Object> data = new HashMap<>();
        data.put("name", name);
        data.put("mobile", phone);
        data.put("address", address);
        data.put("country", country);
        data.put("state", state);
        data.put("district", district);

        // 🔥 INITIAL STOCK VALUES
        data.put("A_pos", "0");
        data.put("A_neg", "0");
        data.put("B_pos", "0");
        data.put("B_neg", "0");
        data.put("O_pos", "0");
        data.put("O_neg", "0");
        data.put("AB_pos", "0");
        data.put("AB_neg", "0");

        // 🔥 SAVE TO FIREBASE
        FirebaseDatabase.getInstance()
                .getReference("bloodbanks")
                .child(uid)
                .setValue(data)
                .addOnSuccessListener(unused -> {

                    Toast.makeText(this, "Registration Successful", Toast.LENGTH_SHORT).show();

                    // 🚀 GO TO DASHBOARD
                    Intent intent = new Intent(this, BloodBankDashboardActivity.class);
                    intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
                    startActivity(intent);
                })
                .addOnFailureListener(e -> {
                    Toast.makeText(this, "Error: " + e.getMessage(), Toast.LENGTH_SHORT).show();
                });
    }

    private void setupSpinners() {

        setAdapter(countrySpinner, new String[]{"Country", "India", "USA", "UK"});
        setAdapter(stateSpinner, new String[]{"State", "Karnataka", "Tamil Nadu", "Delhi"});
        setAdapter(districtSpinner, new String[]{"District", "Bangalore", "Chennai", "Delhi"});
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
            public void onItemSelected(AdapterView<?> parent, android.view.View view, int position, long id) {
                TextView tv = (TextView) parent.getChildAt(0);
                if (tv != null) tv.setTextColor(Color.BLACK);
            }

            @Override
            public void onNothingSelected(AdapterView<?> parent) {}
        });
    }
}