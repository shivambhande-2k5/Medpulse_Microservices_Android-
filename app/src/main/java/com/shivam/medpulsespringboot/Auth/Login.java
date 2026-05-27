package com.shivam.medpulsespringboot.Auth;

import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;

import androidx.appcompat.app.AppCompatActivity;

import com.google.android.material.card.MaterialCardView;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.shivam.medpulsespringboot.R;
import com.shivam.medpulsespringboot.UI.Caregiver.CaregiverMainActivity;
import com.shivam.medpulsespringboot.UI.Caregiver.ConnectCaregiverActivity;
import com.shivam.medpulsespringboot.UI.Patient.MainActivity;

public class Login extends AppCompatActivity {

    private MaterialCardView cardPatient, cardCaregiver;
    private FirebaseAuth mAuth;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        mAuth = FirebaseAuth.getInstance();

        SharedPreferences prefs = getSharedPreferences("MedPulsePrefs", MODE_PRIVATE);
        String role = prefs.getString("user_role", "");

        FirebaseUser currentUser = mAuth.getCurrentUser();

        if (currentUser != null && !role.isEmpty()) {
            if ("caregiver".equals(role)) {
                String connectedPatientId = prefs.getString("connected_patient_id", "");

                if (connectedPatientId.isEmpty()) {
                    startActivity(new Intent(Login.this, ConnectCaregiverActivity.class));
                } else {
                    startActivity(new Intent(Login.this, CaregiverMainActivity.class));
                }

                finish();
                return;
            }

            if ("patient".equals(role)) {
                startActivity(new Intent(Login.this, MainActivity.class));
                finish();
                return;
            }
        }

        setContentView(R.layout.activity_login);

        cardPatient = findViewById(R.id.cardPatient);
        cardCaregiver = findViewById(R.id.cardCaregiver);

        cardPatient.setOnClickListener(v -> {
            mAuth.signOut();
            getSharedPreferences("MedPulsePrefs", MODE_PRIVATE).edit().clear().apply();

            startActivity(new Intent(Login.this, PatientLogin.class));
        });

        cardCaregiver.setOnClickListener(v -> {
            mAuth.signOut();
            getSharedPreferences("MedPulsePrefs", MODE_PRIVATE).edit().clear().apply();

            startActivity(new Intent(Login.this, CareGiverLogin.class));
        });
    }
}