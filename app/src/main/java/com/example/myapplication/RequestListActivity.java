package com.example.myapplication;

import android.os.Bundle;
import android.view.View;
import android.widget.TextView;
import android.widget.Toast;
import android.content.Intent;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.database.*;

import java.util.ArrayList;

public class RequestListActivity extends AppCompatActivity {

    RecyclerView recyclerView;
    TextView emptyView;

    ArrayList<Request> requestList;
    RequestAdapter adapter;

    DatabaseReference ref;


    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_request_list);

        recyclerView = findViewById(R.id.recyclerView);
        emptyView = findViewById(R.id.emptyView);

        recyclerView.setLayoutManager(new LinearLayoutManager(this));

        requestList = new ArrayList<>();
        adapter = new RequestAdapter(requestList);
        recyclerView.setAdapter(adapter);

        FirebaseUser user = FirebaseAuth.getInstance().getCurrentUser();

        if (user == null) {
            Toast.makeText(this, "Please login again", Toast.LENGTH_SHORT).show();
            startActivity(new Intent(this, RoleSelectionActivity.class));
            finish();
            return;
        }

        String uid = user.getUid();
        Toast.makeText(this,
                "Logged UID: " + uid,
                Toast.LENGTH_LONG).show();

        Toast.makeText(this, "UID: " + uid, Toast.LENGTH_SHORT).show();

        ref = FirebaseDatabase.getInstance()
                .getReference("requests")
                .child(uid);

        ref.addValueEventListener(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot snapshot) {

                requestList.clear();

                if (!snapshot.exists()) {
                    emptyView.setVisibility(View.VISIBLE);
                    recyclerView.setVisibility(View.GONE);
                    return;
                }

                for (DataSnapshot data : snapshot.getChildren()) {

                    Request req = data.getValue(Request.class);

                    if (req != null) {
                        req.key = data.getKey();

                        // 🔥 NULL SAFE (VERY IMPORTANT)
                        if (req.name == null) req.name = "Unknown";
                        if (req.bloodGroup == null) req.bloodGroup = "N/A";
                        if (req.address == null) req.address = "No address";

                        requestList.add(req);
                    }
                }

                if (requestList.isEmpty()) {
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
                Toast.makeText(RequestListActivity.this,
                        "Error: " + error.getMessage(),
                        Toast.LENGTH_SHORT).show();
            }
        });
    }
}