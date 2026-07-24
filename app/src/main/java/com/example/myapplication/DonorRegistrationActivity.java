package com.example.myapplication;

import android.app.DatePickerDialog;
import android.content.Intent;
import android.os.Bundle;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Spinner;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;

import java.util.Calendar;
import java.util.HashMap;

public class DonorRegistrationActivity extends AppCompatActivity {

    Spinner genderSpinner, bloodSpinner, countrySpinner, stateSpinner, districtSpinner, availabilitySpinner;

    EditText nameInput, dobInput, addressInput, emailInput, mobileInput;

    Button registerBtn;

    DatabaseReference database;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_donor_registration);

        // 🔹 CONNECT VIEWS
        nameInput = findViewById(R.id.nameInput);
        dobInput = findViewById(R.id.dobInput);
        addressInput = findViewById(R.id.addressInput);
        emailInput = findViewById(R.id.emailInput);
        mobileInput = findViewById(R.id.phoneInput);

        genderSpinner = findViewById(R.id.genderSpinner);
        bloodSpinner = findViewById(R.id.bloodSpinner);
        countrySpinner = findViewById(R.id.countrySpinner);
        stateSpinner = findViewById(R.id.stateSpinner);
        districtSpinner = findViewById(R.id.districtSpinner);
        availabilitySpinner = findViewById(R.id.availabilitySpinner);

        registerBtn = findViewById(R.id.registerBtn);

        // 🔹 FIREBASE INIT
        database = FirebaseDatabase.getInstance().getReference("donors");

        // 🔹 SET SPINNERS
        setupSpinners();

        // 🔹 DATE PICKER
        dobInput.setOnClickListener(v -> showDatePicker());

        // 🔥 REGISTER BUTTON
        registerBtn.setOnClickListener(v -> saveData());

            // 🔥 After saving data (Firebase or validation)
             // IMPORTANT → prevents going back
        }

    // 🔥 SAVE DATA TO FIREBASE
    private void saveData() {

        String name = nameInput.getText().toString().trim();
        String gender = genderSpinner.getSelectedItem().toString();
        String blood = bloodSpinner.getSelectedItem().toString();
        String dob = dobInput.getText().toString().trim();
        String address = addressInput.getText().toString().trim();
        String country = countrySpinner.getSelectedItem().toString();
        String state = stateSpinner.getSelectedItem().toString();
        String district = districtSpinner.getSelectedItem().toString();

        String email = emailInput.getText().toString().trim();
        String mobile = mobileInput.getText().toString().trim();
        String availability = availabilitySpinner.getSelectedItem().toString();

        // 🔴 VALIDATION
        if (name.isEmpty() || mobile.isEmpty()) {
            Toast.makeText(this, "Enter required fields", Toast.LENGTH_SHORT).show();
            return;
        }

        // 🔥 CREATE DATA
        HashMap<String, String> donor = new HashMap<>();
        donor.put("name", name);
        donor.put("gender", gender);
        donor.put("bloodGroup", blood);
        donor.put("dob", dob);
        donor.put("address", address);
        donor.put("country", country);
        donor.put("state", state);
        donor.put("district", district);
        donor.put("email", email);
        donor.put("mobile", mobile);
        donor.put("availability", availability);
        donor.put("uid", FirebaseAuth.getInstance().getCurrentUser().getUid());
        // 🔥 PUSH TO FIREBASE
        String id = FirebaseAuth.getInstance().getCurrentUser().getUid();


        database.child(id).setValue(donor)
                .addOnCompleteListener(task -> {
                    if (task.isSuccessful()) {

                        Toast.makeText(this, "Registered Successfully", Toast.LENGTH_SHORT).show();

                        // 🔥 GO TO DASHBOARD
                        Intent intent = new Intent(DonorRegistrationActivity.this, DonorDashboardActivity.class);
                        startActivity(intent);

                        finish(); // prevent going back

                    } else {
                        Toast.makeText(this, "Failed to save", Toast.LENGTH_SHORT).show();
                    }
                });
    }

    // 🔥 SPINNER DATA
    private void setupSpinners() {

        setAdapter(genderSpinner, new String[]{
                "Select Gender", "Male", "Female", "Others"
        });

        setAdapter(bloodSpinner, new String[]{
                "Select Blood Group", "A+", "A-", "B+", "B-", "AB+", "AB-", "O+", "O-"
        });

        setAdapter(countrySpinner, new String[]{
                "Select Country", "India", "USA", "UK"
        });

        setAdapter(stateSpinner, new String[]{
                "Select State", "Karnataka", "Tamil Nadu", "Delhi"
        });

        setAdapter(districtSpinner, new String[]{
                "Select District", "Bangalore", "Chennai", "Delhi"
        });

        setAdapter(availabilitySpinner, new String[]{
                "Select Availability", "Available", "Not Available"
        });
    }

    // 🔥 ADAPTER METHOD
    private void setAdapter(Spinner spinner, String[] data) {

        ArrayAdapter<String> adapter = new ArrayAdapter<>(
                this,
                android.R.layout.simple_spinner_item,
                data
        );

        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);

        spinner.setAdapter(adapter);
    }

    // 🔥 DATE PICKER
    private void showDatePicker() {
        Calendar calendar = Calendar.getInstance();

        DatePickerDialog picker = new DatePickerDialog(this,
                (view, year, month, day) ->
                        dobInput.setText(day + "/" + (month + 1) + "/" + year),
                calendar.get(Calendar.YEAR),
                calendar.get(Calendar.MONTH),
                calendar.get(Calendar.DAY_OF_MONTH));

        picker.show();
    }
}