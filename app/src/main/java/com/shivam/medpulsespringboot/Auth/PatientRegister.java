package com.shivam.medpulsespringboot.Auth;

import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.text.TextUtils;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.google.firebase.auth.FirebaseAuth;
import com.shivam.medpulsespringboot.Models.Patient;

import com.shivam.medpulsespringboot.R;
import com.shivam.medpulsespringboot.UI.Patient.MainActivity;
import com.shivam.medpulsespringboot.RetrofitClient;
import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class PatientRegister extends AppCompatActivity {

    private EditText etName, etEmail, etPassword;
    private Button regBtn;
    private TextView goToLogin;
    private FirebaseAuth auth;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_patient_register);

        auth = FirebaseAuth.getInstance();

        etName = findViewById(R.id.RegName_patient);
        etEmail = findViewById(R.id.RegEmail_patient);
        etPassword = findViewById(R.id.RegPassword_patient);
        regBtn = findViewById(R.id.RegBtn_patient);
        goToLogin = findViewById(R.id.tvGoToLogin);

        regBtn.setOnClickListener(v -> handleRegistration());

        if (goToLogin != null) {
            goToLogin.setOnClickListener(v -> {
                startActivity(new Intent(PatientRegister.this, PatientLogin.class));
                finish();
            });
        }
    }

    private void handleRegistration() {
        String userName = etName.getText().toString().trim();
        String userEmail = etEmail.getText().toString().trim();
        String userPassword = etPassword.getText().toString().trim();

        if (TextUtils.isEmpty(userName)) { etName.setError("Name required"); return; }
        if (TextUtils.isEmpty(userEmail)) { etEmail.setError("Email required"); return; }
        if (userPassword.length() < 6) { etPassword.setError("Min 6 chars"); return; }

        regBtn.setEnabled(false);
        Toast.makeText(this, "Creating account...", Toast.LENGTH_SHORT).show();

        auth.createUserWithEmailAndPassword(userEmail, userPassword)
                .addOnCompleteListener(task -> {
                    if (task.isSuccessful()) {
                        // Firebase success! Ab Backend API call karo
                        registerUserToBackend(userName, userEmail);
                    } else {
                        regBtn.setEnabled(true);
                        String error = task.getException() != null ? task.getException().getMessage() : "Auth Failed";
                        Toast.makeText(this, error, Toast.LENGTH_LONG).show();
                    }
                });
    }

    private void registerUserToBackend(String name, String email) {
        Patient patient = new Patient();
        patient.setEmail(email);
        patient.setName(name);

        RetrofitClient.getPatientService().registerPatient(patient).enqueue(new Callback<Patient>() {
            @Override
            public void onResponse(Call<Patient> call, Response<Patient> response) {
                if (response.isSuccessful() && response.body() != null) {
                    // Backend se aayi unique ID save karo
                    String realId = response.body().getPatientId();

                    getSharedPreferences("MedPulsePrefs", MODE_PRIVATE).edit()
                            .putString("backend_patient_id", realId)
                            .apply();

                    Toast.makeText(PatientRegister.this, "Registration Successful!", Toast.LENGTH_SHORT).show();

                    startActivity(new Intent(PatientRegister.this, MainActivity.class));
                    finish();
                } else {
                    regBtn.setEnabled(true);
                    Toast.makeText(PatientRegister.this, "Backend sync failed!", Toast.LENGTH_SHORT).show();
                }
            }

            @Override
            public void onFailure(Call<Patient> call, Throwable t) {
                regBtn.setEnabled(true);
                Toast.makeText(PatientRegister.this, "Connection error: " + t.getMessage(), Toast.LENGTH_SHORT).show();
            }
        });
    }
}