package com.example.myapplication;

import android.os.Bundle;
import android.widget.*;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;

import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.database.*;

import java.util.HashMap;

public class ProfileActivity extends AppCompatActivity {

    EditText name, mobile, address, blood;
    Button updateBtn;

    DatabaseReference ref;
    String uid;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_profile);

        name = findViewById(R.id.name);
        mobile = findViewById(R.id.mobile);
        address = findViewById(R.id.address);
        blood = findViewById(R.id.blood);
        updateBtn = findViewById(R.id.updateBtn);

        uid = FirebaseAuth.getInstance().getCurrentUser().getUid();

        ref = FirebaseDatabase.getInstance()
                .getReference("donors")
                .child(uid);

        // 🔥 LOAD DATA
        ref.get().addOnSuccessListener(snapshot -> {
            if (snapshot.exists()) {
                name.setText(snapshot.child("name").getValue(String.class));
                mobile.setText(snapshot.child("mobile").getValue(String.class));
                address.setText(snapshot.child("address").getValue(String.class));
                blood.setText(snapshot.child("bloodGroup").getValue(String.class));
            }
        });

        // 🔥 UPDATE DATA
        updateBtn.setOnClickListener(v -> {

            HashMap<String, Object> map = new HashMap<>();
            map.put("name", name.getText().toString());
            map.put("mobile", mobile.getText().toString());
            map.put("address", address.getText().toString());
            map.put("bloodGroup", blood.getText().toString());

            ref.updateChildren(map).addOnSuccessListener(unused ->
                    Toast.makeText(this, "Updated Successfully", Toast.LENGTH_SHORT).show()
            );
        });
    }
}