package com.example.myapplication;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.appcompat.app.ActionBarDrawerToggle;
import androidx.appcompat.app.AppCompatActivity;
import androidx.drawerlayout.widget.DrawerLayout;

import com.google.android.material.navigation.NavigationView;

import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;

public class HospitalDashboardActivity extends AppCompatActivity {

    DrawerLayout drawerLayout;
    NavigationView navigationView;

    LinearLayout requestBtn, searchBtn;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_hospital_dashboard);

        drawerLayout = findViewById(R.id.drawerLayout);
        navigationView = findViewById(R.id.navigationView);


        searchBtn = findViewById(R.id.searchBtn);

        // 🔥 TOOLBAR SETUP
        androidx.appcompat.widget.Toolbar toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);

        ActionBarDrawerToggle toggle = new ActionBarDrawerToggle(
                this, drawerLayout, toolbar,
                R.string.open, R.string.close);

        getSupportActionBar().setTitle("HOSPITAL");

        drawerLayout.addDrawerListener(toggle);
        toggle.syncState();

        // 🔥 BUTTON CLICK


        searchBtn.setOnClickListener(v -> {
            startActivity(new Intent(this, SearchActivity.class));
        });

        // 🔥 MENU CLICK (same style as yours)
        navigationView.setNavigationItemSelectedListener(item -> {

            if (item.getItemId() == R.id.menu_profile) {
                startActivity(new Intent(this, ProfileActivity.class));
            }
            else if (item.getItemId() == R.id.menu_logout) {
                finish();
            }

            drawerLayout.closeDrawers();
            return true;
        });

        // 🔥 HEADER DATA (same logic as donor)
        View headerView = navigationView.getHeaderView(0);

        TextView name = headerView.findViewById(R.id.userName);
        TextView phone = headerView.findViewById(R.id.userPhone);

        FirebaseUser user = FirebaseAuth.getInstance().getCurrentUser();

        if (user != null) {

            String uid = user.getUid();

            DatabaseReference ref = FirebaseDatabase.getInstance()
                    .getReference("hospitals") // 🔥 IMPORTANT (different from donor)
                    .child(uid);

            ref.get().addOnSuccessListener(snapshot -> {

                if (snapshot.exists()) {

                    name.setText(snapshot.child("name").getValue(String.class));
                    phone.setText(snapshot.child("mobile").getValue(String.class));
                }
            });
        }
    }
}