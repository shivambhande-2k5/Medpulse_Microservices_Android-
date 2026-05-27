package com.shivam.medpulsespringboot.UI.Medicine;

import android.app.NotificationManager;
import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.widget.Toast;

import com.shivam.medpulsespringboot.Models.Medicine;
import com.shivam.medpulsespringboot.RetrofitClient;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class MedicineActionReceiver extends BroadcastReceiver {

    public static final String ACTION_TAKEN = "ACTION_TAKEN";
    public static final String ACTION_SKIP = "ACTION_SKIP";
    public static final String ACTION_SNOOZE = "ACTION_SNOOZE";

    @Override
    public void onReceive(Context context, Intent intent) {

        String action = intent.getAction();
        String patientId = intent.getStringExtra("patientId");
        String medicineId = intent.getStringExtra("medicineId");
        String medicineName = intent.getStringExtra("medicineName");

        switch (action) {
            case ACTION_TAKEN:
                updateStatus(context, patientId, medicineId, "TAKEN");
                cancelNotification(context, medicineId);
                break;

            case ACTION_SKIP:
                updateStatus(context, patientId, medicineId, "SKIP");
                cancelNotification(context, medicineId);
                break;

            case ACTION_SNOOZE:
                updateStatus(context, patientId, medicineId, "SNOOZE");
                MedicineReminderScheduler.snoozeReminder(
                        context, patientId, medicineId, medicineName);

                cancelNotification(context, medicineId);
                Toast.makeText(context,
                        "Snoozed for 10 minutes",
                        Toast.LENGTH_SHORT).show();
                break;
        }
    }

    private void updateStatus(Context context, String patientId, String medicineId, String status) {
        RetrofitClient.getMedicineService()
                .updateMedicineStatus(patientId, medicineId, status)
                .enqueue(new Callback<Medicine>() {
                    @Override
                    public void onResponse(Call<Medicine> call, Response<Medicine> response) {
                        if (response.isSuccessful()) {
                            Toast.makeText(context, "Marked " + status, Toast.LENGTH_SHORT).show();
                            // Backend khud hi caregiver ko alert bhej dega yahan se
                        }
                    }
                    @Override
                    public void onFailure(Call<Medicine> call, Throwable t) {
                        Toast.makeText(context, "Update Failed", Toast.LENGTH_SHORT).show();
                    }
                });
    }


    private void cancelNotification(Context context, String medicineId) {
        NotificationManager manager =
                (NotificationManager) context.getSystemService(Context.NOTIFICATION_SERVICE);

        if (manager != null && medicineId != null) {
            manager.cancel(medicineId.hashCode());
        }
    }
}