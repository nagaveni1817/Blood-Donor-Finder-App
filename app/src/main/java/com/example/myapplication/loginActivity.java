package com.example.myapplication;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.auth.PhoneAuthCredential;
import com.google.firebase.auth.PhoneAuthOptions;
import com.google.firebase.auth.PhoneAuthProvider;
import com.google.firebase.FirebaseException;

import java.util.concurrent.TimeUnit;

public class loginActivity extends AppCompatActivity {

    EditText phoneInput, otpInput;
    Button sendOtpBtn, verifyOtpBtn;

    FirebaseAuth auth;
    String verificationId;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_login);



        // Initialize Firebase
        auth = FirebaseAuth.getInstance();

        // Connect UI
        phoneInput = findViewById(R.id.phoneInput);
        otpInput = findViewById(R.id.otpInput);
        sendOtpBtn = findViewById(R.id.sendOtpBtn);
        verifyOtpBtn = findViewById(R.id.verifyOtpBtn);

        // SEND OTP
        sendOtpBtn.setOnClickListener(v -> {

            String phone = phoneInput.getText().toString().trim();

            if (phone.isEmpty()) {
                Toast.makeText(this, "Enter phone number", Toast.LENGTH_SHORT).show();
                return;
            }

            PhoneAuthOptions options =
                    PhoneAuthOptions.newBuilder(auth)
                            .setPhoneNumber("+91" + phone)
                            .setTimeout(60L, TimeUnit.SECONDS)
                            .setActivity(this)
                            .setCallbacks(callbacks)
                            .build();

            PhoneAuthProvider.verifyPhoneNumber(options);
        });

        // VERIFY OTP
        verifyOtpBtn.setOnClickListener(v -> {

            String otp = otpInput.getText().toString().trim();

            if (otp.isEmpty()) {
                Toast.makeText(this, "Enter OTP", Toast.LENGTH_SHORT).show();
                return;
            }

            PhoneAuthCredential credential =
                    PhoneAuthProvider.getCredential(verificationId, otp);

            signInUser(credential);
        });
    }

    // CALLBACKS
    PhoneAuthProvider.OnVerificationStateChangedCallbacks callbacks =
            new PhoneAuthProvider.OnVerificationStateChangedCallbacks() {

                @Override
                public void onVerificationCompleted(PhoneAuthCredential credential) {
                    signInUser(credential);
                }

                @Override
                public void onVerificationFailed(FirebaseException e) {
                    Toast.makeText(loginActivity.this, e.getMessage(), Toast.LENGTH_LONG).show();
                }

                @Override
                public void onCodeSent(String verId,
                                       PhoneAuthProvider.ForceResendingToken token) {

                    verificationId = verId;
                    Toast.makeText(loginActivity.this, "OTP Sent", Toast.LENGTH_SHORT).show();
                }
            };

    // SIGN IN
    private void signInUser(PhoneAuthCredential credential) {

        auth.signInWithCredential(credential)
                .addOnCompleteListener(task -> {

                    if (task.isSuccessful()) {

                        FirebaseUser user = task.getResult().getUser();
                        Toast.makeText(this, "Login Successful", Toast.LENGTH_SHORT).show();

                        // ✅ ONLY HERE NAVIGATION SHOULD HAPPEN
                        Intent intent = new Intent(loginActivity.this, RoleSelectionActivity.class);
                        startActivity(intent);
                        finish();

                    } else {
                        Toast.makeText(this, "Invalid OTP", Toast.LENGTH_SHORT).show();
                    }
                });
    }
}