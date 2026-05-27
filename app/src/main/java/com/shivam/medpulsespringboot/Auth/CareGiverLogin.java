package com.shivam.medpulsespringboot.Auth;

import android.content.Intent;
import android.os.Bundle;
import android.text.TextUtils;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ProgressBar;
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
import com.shivam.medpulsespringboot.Models.Caregiver;
import com.shivam.medpulsespringboot.R;
import com.shivam.medpulsespringboot.RetrofitClient;
import com.shivam.medpulsespringboot.UI.Caregiver.ConnectCaregiverActivity;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class CareGiverLogin extends AppCompatActivity {

    private EditText etEmail, etPassword;
    private Button btnLogin;
    private SignInButton googleBtn;
    private ProgressBar progressBar;
    private FirebaseAuth mAuth;
    private GoogleSignInClient googleSignInClient;
    private TextView tvRegister;

    private final ActivityResultLauncher<Intent> googleLauncher = registerForActivityResult(
            new ActivityResultContracts.StartActivityForResult(),
            result -> {
                if (result.getResultCode() == RESULT_OK && result.getData() != null) {
                    Task<GoogleSignInAccount> task = GoogleSignIn.getSignedInAccountFromIntent(result.getData());
                    try {
                        GoogleSignInAccount account = task.getResult(ApiException.class);
                        if (account != null) {
                            firebaseAuthWithGoogle(account.getIdToken());
                        }
                    } catch (ApiException e) {
                        setLoading(false);
                        Toast.makeText(this, "Google Sign In Failed", Toast.LENGTH_SHORT).show();
                    }
                } else {
                    setLoading(false);
                }
            });

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_care_giver_login);

        mAuth = FirebaseAuth.getInstance();

        etEmail = findViewById(R.id.etEmail);
        etPassword = findViewById(R.id.etPassword);
        btnLogin = findViewById(R.id.btnCaregiverLogin);
        googleBtn = findViewById(R.id.googleSignInCaregiver);
        progressBar = findViewById(R.id.progressBar);
        tvRegister = findViewById(R.id.tvGoToRegister);

        String savedRole = getSharedPreferences("MedPulsePrefs", MODE_PRIVATE)
                .getString("user_role", "");

        if (mAuth.getCurrentUser() != null) {
            if ("caregiver".equals(savedRole)) {
                fetchCaregiverAndRedirect(mAuth.getCurrentUser());
                return;
            } else {
                mAuth.signOut();
                getSharedPreferences("MedPulsePrefs", MODE_PRIVATE).edit().clear().apply();
            }
        }

        if (tvRegister != null) {
            tvRegister.setOnClickListener(v -> {
                startActivity(new Intent(CareGiverLogin.this, CaregiverRegister.class));
            });
        }

        GoogleSignInOptions gso = new GoogleSignInOptions.Builder(GoogleSignInOptions.DEFAULT_SIGN_IN)
                .requestIdToken(getString(R.string.default_web_client_id))
                .requestEmail()
                .build();

        googleSignInClient = GoogleSignIn.getClient(this, gso);

        btnLogin.setOnClickListener(v -> loginCaregiver());

        if (googleBtn != null) {
            googleBtn.setOnClickListener(v -> {
                setLoading(true);
                googleSignInClient.signOut().addOnCompleteListener(task -> {
                    googleLauncher.launch(googleSignInClient.getSignInIntent());
                });
            });
        }
    }

    private void loginCaregiver() {
        String email = etEmail.getText().toString().trim();
        String password = etPassword.getText().toString().trim();

        if (TextUtils.isEmpty(email) || TextUtils.isEmpty(password)) {
            Toast.makeText(this, "Please fill all details", Toast.LENGTH_SHORT).show();
            return;
        }

        setLoading(true);

        mAuth.signInWithEmailAndPassword(email, password).addOnCompleteListener(task -> {
            if (task.isSuccessful()) {
                fetchCaregiverAndRedirect(mAuth.getCurrentUser());
            } else {
                setLoading(false);
                Toast.makeText(this, "Login Failed", Toast.LENGTH_SHORT).show();
            }
        });
    }

    private void firebaseAuthWithGoogle(String idToken) {
        setLoading(true);

        AuthCredential credential = GoogleAuthProvider.getCredential(idToken, null);
        mAuth.signInWithCredential(credential).addOnCompleteListener(this, task -> {
            if (task.isSuccessful()) {
                fetchCaregiverAndRedirect(mAuth.getCurrentUser());
            } else {
                setLoading(false);
                Toast.makeText(this, "Google Auth Failed", Toast.LENGTH_SHORT).show();
            }
        });
    }

    private void fetchCaregiverAndRedirect(FirebaseUser user) {
        if (user == null || user.getEmail() == null) {
            setLoading(false);
            Toast.makeText(this, "User email not found", Toast.LENGTH_SHORT).show();
            return;
        }

        String uid = user.getUid();
        String email = user.getEmail();

        RetrofitClient.getCaregiverService().getCaregiverByEmail(email)
                .enqueue(new Callback<Caregiver>() {
                    @Override
                    public void onResponse(Call<Caregiver> call, Response<Caregiver> response) {
                        setLoading(false);

                        if (response.isSuccessful() && response.body() != null) {
                            getSharedPreferences("MedPulsePrefs", MODE_PRIVATE).edit()
                                    .clear()
                                    .putString("user_role", "caregiver")
                                    .putString("caregiver_uid", uid)
                                    .putString("caregiver_email", email)
                                    .apply();

                            Intent intent = new Intent(CareGiverLogin.this, ConnectCaregiverActivity.class);
                            intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
                            startActivity(intent);
                            finish();
                        } else {
                            mAuth.signOut();
                            Toast.makeText(CareGiverLogin.this, "Caregiver data not found. Please register.", Toast.LENGTH_LONG).show();
                        }
                    }

                    @Override
                    public void onFailure(Call<Caregiver> call, Throwable t) {
                        setLoading(false);
                        Toast.makeText(CareGiverLogin.this, "Failed: " + t.getMessage(), Toast.LENGTH_SHORT).show();
                    }
                });
    }

    private void setLoading(boolean isLoading) {
        if (progressBar != null) progressBar.setVisibility(isLoading ? View.VISIBLE : View.GONE);
        if (btnLogin != null) btnLogin.setEnabled(!isLoading);
    }
}