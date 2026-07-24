package com.example.myapplication;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.appcompat.app.ActionBarDrawerToggle;
import androidx.appcompat.app.AppCompatActivity;
import androidx.drawerlayout.widget.DrawerLayout;
import androidx.appcompat.widget.Toolbar;

import com.google.android.material.navigation.NavigationView;

import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.database.*;

public class DonorDashboardActivity extends AppCompatActivity {

    DrawerLayout drawerLayout;
    NavigationView navigationView;

    // 🔥 ADD THIS
    TextView requestCount, donatedCount;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_donor_dashboard);

        drawerLayout = findViewById(R.id.drawerLayout);
        navigationView = findViewById(R.id.navigationView);

        // 🔥 CONNECT REQUEST COUNT
        requestCount = findViewById(R.id.requestCount);
        donatedCount = findViewById(R.id.donatedCount);

        // 🔥 TOOLBAR
        Toolbar toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);
        getSupportActionBar().setTitle("Donor");

        ActionBarDrawerToggle toggle = new ActionBarDrawerToggle(
                this, drawerLayout, toolbar,
                R.string.open, R.string.close);

        drawerLayout.addDrawerListener(toggle);
        toggle.syncState();

        // 🔥 HEADER DATA
        View headerView = navigationView.getHeaderView(0);

        TextView name = headerView.findViewById(R.id.userName);
        TextView phone = headerView.findViewById(R.id.userPhone);
        TextView blood = headerView.findViewById(R.id.userBlood);

        FirebaseUser user = FirebaseAuth.getInstance().getCurrentUser();

        if (user == null) return;

        String uid = user.getUid();

        // 🔥 DONOR DATA
        DatabaseReference donorRef = FirebaseDatabase.getInstance()
                .getReference("donors")
                .child(uid);

        donorRef.get().addOnSuccessListener(snapshot -> {
            if (snapshot.exists()) {
                name.setText(snapshot.child("name").getValue(String.class));
                phone.setText(snapshot.child("mobile").getValue(String.class));
                blood.setText(snapshot.child("bloodGroup").getValue(String.class));
            }
        });

        // 🔥 REQUEST COUNT (THIS IS YOUR MAIN FIX)
        DatabaseReference requestRef = FirebaseDatabase.getInstance()
                .getReference("requests")
                .child(uid);

        requestRef.addValueEventListener(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot snapshot) {

                int count = (int) snapshot.getChildrenCount();

                requestCount.setText(String.valueOf(count));
            }

            @Override
            public void onCancelled(@NonNull DatabaseError error) {}
        });
        DatabaseReference donationRef = FirebaseDatabase.getInstance()
                .getReference("donations")
                .child(uid);

        donationRef.addValueEventListener(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot snapshot) {

                int count = (int) snapshot.getChildrenCount();

                donatedCount.setText(String.valueOf(count));
            }

            @Override
            public void onCancelled(@NonNull DatabaseError error) {}
        });

        // 🔥 MENU CLICK
        navigationView.setNavigationItemSelectedListener(item -> {

            if (item.getItemId() == R.id.menu_requests) {
                startActivity(new Intent(this, RequestListActivity.class));
            }
            else if (item.getItemId() == R.id.menu_history) {
                startActivity(new Intent(this, DonationHistoryActivity.class));
            }
            else if (item.getItemId() == R.id.menu_profile) {
                startActivity(new Intent(this, ProfileActivity.class));
            }
            else if (item.getItemId() == R.id.menu_logout) {
                FirebaseAuth.getInstance().signOut();
                finish();
            }

            drawerLayout.closeDrawers();
            return true;
        });
    }
}