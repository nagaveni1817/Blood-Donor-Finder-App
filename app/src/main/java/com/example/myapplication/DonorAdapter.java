package com.example.myapplication;

import android.content.Intent;
import android.net.Uri;
import android.view.*;
import android.widget.*;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.DatabaseReference;

import java.util.ArrayList;
import java.util.HashMap;

public class DonorAdapter extends RecyclerView.Adapter<DonorAdapter.ViewHolder> {

    ArrayList<Donor> list;

    public DonorAdapter(ArrayList<Donor> list) {
        this.list = list;
    }

    public static class ViewHolder extends RecyclerView.ViewHolder {

        TextView name, blood, address;
        Button callBtn, emailBtn, requestBtn;

        public ViewHolder(View view) {
            super(view);

            name = view.findViewById(R.id.name);
            blood = view.findViewById(R.id.bloodGroup);
            address = view.findViewById(R.id.address);
            callBtn = view.findViewById(R.id.callBtn);
            emailBtn = view.findViewById(R.id.emailBtn);
            requestBtn = view.findViewById(R.id.requestBtn);
        }
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {

        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_donor_card, parent, false);

        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {

        Donor donor = list.get(position);

        // 🔥 NULL SAFE TEXT
        holder.name.setText(donor.name != null ? donor.name : "No Name");
        holder.blood.setText(donor.bloodGroup != null ? donor.bloodGroup : "N/A");
        holder.address.setText(donor.address != null ? donor.address : "No Address");

        // 📞 CALL BUTTON
        holder.callBtn.setOnClickListener(v -> {
            if (donor.mobile != null) {
                Intent intent = new Intent(Intent.ACTION_DIAL);
                intent.setData(Uri.parse("tel:" + String.valueOf(donor.mobile)));
                v.getContext().startActivity(intent);
            } else {
                Toast.makeText(v.getContext(), "No phone number", Toast.LENGTH_SHORT).show();
            }
        });

        // 📧 EMAIL BUTTON
        holder.emailBtn.setOnClickListener(v -> {
            if (donor.email != null) {
                Intent intent = new Intent(Intent.ACTION_SENDTO);
                intent.setData(Uri.parse("mailto:" + donor.email));
                intent.putExtra(Intent.EXTRA_SUBJECT, "Blood Request");
                v.getContext().startActivity(intent);
            } else {
                Toast.makeText(v.getContext(), "No email", Toast.LENGTH_SHORT).show();
            }
        });

        // 🔴 REQUEST BUTTON (SAFE)
        holder.requestBtn.setOnClickListener(v -> {

            try {

                if (donor.uid == null) {
                    Toast.makeText(v.getContext(), "Donor ID missing", Toast.LENGTH_SHORT).show();
                    return;
                }

                DatabaseReference ref = FirebaseDatabase.getInstance()
                        .getReference("requests")
                        .child(donor.uid);

                String requestId = ref.push().getKey();

                if (requestId == null) {
                    Toast.makeText(v.getContext(), "Error generating ID", Toast.LENGTH_SHORT).show();
                    return;
                }

                HashMap<String, String> map = new HashMap<>();
                map.put("name", "Blood Bank");
                map.put("bloodGroup", donor.bloodGroup != null ? donor.bloodGroup : "");
                map.put("address", donor.address != null ? donor.address : "");
                map.put("type", "Blood Bank");

                ref.child(requestId).setValue(map);

                Toast.makeText(v.getContext(), "Request Sent", Toast.LENGTH_SHORT).show();

            } catch (Exception e) {
                Toast.makeText(v.getContext(), "Error: " + e.getMessage(), Toast.LENGTH_LONG).show();
            }
        });
    }

    @Override
    public int getItemCount() {
        return list.size();
    }
}