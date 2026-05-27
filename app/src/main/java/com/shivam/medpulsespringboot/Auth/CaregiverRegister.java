package com.shivam.medpulsespringboot.Auth;

import android.content.Intent;
import android.os.Bundle;
import android.text.TextUtils;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.shivam.medpulsespringboot.Models.Caregiver;
import com.shivam.medpulsespringboot.R;
import com.shivam.medpulsespringboot.RetrofitClient;
import com.shivam.medpulsespringboot.UI.Caregiver.ConnectCaregiverActivity;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class CaregiverRegister extends AppCompatActivity {

    private EditText etName, etEmail, etPassword;
    private Button regBtn;
    private TextView goToLogin;
    private FirebaseAuth auth;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_care_giver_register);

        auth = FirebaseAuth.getInstance();

        etName = findViewById(R.id.RegName_caregiver);
        etEmail = findViewById(R.id.RegEmail_caregiver);
        etPassword = findViewById(R.id.RegPassword_caregiver);
        regBtn = findViewById(R.id.RegBtn_caregiver);
        goToLogin = findViewById(R.id.tvGoToLoginCaregiver);

        regBtn.setOnClickListener(v -> handleRegistration());

        if (goToLogin != null) {
            goToLogin.setOnClickListener(v -> {
                startActivity(new Intent(CaregiverRegister.this, CareGiverLogin.class));
                finish();
            });
        }
    }

    private void handleRegistration() {
        String name = etName.getText().toString().trim();
        String email = etEmail.getText().toString().trim();
        String password = etPassword.getText().toString().trim();

        if (TextUtils.isEmpty(name)) {
            etName.setError("Name required");
            return;
        }

        if (TextUtils.isEmpty(email)) {
            etEmail.setError("Email required");
            return;
        }

        if (password.length() < 6) {
            etPassword.setError("Min 6 chars");
            return;
        }

        regBtn.setEnabled(false);
        Toast.makeText(this, "Creating caregiver account...", Toast.LENGTH_SHORT).show();

        auth.createUserWithEmailAndPassword(email, password)
                .addOnCompleteListener(task -> {
                    if (task.isSuccessful()) {
                        registerCaregiverToBackend(name, email, password);
                    } else {
                        regBtn.setEnabled(true);
                        String error = task.getException() != null
                                ? task.getException().getMessage()
                                : "Auth failed";
                        Toast.makeText(this, error, Toast.LENGTH_LONG).show();
                    }
                });
    }

    private void registerCaregiverToBackend(String name, String email, String password) {
        Caregiver caregiver = new Caregiver();
        caregiver.setName(name);
        caregiver.setEmail(email);
        caregiver.setPassword(password);

        RetrofitClient.getCaregiverService().registerCaregiver(caregiver)
                .enqueue(new Callback<Caregiver>() {
                    @Override
                    public void onResponse(Call<Caregiver> call, Response<Caregiver> response) {
                        if (response.isSuccessful() && response.body() != null) {
                            FirebaseUser currentUser = auth.getCurrentUser();

                            getSharedPreferences("MedPulsePrefs", MODE_PRIVATE).edit()
                                    .clear()
                                    .putString("user_role", "caregiver")
                                    .putString("caregiver_uid", currentUser != null ? currentUser.getUid() : "")
                                    .putString("caregiver_email", email)
                                    .apply();

                            Toast.makeText(CaregiverRegister.this, "Registration Successful!", Toast.LENGTH_SHORT).show();

                            startActivity(new Intent(CaregiverRegister.this, ConnectCaregiverActivity.class));
                            finish();
                        } else {
                            rollbackFirebaseUser("Backend sync failed. Please try again.");
                        }
                    }

                    @Override
                    public void onFailure(Call<Caregiver> call, Throwable t) {
                        rollbackFirebaseUser("Connection error. Please try again.");
                    }
                });
    }

    private void rollbackFirebaseUser(String message) {
        FirebaseUser currentUser = auth.getCurrentUser();

        if (currentUser == null) {
            regBtn.setEnabled(true);
            Toast.makeText(this, message, Toast.LENGTH_LONG).show();
            return;
        }

        currentUser.delete().addOnCompleteListener(deleteTask -> {
            auth.signOut();
            regBtn.setEnabled(true);

            if (deleteTask.isSuccessful()) {
                Toast.makeText(
                        CaregiverRegister.this,
                        message,
                        Toast.LENGTH_LONG
                ).show();
            } else {
                Toast.makeText(
                        CaregiverRegister.this,
                        message + " If this email shows already used, delete it from Firebase or login.",
                        Toast.LENGTH_LONG
                ).show();
            }
        });
    }
}