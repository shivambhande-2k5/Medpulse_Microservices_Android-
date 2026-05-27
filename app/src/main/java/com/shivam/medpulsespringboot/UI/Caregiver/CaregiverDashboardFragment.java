package com.shivam.medpulsespringboot.UI.Caregiver;

import android.content.Context;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.text.TextUtils;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.shivam.medpulsespringboot.Adapters.MedicineAdapter;
import com.shivam.medpulsespringboot.Models.Medicine;
import com.shivam.medpulsespringboot.R;
import com.shivam.medpulsespringboot.RetrofitClient;

import java.util.ArrayList;
import java.util.List;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class CaregiverDashboardFragment extends Fragment {

    private TextView tvPatientName, tvAdherenceValue, tvPendingCount, tvTakenCount, tvMissedCount;
    private RecyclerView rvTodayMedicines;

    private MedicineAdapter adapter;
    private List<Medicine> medicineList = new ArrayList<>();
    private String connectedPatientId;

    @Nullable
    @Override
    public View onCreateView(
            @NonNull LayoutInflater inflater,
            @Nullable ViewGroup container,
            @Nullable Bundle savedInstanceState
    ) {
        View view = inflater.inflate(R.layout.activity_caregiver_dashboard, container, false);

        tvPatientName = view.findViewById(R.id.tvPatientName);
        tvAdherenceValue = view.findViewById(R.id.tvAdherenceValue);
        tvPendingCount = view.findViewById(R.id.tvPendingCount);
        tvTakenCount = view.findViewById(R.id.tvTakenCount);
        tvMissedCount = view.findViewById(R.id.tvMissedCount);
        rvTodayMedicines = view.findViewById(R.id.rvTodayMedicines);

        if (getArguments() != null) {
            connectedPatientId = getArguments().getString("PATIENT_ID");
        }

        if (TextUtils.isEmpty(connectedPatientId) && getContext() != null) {
            SharedPreferences prefs = getContext().getSharedPreferences("MedPulsePrefs", Context.MODE_PRIVATE);
            connectedPatientId = prefs.getString("connected_patient_id", null);
        }

        if (TextUtils.isEmpty(connectedPatientId)) {
            Toast.makeText(requireContext(), "No patient connected", Toast.LENGTH_LONG).show();
            return view;
        }

        tvPatientName.setText(connectedPatientId);

        adapter = new MedicineAdapter(medicineList, requireContext());
        rvTodayMedicines.setLayoutManager(new LinearLayoutManager(requireContext()));
        rvTodayMedicines.setAdapter(adapter);

        fetchPatientMedicines();

        return view;
    }

    @Override
    public void onResume() {
        super.onResume();

        if (!TextUtils.isEmpty(connectedPatientId)) {
            fetchPatientMedicines();
        }
    }

    private void fetchPatientMedicines() {
        RetrofitClient.getMedicineService().getMedicinesByPatientId(connectedPatientId)
                .enqueue(new Callback<List<Medicine>>() {
                    @Override
                    public void onResponse(Call<List<Medicine>> call, Response<List<Medicine>> response) {
                        if (!isAdded()) return;

                        if (response.isSuccessful() && response.body() != null) {
                            medicineList.clear();
                            medicineList.addAll(response.body());
                            adapter.notifyDataSetChanged();

                            updateStats(medicineList);
                        } else {
                            Toast.makeText(requireContext(), "No medicines found", Toast.LENGTH_SHORT).show();
                        }
                    }

                    @Override
                    public void onFailure(Call<List<Medicine>> call, Throwable t) {
                        if (!isAdded()) return;
                        Toast.makeText(requireContext(), "Failed: " + t.getMessage(), Toast.LENGTH_SHORT).show();
                    }
                });
    }

    private void updateStats(List<Medicine> medicines) {
        int total = medicines.size();
        int taken = 0;
        int missed = 0;
        int pending = 0;

        for (Medicine medicine : medicines) {
            String status = medicine.getStatus();

            if (status != null && status.equalsIgnoreCase("TAKEN")) {
                taken++;
            } else if (status != null &&
                    (status.equalsIgnoreCase("SKIPPED") || status.equalsIgnoreCase("MISSED"))) {
                missed++;
            } else {
                pending++;
            }
        }

        int adherence = total == 0 ? 0 : (taken * 100) / total;

        tvPendingCount.setText(String.valueOf(pending));
        tvTakenCount.setText(String.valueOf(taken));
        tvMissedCount.setText(String.valueOf(missed));
        tvAdherenceValue.setText(adherence + "%");
    }
}