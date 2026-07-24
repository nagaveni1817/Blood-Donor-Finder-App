package com.example.myapplication;

import android.view.*;
import android.widget.*;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import java.util.ArrayList;

public class DonationAdapter extends RecyclerView.Adapter<DonationAdapter.ViewHolder> {

    ArrayList<Request> list;

    public DonationAdapter(ArrayList<Request> list) {
        this.list = list;
    }

    public static class ViewHolder extends RecyclerView.ViewHolder {

        TextView name, blood, address;

        public ViewHolder(View view) {
            super(view);

            name = view.findViewById(R.id.name);
            blood = view.findViewById(R.id.bloodGroup);
            address = view.findViewById(R.id.address);
        }
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {

        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_donation, parent, false);

        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {

        Request req = list.get(position);

        holder.name.setText(req.name);
        holder.blood.setText(req.bloodGroup);
        holder.address.setText(req.address);
    }

    @Override
    public int getItemCount() {
        return list.size();
    }
}