package com.shivam.medpulsespringboot.UI.Caregiver;

import android.content.SharedPreferences;
import android.os.Bundle;
import android.text.TextUtils;
import android.util.Log;
import androidx.appcompat.app.AppCompatActivity;
import androidx.fragment.app.Fragment;
import com.google.android.material.bottomnavigation.BottomNavigationView;
import com.google.firebase.messaging.FirebaseMessaging; // Sahi Import
import com.shivam.medpulsespringboot.R;
import com.shivam.medpulsespringboot.RetrofitClient; // Agar ye red hai toh check karo package name sahi hai ya nahi
import retrofit2.Call;
import retrofit2.Callback; // Sahi Import
import retrofit2.Response; // Sahi Import

public class CaregiverMainActivity extends AppCompatActivity {

    private String connectedPatientId;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_caregiver_main);

        // Firebase Token Update Logic
        FirebaseMessaging.getInstance().getToken().addOnSuccessListener(token -> {
            SharedPreferences prefs = getSharedPreferences("MedPulsePrefs", MODE_PRIVATE);
            String caregiverEmail = prefs.getString("caregiver_email", "");

            if (!caregiverEmail.isEmpty()) {
                // Retrofit call to update token
                RetrofitClient.getCaregiverService().updateCaregiverToken(caregiverEmail, token)
                        .enqueue(new Callback<Void>() { // Sahi Callback
                            @Override
                            public void onResponse(Call<Void> call, Response<Void> response) {
                                Log.d("FCM", "Token updated on server");
                            }

                            @Override
                            public void onFailure(Call<Void> call, Throwable t) {
                                Log.e("FCM", "Failed to update token");
                            }
                        });
            }
        });

        // Baaki Dashboard Logic
        connectedPatientId = getIntent().getStringExtra("PATIENT_ID");
        if (TextUtils.isEmpty(connectedPatientId)) {
            SharedPreferences prefs = getSharedPreferences("MedPulsePrefs", MODE_PRIVATE);
            connectedPatientId = prefs.getString("connected_patient_id", null);
        }

        BottomNavigationView bottomNav = findViewById(R.id.bottom_nav_caregiver);
        if (savedInstanceState == null) {
            loadFragment(new CaregiverDashboardFragment());
        }

        bottomNav.setOnItemSelectedListener(item -> {
            if (item.getItemId() == R.id.nav_home) {
                return loadFragment(new CaregiverDashboardFragment());
            }
            return false;
        });
    }

    private boolean loadFragment(Fragment fragment) {
        if (fragment != null) {
            Bundle bundle = new Bundle();
            bundle.putString("PATIENT_ID", connectedPatientId);
            fragment.setArguments(bundle);
            getSupportFragmentManager().beginTransaction()
                    .replace(R.id.caregiver_container, fragment)
                    .commit();
            return true;
        }
        return false;
    }
}