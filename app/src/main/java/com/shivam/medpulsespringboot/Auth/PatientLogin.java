package com.shivam.medpulsespringboot.Auth;

import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.text.TextUtils;
import android.util.Log;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.appcompat.app.AppCompatActivity;

import com.google.android.gms.auth.api.signin.GoogleSignIn;
import com.google.android.gms.auth.api.signin.GoogleSignInAccount;
import com.google.android.gms.auth.api.signin.GoogleSignInClient;
import com.google.android.gms.auth.api.signin.GoogleSignInOptions;
import com.google.android.gms.common.SignInButton;
import com.google.android.gms.common.api.ApiException;
import com.google.android.gms.tasks.Task;
import com.google.firebase.auth.AuthCredential;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.auth.GoogleAuthProvider;
import com.shivam.medpulsespringboot.Models.Patient;
import com.shivam.medpulsespringboot.RetrofitClient;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

import com.shivam.medpulsespringboot.Models.Patient;
import com.shivam.medpulsespringboot.R;
import com.shivam.medpulsespringboot.UI.Patient.MainActivity;

import retrofit2.Call;

public class PatientLogin extends AppCompatActivity {

    private FirebaseAuth auth;
    private GoogleSignInClient googleSignInClient;
    private EditText etEmail, etPassword;
    private Button btnLogin;
    private SignInButton googleBtn;
    private TextView registerLink;

    private final ActivityResultLauncher<Intent> activityResultLauncher = registerForActivityResult(
            new ActivityResultContracts.StartActivityForResult(),
            result -> {
                if (result.getResultCode() == RESULT_OK && result.getData() != null) {
                    Task<GoogleSignInAccount> accountTask = GoogleSignIn.getSignedInAccountFromIntent(result.getData());
                    try {
                        GoogleSignInAccount account = accountTask.getResult(ApiException.class);
                        if (account != null) {
                            firebaseAuthWithGoogle(account.getIdToken());
                        }
                    } catch (ApiException e) {
                        Log.e("MedPulse", "Google Sign In Failed", e);
                    }
                }
            });

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_patient_login);

        auth = FirebaseAuth.getInstance();

        // Check Auto-Login
        if (auth.getCurrentUser() != null) {
            directRedirect(auth.getCurrentUser());
            return;
        }

        etEmail = findViewById(R.id.patient_email);
        etPassword = findViewById(R.id.patient_password);
        btnLogin = findViewById(R.id.btnPatientLogin);
        googleBtn = findViewById(R.id.signIN);
        registerLink = findViewById(R.id.tvGoToRegister);

        btnLogin.setOnClickListener(v -> loginUser());
        setupGoogleSignIn();

        googleBtn.setOnClickListener(v -> activityResultLauncher.launch(googleSignInClient.getSignInIntent()));

        if (registerLink != null) {
            registerLink.setOnClickListener(v -> {
                Intent intent = new Intent(PatientLogin.this, PatientRegister.class);
                startActivity(intent);
            });
        }
    }

    private void setupGoogleSignIn() {
        GoogleSignInOptions options = new GoogleSignInOptions.Builder(GoogleSignInOptions.DEFAULT_SIGN_IN)
                .requestIdToken(getString(R.string.default_web_client_id))
                .requestEmail()
                .build();
        googleSignInClient = GoogleSignIn.getClient(this, options);
    }

    private void loginUser() {
        String email = etEmail.getText().toString().trim();
        String password = etPassword.getText().toString().trim();

        if (TextUtils.isEmpty(email) || TextUtils.isEmpty(password)) {
            Toast.makeText(this, "Fields cannot be empty", Toast.LENGTH_SHORT).show();
            return;
        }

        auth.signInWithEmailAndPassword(email, password).addOnCompleteListener(task -> {
            if (task.isSuccessful()) {
                directRedirect(auth.getCurrentUser());
            } else {
                String error = task.getException() != null ? task.getException().getMessage() : "Unknown Error";
                Toast.makeText(this, "Login Failed: " + error, Toast.LENGTH_LONG).show();
            }
        });
    }

    private void firebaseAuthWithGoogle(String idToken) {
        AuthCredential credential = GoogleAuthProvider.getCredential(idToken, null);
        auth.signInWithCredential(credential).addOnCompleteListener(this, task -> {
            if (task.isSuccessful()) {
                directRedirect(auth.getCurrentUser());
            } else {
                Toast.makeText(this, "Google Auth Failed", Toast.LENGTH_SHORT).show();
            }
        });
    }

    private void directRedirect(FirebaseUser user) {
        if (user == null || user.getEmail() == null) {
            Toast.makeText(this, "User email not found", Toast.LENGTH_SHORT).show();
            return;
        }

        String uid = user.getUid();
        String email = user.getEmail();

        RetrofitClient.getPatientService().getPatientByEmail(email)
                .enqueue(new Callback<Patient>() {
                    @Override
                    public void onResponse(Call<Patient> call, Response<Patient> response) {
                        if (response.isSuccessful() && response.body() != null) {
                            String realId = response.body().getPatientId();

                            SharedPreferences.Editor editor =
                                    getSharedPreferences("MedPulsePrefs", MODE_PRIVATE).edit();

                            editor.putString("user_role", "patient");
                            editor.putString("patient_uid", uid);
                            editor.putString("backend_patient_id", realId);
                            editor.apply();

                            Toast.makeText(PatientLogin.this, "Welcome Back!", Toast.LENGTH_SHORT).show();

                            startActivity(new Intent(PatientLogin.this, MainActivity.class));
                            finish();
                        } else {
                            Toast.makeText(PatientLogin.this, "Patient data not found", Toast.LENGTH_SHORT).show();
                        }
                    }

                    @Override
                    public void onFailure(Call<Patient> call, Throwable t) {
                        Toast.makeText(PatientLogin.this, "Failed to load patient id: " + t.getMessage(), Toast.LENGTH_SHORT).show();
                    }
                });
    }
}