package com.example.myapplication;

import android.os.Bundle;
import android.widget.*;

import androidx.appcompat.app.AppCompatActivity;

import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.database.*;

import java.util.HashMap;

public class UpdateStockActivity extends AppCompatActivity {

    EditText aPos, aNeg, bPos, bNeg, oPos, oNeg, abPos, abNeg;
    Button updateBtn;

    DatabaseReference ref;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_update_stock);

        // CONNECT
        aPos = findViewById(R.id.aPos);
        aNeg = findViewById(R.id.aNeg);
        bPos = findViewById(R.id.bPos);
        bNeg = findViewById(R.id.bNeg);
        oPos = findViewById(R.id.oPos);
        oNeg = findViewById(R.id.oNeg);
        abPos = findViewById(R.id.abPos);
        abNeg = findViewById(R.id.abNeg);

        updateBtn = findViewById(R.id.updateBtn);

        String uid = FirebaseAuth.getInstance().getCurrentUser().getUid();

        ref = FirebaseDatabase.getInstance()
                .getReference("bloodbanks")
                .child(uid);

        // CLICK
        updateBtn.setOnClickListener(v -> updateStock());
    }

    private void updateStock() {

        HashMap<String, Object> map = new HashMap<>();

        map.put("A_pos", aPos.getText().toString());
        map.put("A_neg", aNeg.getText().toString());
        map.put("B_pos", bPos.getText().toString());
        map.put("B_neg", bNeg.getText().toString());
        map.put("O_pos", oPos.getText().toString());
        map.put("O_neg", oNeg.getText().toString());
        map.put("AB_pos", abPos.getText().toString());
        map.put("AB_neg", abNeg.getText().toString());

        ref.updateChildren(map).addOnSuccessListener(unused -> {
            Toast.makeText(this, "Stock Updated", Toast.LENGTH_SHORT).show();
            finish(); // go back to dashboard
        });
    }
}