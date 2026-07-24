package com.example.myapplication;

import android.os.Bundle;
import android.widget.*;
import androidx.appcompat.app.AppCompatActivity;

import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.database.*;

import java.util.HashMap;

public class BloodBankProfileActivity extends AppCompatActivity {

    EditText name, phone, address;
    Button updateBtn;

    DatabaseReference ref;
    String uid;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_blood_bank_profile);

        name = findViewById(R.id.name);
        phone = findViewById(R.id.phone);
        address = findViewById(R.id.address);
        updateBtn = findViewById(R.id.updateBtn);

        uid = FirebaseAuth.getInstance().getCurrentUser().getUid();

        ref = FirebaseDatabase.getInstance()
                .getReference("bloodbanks")
                .child(uid);

        // 🔥 LOAD DATA
        ref.get().addOnSuccessListener(snapshot -> {
            if (snapshot.exists()) {
                name.setText(snapshot.child("name").getValue(String.class));
                phone.setText(snapshot.child("mobile").getValue(String.class));
                address.setText(snapshot.child("address").getValue(String.class));
            }
        });

        // 🔥 UPDATE DATA
        updateBtn.setOnClickListener(v -> {

            HashMap<String, Object> map = new HashMap<>();
            map.put("name", name.getText().toString());
            map.put("mobile", phone.getText().toString());
            map.put("address", address.getText().toString());

            ref.updateChildren(map).addOnSuccessListener(unused ->
                    Toast.makeText(this, "Updated Successfully", Toast.LENGTH_SHORT).show()
            );
        });
    }
}