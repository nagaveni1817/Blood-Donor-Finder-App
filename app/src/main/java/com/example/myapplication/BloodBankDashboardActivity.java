package com.example.myapplication;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.TextView;
import android.widget.Toast;
import android.widget.Button;

import androidx.annotation.NonNull;
import androidx.appcompat.app.ActionBarDrawerToggle;
import androidx.appcompat.app.AppCompatActivity;
import androidx.drawerlayout.widget.DrawerLayout;
import androidx.appcompat.widget.Toolbar;

import com.google.android.material.navigation.NavigationView;

import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.database.*;

public class BloodBankDashboardActivity extends AppCompatActivity {

    DrawerLayout drawerLayout;
    NavigationView navigationView;

    TextView aPos, aNeg, bPos, bNeg, oPos, oNeg, abPos, abNeg;
    Button searchBtn;

    DatabaseReference ref;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_blood_bank_dashboard);

        // 🔥 DRAWER SETUP
        drawerLayout = findViewById(R.id.drawerLayout);
        navigationView = findViewById(R.id.navigationView);

        Toolbar toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);
        getSupportActionBar().setTitle("BLOOD BANK");

        ActionBarDrawerToggle toggle = new ActionBarDrawerToggle(
                this, drawerLayout, toolbar,
                R.string.open, R.string.close);

        drawerLayout.addDrawerListener(toggle);
        toggle.syncState();

        // 🔥 STOCK TEXT
        aPos = findViewById(R.id.aPos);
        aNeg = findViewById(R.id.aNeg);
        bPos = findViewById(R.id.bPos);
        bNeg = findViewById(R.id.bNeg);
        oPos = findViewById(R.id.oPos);
        oNeg = findViewById(R.id.oNeg);
        abPos = findViewById(R.id.abPos);
        abNeg = findViewById(R.id.abNeg);

        // 🔥 SEARCH BUTTON
        searchBtn = findViewById(R.id.searchBtn);
        searchBtn.setOnClickListener(v -> {
            startActivity(new Intent(BloodBankDashboardActivity.this, SearchActivity.class));
        });

        // 🔥 USER CHECK
        FirebaseUser user = FirebaseAuth.getInstance().getCurrentUser();

        if (user == null) {
            Toast.makeText(this, "Please login again", Toast.LENGTH_SHORT).show();
            finish();
            return;
        }

        String uid = user.getUid();

        ref = FirebaseDatabase.getInstance()
                .getReference("bloodbanks")
                .child(uid);

        // 🔥 REALTIME STOCK UPDATE
        ref.addValueEventListener(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot snapshot) {

                if (snapshot.exists()) {
                    aPos.setText("A+ : " + getValue(snapshot, "A_pos"));
                    aNeg.setText("A- : " + getValue(snapshot, "A_neg"));
                    bPos.setText("B+ : " + getValue(snapshot, "B_pos"));
                    bNeg.setText("B- : " + getValue(snapshot, "B_neg"));
                    oPos.setText("O+ : " + getValue(snapshot, "O_pos"));
                    oNeg.setText("O- : " + getValue(snapshot, "O_neg"));
                    abPos.setText("AB+ : " + getValue(snapshot, "AB_pos"));
                    abNeg.setText("AB- : " + getValue(snapshot, "AB_neg"));
                }
            }

            @Override
            public void onCancelled(@NonNull DatabaseError error) {}
        });

        // 🔥 HEADER DATA
        View header = navigationView.getHeaderView(0);

        TextView hName = header.findViewById(R.id.headerName);
        TextView hPhone = header.findViewById(R.id.headerPhone);
        TextView hAddress = header.findViewById(R.id.headerAddress);

        ref.get().addOnSuccessListener(snapshot -> {
            if (snapshot.exists()) {
                hName.setText(snapshot.child("name").getValue(String.class));
                hPhone.setText(snapshot.child("mobile").getValue(String.class));
                hAddress.setText(snapshot.child("address").getValue(String.class));
            }
        });

        // 🔥 MENU CLICK HANDLER (FIXED)
        navigationView.setNavigationItemSelectedListener(item -> {

            if (item.getItemId() == R.id.menu_update) {
                startActivity(new Intent(this, UpdateStockActivity.class));
            }

            else if (item.getItemId() == R.id.menu_profile) {  // ✅ FIXED
                startActivity(new Intent(this, BloodBankProfileActivity.class));
            }

            else if (item.getItemId() == R.id.menu_logout) {
                FirebaseAuth.getInstance().signOut();
                finish();
            }

            drawerLayout.closeDrawers();
            return true;
        });
    }

    private String getValue(DataSnapshot snapshot, String key) {
        String value = snapshot.child(key).getValue(String.class);
        return value != null ? value : "0";
    }
}