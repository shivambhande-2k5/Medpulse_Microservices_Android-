package com.shivam.medpulsespringboot.UI.Caregiver;

import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.text.TextUtils;
import android.view.View;
import android.widget.EditText;
import android.widget.ProgressBar;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;

import com.google.android.material.button.MaterialButton;
import com.shivam.medpulsespringboot.Models.Caregiver;
import com.shivam.medpulsespringboot.Models.ConnectPatientRequest;
import com.shivam.medpulsespringboot.R;
import com.shivam.medpulsespringboot.RetrofitClient;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class ConnectCaregiverActivity extends AppCompatActivity {

    private EditText etConnectPatientID;
    private MaterialButton btnConnect;
    private ProgressBar progressBar;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_connect_caregiver);

        etConnectPatientID = findViewById(R.id.etConnectPatientID);
        btnConnect = findViewById(R.id.btnConnect);
        progressBar = findViewById(R.id.progressBar);

        btnConnect.setOnClickListener(v -> {
            String inputID = etConnectPatientID.getText().toString().trim();

            if (TextUtils.isEmpty(inputID)) {
                Toast.makeText(this, "Enter the Patient ID first!", Toast.LENGTH_SHORT).show();
                return;
            }

            verifyAndConnect(inputID);
        });
    }

    private void verifyAndConnect(String patientId) {
        String cleanId = patientId.trim().toUpperCase();

        if (!cleanId.startsWith("PAT-")) {
            Toast.makeText(this, "Patient ID should start with PAT-", Toast.LENGTH_SHORT).show();
            return;
        }

        setLoadingState(true);

        RetrofitClient.getPatientService().validatePatient(cleanId)
                .enqueue(new Callback<Boolean>() {
                    @Override
                    public void onResponse(Call<Boolean> call, Response<Boolean> response) {
                        if (response.isSuccessful() && Boolean.TRUE.equals(response.body())) {
                            saveConnectionToBackend(cleanId);
                        } else {
                            setLoadingState(false);
                            Toast.makeText(ConnectCaregiverActivity.this, "Invalid Patient ID", Toast.LENGTH_SHORT).show();
                        }
                    }

                    @Override
                    public void onFailure(Call<Boolean> call, Throwable t) {
                        setLoadingState(false);
                        Toast.makeText(ConnectCaregiverActivity.this, "Server Error: " + t.getMessage(), Toast.LENGTH_SHORT).show();
                    }
                });
    }

    private void saveConnectionToBackend(String patientId) {
        SharedPreferences prefs = getSharedPreferences("MedPulsePrefs", MODE_PRIVATE);
        String caregiverEmail = prefs.getString("caregiver_email", "");

        if (TextUtils.isEmpty(caregiverEmail)) {
            setLoadingState(false);
            Toast.makeText(this, "Caregiver email not found. Please login again.", Toast.LENGTH_SHORT).show();
            return;
        }

        ConnectPatientRequest request = new ConnectPatientRequest(caregiverEmail, patientId);

        RetrofitClient.getCaregiverService().connectPatient(request)
                .enqueue(new Callback<Caregiver>() {
                    @Override
                    public void onResponse(Call<Caregiver> call, Response<Caregiver> response) {
                        setLoadingState(false);

                        if (response.isSuccessful() && response.body() != null) {
                            getSharedPreferences("MedPulsePrefs", MODE_PRIVATE).edit()
                                    .putString("connected_patient_id", patientId)
                                    .apply();

                            Toast.makeText(ConnectCaregiverActivity.this, "Connected successfully!", Toast.LENGTH_SHORT).show();

                            Intent intent = new Intent(ConnectCaregiverActivity.this, CaregiverMainActivity.class);
                            intent.putExtra("PATIENT_ID", patientId);
                            intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
                            startActivity(intent);
                            finish();
                        } else {
                            Toast.makeText(ConnectCaregiverActivity.this, "Connection save failed: " + response.code(), Toast.LENGTH_SHORT).show();
                        }
                    }

                    @Override
                    public void onFailure(Call<Caregiver> call, Throwable t) {
                        setLoadingState(false);
                        Toast.makeText(ConnectCaregiverActivity.this, "Connection failed: " + t.getMessage(), Toast.LENGTH_SHORT).show();
                    }
                });
    }

    private void setLoadingState(boolean isLoading) {
        if (progressBar != null) {
            progressBar.setVisibility(isLoading ? View.VISIBLE : View.GONE);
        }

        if (btnConnect != null) {
            btnConnect.setEnabled(!isLoading);
        }

        if (etConnectPatientID != null) {
            etConnectPatientID.setEnabled(!isLoading);
        }
    }
}