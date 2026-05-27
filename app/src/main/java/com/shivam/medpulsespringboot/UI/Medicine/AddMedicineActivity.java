package com.shivam.medpulsespringboot.UI.Medicine;

import android.Manifest;
import android.app.TimePickerDialog;
import android.content.SharedPreferences;
import android.content.pm.PackageManager;
import android.graphics.Color;
import android.os.Build;
import android.os.Bundle;
import android.util.Log;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.core.app.ActivityCompat;
import androidx.core.content.ContextCompat;

import com.shivam.medpulsespringboot.Models.Medicine;
import com.shivam.medpulsespringboot.R;
import com.shivam.medpulsespringboot.RetrofitClient;

import java.util.Calendar;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class AddMedicineActivity extends AppCompatActivity {

    private EditText etMedicineName, etDosageValue;
    private Spinner unitSpinner;
    private TextView tvDisplayTime;
    private LinearLayout btnTimePicker;
    private Button btnBeforeFood, btnAfterFood, btnSave;

    private boolean isBeforeFood = true;
    private String patientId;
    private String selectedTime = "08:00 AM";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_add);

        requestNotificationPermission();

        SharedPreferences prefs = getSharedPreferences("MedPulsePrefs", MODE_PRIVATE);
        patientId = prefs.getString("backend_patient_id", null);

        if (patientId == null || patientId.equals("PAT-LOADING")) {
            Toast.makeText(this, "Patient ID not loaded. Please login again.", Toast.LENGTH_LONG).show();
            finish();
            return;
        }

        Log.d("PATIENT_ID_DEBUG", "Add medicine for patientId: " + patientId);

        etMedicineName = findViewById(R.id.etMedicineName);
        etDosageValue = findViewById(R.id.etDosageValue);
        unitSpinner = findViewById(R.id.unitSpinner);
        tvDisplayTime = findViewById(R.id.tvDisplayTime);
        btnTimePicker = findViewById(R.id.btnTimePicker);
        btnBeforeFood = findViewById(R.id.btnBeforeFood);
        btnAfterFood = findViewById(R.id.btnAfterFood);
        btnSave = findViewById(R.id.btnSave);

        String[] units = {"TABLET", "MG", "ML", "CAPSULE", "SPOON", "DROPS"};
        ArrayAdapter<String> adapter = new ArrayAdapter<>(this, android.R.layout.simple_spinner_dropdown_item, units);
        unitSpinner.setAdapter(adapter);

        btnTimePicker.setOnClickListener(v -> {
            Calendar c = Calendar.getInstance();
            int hour = c.get(Calendar.HOUR_OF_DAY);
            int minute = c.get(Calendar.MINUTE);

            TimePickerDialog timePickerDialog = new TimePickerDialog(this, (view, hourOfDay, minute1) -> {
                selectedTime = String.format("%02d:%02d", hourOfDay, minute1);
                tvDisplayTime.setText(selectedTime);
            }, hour, minute, false);

            timePickerDialog.show();
        });

        btnBeforeFood.setOnClickListener(v -> {
            isBeforeFood = true;
            btnBeforeFood.setBackgroundResource(R.drawable.skyblue_btn);
            btnBeforeFood.setTextColor(getResources().getColor(android.R.color.white));
            btnAfterFood.setBackgroundResource(android.R.color.transparent);
            btnAfterFood.setTextColor(Color.parseColor("#2E86DE"));
        });

        btnAfterFood.setOnClickListener(v -> {
            isBeforeFood = false;
            btnAfterFood.setBackgroundResource(R.drawable.skyblue_btn);
            btnAfterFood.setTextColor(getResources().getColor(android.R.color.white));
            btnBeforeFood.setBackgroundResource(android.R.color.transparent);
            btnBeforeFood.setTextColor(Color.parseColor("#2E86DE"));
        });

        btnSave.setOnClickListener(v -> sendDataToBackend());
    }

    private void sendDataToBackend() {
        String name = etMedicineName.getText().toString().trim();
        String amount = etDosageValue.getText().toString().trim();
        String unit = unitSpinner.getSelectedItem().toString();

        if (patientId == null || patientId.equals("PAT-LOADING")) {
            Toast.makeText(this, "Patient ID missing. Please login again.", Toast.LENGTH_SHORT).show();
            return;
        }

        if (name.isEmpty() || amount.isEmpty()) {
            Toast.makeText(this, "Please fill all details", Toast.LENGTH_SHORT).show();
            return;
        }

        Medicine medicine = new Medicine(null, name, amount, unit, selectedTime, isBeforeFood, patientId);

        Log.d("MEDICINE_SAVE_DEBUG", "Saving medicine for patientId: " + patientId);

        RetrofitClient.getMedicineService().addMedicine(medicine).enqueue(new Callback<Medicine>() {
            @Override
            public void onResponse(Call<Medicine> call, Response<Medicine> response) {
                if (response.isSuccessful() && response.body() != null) {
                    Medicine savedMedicine = response.body();

                    MedicineReminderScheduler.scheduleReminder(AddMedicineActivity.this, savedMedicine);

                    Toast.makeText(AddMedicineActivity.this, "Scheduled Successfully!", Toast.LENGTH_LONG).show();
                    finish();
                } else {
                    Log.e("API_ERROR", "Code: " + response.code());
                    Toast.makeText(AddMedicineActivity.this, "Server Error: " + response.code(), Toast.LENGTH_SHORT).show();
                }
            }

            @Override
            public void onFailure(Call<Medicine> call, Throwable t) {
                Log.e("API_FAILURE", t.getMessage() != null ? t.getMessage() : "Unknown error");
                Toast.makeText(AddMedicineActivity.this, "Network Failed!", Toast.LENGTH_SHORT).show();
            }
        });
    }

    private void requestNotificationPermission() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            if (ContextCompat.checkSelfPermission(this, Manifest.permission.POST_NOTIFICATIONS)
                    != PackageManager.PERMISSION_GRANTED) {

                ActivityCompat.requestPermissions(
                        this,
                        new String[]{Manifest.permission.POST_NOTIFICATIONS},
                        101
                );
            }
        }
    }
}