package com.shivam.medpulsespringboot.UI.Patient;

import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.text.TextUtils;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ProgressBar;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.android.material.card.MaterialCardView;
import com.shivam.medpulsespringboot.Adapters.MedicineAdapter;
import com.shivam.medpulsespringboot.Models.Medicine;
import com.shivam.medpulsespringboot.R;
import com.shivam.medpulsespringboot.RetrofitClient;

import java.util.ArrayList;
import java.util.List;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class HomeFragment extends Fragment {

    private RecyclerView rvMedicines;
    private MedicineAdapter adapter;
    private List<Medicine> medicineList = new ArrayList<>(); // Empty list initialize
    private TextView tvPatientId, tvStatsPercentage;
    private ProgressBar statsProgress;
    private MaterialCardView cardCaregivers;
    private String currentPatientId;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.activity_home_fragment, container, false);

        // UI IDs
        rvMedicines = view.findViewById(R.id.rvMedicines);
        tvPatientId = view.findViewById(R.id.tvPatientId);
        statsProgress = view.findViewById(R.id.statsProgress);
        tvStatsPercentage = view.findViewById(R.id.tvStatsPercentage);
        cardCaregivers = view.findViewById(R.id.cardCaregivers);

        // Fetch ID
        if (getContext() != null) {
            SharedPreferences prefs = getContext().getSharedPreferences("MedPulsePrefs", Context.MODE_PRIVATE);
            currentPatientId = prefs.getString("backend_patient_id", "PAT-LOADING");
        }
        tvPatientId.setText("ID: " + currentPatientId);

        // 🔥 Adapter initialize once
        adapter = new MedicineAdapter(medicineList, getContext());
        rvMedicines.setLayoutManager(new LinearLayoutManager(getContext()));
        rvMedicines.setAdapter(adapter);

        // Click listener
        if (cardCaregivers != null) {
            cardCaregivers.setOnClickListener(v -> {
                Intent intent = new Intent(getActivity(), PatientInformation.class);
                intent.putExtra("PATIENT_ID", currentPatientId);
                startActivity(intent);
            });
        }

        return view;
    }

    @Override
    public void onResume() {
        super.onResume();
        fetchMedicines();
    }

    private void fetchMedicines() {
        if (TextUtils.isEmpty(currentPatientId) || currentPatientId.equals("PAT-LOADING")) return;

        RetrofitClient.getMedicineService().getMedicinesByPatientId(currentPatientId)
                .enqueue(new Callback<List<Medicine>>() {
                    @Override
                    public void onResponse(Call<List<Medicine>> call, Response<List<Medicine>> response) {
                        if (response.isSuccessful() && response.body() != null) {
                            Log.d("API_DEBUG", "Medicines received: " + response.body().size());

                            // 🔥 List update logic (Naya adapter nahi banaya)
                            medicineList.clear();
                            medicineList.addAll(response.body());
                            adapter.notifyDataSetChanged();

                            updateDashboardStats(medicineList.size());
                        }
                    }
                    @Override
                    public void onFailure(Call<List<Medicine>> call, Throwable t) {
                        Log.e("API_DEBUG", "Error: " + t.getMessage());
                    }
                });
    }

    private void updateDashboardStats(int medicineCount) {
        int progress = Math.min(medicineCount * 20, 100);
        statsProgress.setProgress(progress);
        tvStatsPercentage.setText(progress + "%");
    }
}