package com.example.myapplication;

import android.content.Intent;
import android.os.Bundle;
import android.widget.*;

import androidx.appcompat.app.AppCompatActivity;

import com.google.firebase.database.*;

import java.util.ArrayList;

public class SearchActivity extends AppCompatActivity {

    Spinner bloodSpinner;
    EditText addressInput;
    Button searchBtn;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_search);

        bloodSpinner = findViewById(R.id.bloodSpinner);
        addressInput = findViewById(R.id.addressInput);
        searchBtn = findViewById(R.id.searchBtn);

        String[] bloodGroups = {"A+", "A-", "B+", "B-", "O+", "O-", "AB+", "AB-"};

        ArrayAdapter<String> adapter = new ArrayAdapter<>(
                this,
                android.R.layout.simple_spinner_dropdown_item,
                bloodGroups
        );

        bloodSpinner.setAdapter(adapter);

        searchBtn.setOnClickListener(v -> {

            ArrayList<Donor> donorList = new ArrayList<>();

            DatabaseReference ref = FirebaseDatabase.getInstance().getReference("donors");

            ref.get().addOnSuccessListener(snapshot -> {

                for (DataSnapshot data : snapshot.getChildren()) {
                    Donor donor = new Donor();

                    donor.uid = data.getKey();

                    donor.name = String.valueOf(data.child("name").getValue());
                    donor.bloodGroup = String.valueOf(data.child("bloodGroup").getValue());
                    donor.address = String.valueOf(data.child("address").getValue());
                    donor.mobile = String.valueOf(data.child("mobile").getValue());
                    donor.email = String.valueOf(data.child("email").getValue());

                    if (donor != null) {
                        donor.uid = data.getKey();
                        donorList.add(donor); // 🔥 TAKE ALL (NO FILTER)
                    }
                }

                // 🔥 ALWAYS OPEN NEXT SCREEN
                Intent intent = new Intent(SearchActivity.this, DonorListActivity.class);
                startActivity(intent);

            }).addOnFailureListener(e -> {
                Toast.makeText(this, "Error: " + e.getMessage(), Toast.LENGTH_SHORT).show();
            });
        });
    }
}