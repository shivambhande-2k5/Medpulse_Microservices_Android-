package com.shivam.medpulsespringboot.UI.Patient;

import android.content.ClipData;
import android.content.ClipboardManager;
import android.content.Context;
import android.content.Intent;
import android.os.Bundle;
import android.widget.ImageButton;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.google.android.material.button.MaterialButton;
import com.shivam.medpulsespringboot.R;

public class PatientInformation extends AppCompatActivity {

    private TextView tvPatientIDDisplay;
    private ImageButton btnBack;
    private MaterialButton btnCopy, btnShare;

    private String patientId = "ID Not Found";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.patient_information);

        tvPatientIDDisplay = findViewById(R.id.tvPatientID);
        btnBack = findViewById(R.id.btnBack);
        btnCopy = findViewById(R.id.btnCopy);
        btnShare = findViewById(R.id.btnShare);

        String idFromHome = getIntent().getStringExtra("PATIENT_ID");

        if (idFromHome != null && !idFromHome.trim().isEmpty()) {
            patientId = idFromHome;
        }

        tvPatientIDDisplay.setText(patientId);

        if (btnBack != null) {
            btnBack.setOnClickListener(v -> finish());
        }

        if (btnCopy != null) {
            btnCopy.setOnClickListener(v -> copyPatientId());
        }

        if (btnShare != null) {
            btnShare.setOnClickListener(v -> sharePatientId());
        }
    }

    private void copyPatientId() {
        if (patientId.equals("ID Not Found")) {
            Toast.makeText(this, "Patient ID not found", Toast.LENGTH_SHORT).show();
            return;
        }

        ClipboardManager clipboardManager =
                (ClipboardManager) getSystemService(Context.CLIPBOARD_SERVICE);

        ClipData clipData = ClipData.newPlainText("Patient ID", patientId);

        if (clipboardManager != null) {
            clipboardManager.setPrimaryClip(clipData);
            Toast.makeText(this, "Patient ID copied", Toast.LENGTH_SHORT).show();
        }
    }

    private void sharePatientId() {
        if (patientId.equals("ID Not Found")) {
            Toast.makeText(this, "Patient ID not found", Toast.LENGTH_SHORT).show();
            return;
        }

        Intent shareIntent = new Intent(Intent.ACTION_SEND);
        shareIntent.setType("text/plain");
        shareIntent.putExtra(
                Intent.EXTRA_TEXT,
                "My MedPulse Patient ID is: " + patientId
        );

        startActivity(Intent.createChooser(shareIntent, "Share Patient ID"));
    }
}