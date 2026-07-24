package com.example.myapplication;

import android.view.*;
import android.widget.*;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.database.*;

import java.util.ArrayList;

public class RequestAdapter extends RecyclerView.Adapter<RequestAdapter.ViewHolder> {

    ArrayList<Request> list;

    public RequestAdapter(ArrayList<Request> list) {
        this.list = list;
    }

    public static class ViewHolder extends RecyclerView.ViewHolder {

        TextView name, blood, address, type;
        Button acceptBtn, rejectBtn;

        public ViewHolder(View view) {
            super(view);

            // 🔥 MATCH WITH XML IDS
            name = view.findViewById(R.id.name);
            blood = view.findViewById(R.id.bloodGroup);
            address = view.findViewById(R.id.address);
            type = view.findViewById(R.id.type);

            acceptBtn = view.findViewById(R.id.acceptBtn);
            rejectBtn = view.findViewById(R.id.rejectBtn);
        }
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {

        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_request, parent, false);

        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {

        Request req = list.get(position);

        // 🔥 NULL SAFE (VERY IMPORTANT)
        holder.name.setText(req.name != null ? req.name : "Unknown");
        holder.blood.setText(req.bloodGroup != null ? req.bloodGroup : "N/A");
        holder.address.setText(req.address != null ? req.address : "No address");
        holder.type.setText(req.type != null ? req.type : "Unknown");

        String uid = FirebaseAuth.getInstance().getCurrentUser().getUid();

        DatabaseReference requestRef = FirebaseDatabase.getInstance()
                .getReference("requests")
                .child(uid);

        DatabaseReference donationRef = FirebaseDatabase.getInstance()
                .getReference("donations")
                .child(uid);

        // ✅ ACCEPT
        holder.acceptBtn.setOnClickListener(v -> {

            if (req.key == null) return; // safety

            String newKey = donationRef.push().getKey();

            donationRef.child(newKey).setValue(req)
                    .addOnSuccessListener(unused -> {

                        // remove from requests
                        requestRef.child(req.key).removeValue();

                        Toast.makeText(v.getContext(),
                                "Accepted",
                                Toast.LENGTH_SHORT).show();
                    });
        });

        // ❌ REJECT
        holder.rejectBtn.setOnClickListener(v -> {

            if (req.key == null) return;

            requestRef.child(req.key).removeValue();

            Toast.makeText(v.getContext(),
                    "Rejected",
                    Toast.LENGTH_SHORT).show();
        });
    }

    @Override
    public int getItemCount() {
        return list.size();
    }
}