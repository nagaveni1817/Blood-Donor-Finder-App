package com.example.myapplication;

import android.os.Bundle;
import android.view.View;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.firebase.database.*;

import java.util.ArrayList;

public class DonorListActivity extends AppCompatActivity {

    RecyclerView recyclerView;
    TextView emptyView;

    ArrayList<Donor> donorList;
    DonorAdapter adapter;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_donor_list);

        Toast.makeText(this, "DonorList Opened", Toast.LENGTH_LONG).show();

        recyclerView = findViewById(R.id.recyclerView);
        emptyView = findViewById(R.id.emptyView);

        recyclerView.setLayoutManager(new LinearLayoutManager(this));

        donorList = new ArrayList<>();
        adapter = new DonorAdapter(donorList);

        recyclerView.setAdapter(adapter);

        // 🔥 FIREBASE
        DatabaseReference ref = FirebaseDatabase.getInstance()
                .getReference("donors");

        ref.addValueEventListener(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot snapshot) {

                donorList.clear();

                for (DataSnapshot data : snapshot.getChildren()) {

                    Donor donor = new Donor();

                    donor.uid = data.getKey();

                    donor.name = String.valueOf(data.child("name").getValue());
                    donor.bloodGroup = String.valueOf(data.child("bloodGroup").getValue());
                    donor.address = String.valueOf(data.child("address").getValue());
                    donor.mobile = String.valueOf(data.child("mobile").getValue());
                    donor.email = String.valueOf(data.child("email").getValue());

                    donorList.add(donor);
                }

                // 🔥 DEBUG
                Toast.makeText(DonorListActivity.this,
                        "Donors Found: " + donorList.size(),
                        Toast.LENGTH_LONG).show();

                // 🔥 SHOW / HIDE
                if (donorList.isEmpty()) {

                    emptyView.setVisibility(View.VISIBLE);
                    recyclerView.setVisibility(View.GONE);

                } else {

                    emptyView.setVisibility(View.GONE);
                    recyclerView.setVisibility(View.VISIBLE);
                }

                adapter.notifyDataSetChanged();
            }

            @Override
            public void onCancelled(@NonNull DatabaseError error) {

                Toast.makeText(DonorListActivity.this,
                        error.getMessage(),
                        Toast.LENGTH_SHORT).show();
            }
        });
    }
}