package com.shivam.medpulsespringboot.UI.Medicine;

import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.app.PendingIntent;
import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.os.Build;

import androidx.core.app.NotificationCompat;

import com.shivam.medpulsespringboot.R;

public class MedicineReminderReceiver extends BroadcastReceiver {

    private static final String CHANNEL_ID = "medicine_reminders";

    @Override
    public void onReceive(Context context, Intent intent) {
        String patientId = intent.getStringExtra("patientId");
        String medicineId = intent.getStringExtra("medicineId");
        String medicineName = intent.getStringExtra("medicineName");

        createChannel(context);

        PendingIntent takenIntent = actionIntent(context, MedicineActionReceiver.ACTION_TAKEN, patientId, medicineId, medicineName);
        PendingIntent skipIntent = actionIntent(context, MedicineActionReceiver.ACTION_SKIP, patientId, medicineId, medicineName);
        PendingIntent snoozeIntent = actionIntent(context, MedicineActionReceiver.ACTION_SNOOZE, patientId, medicineId, medicineName);

        NotificationCompat.Builder builder = new NotificationCompat.Builder(context, CHANNEL_ID)
                .setSmallIcon(R.drawable.ic_launcher_foreground)
                .setContentTitle("Medicine Reminder")
                .setContentText("Time to take " + medicineName)
                .setPriority(NotificationCompat.PRIORITY_HIGH)
                .setAutoCancel(true)
                .addAction(0, "Taken", takenIntent)
                .addAction(0, "Skip", skipIntent)
                .addAction(0, "Snooze", snoozeIntent);

        NotificationManager manager = (NotificationManager) context.getSystemService(Context.NOTIFICATION_SERVICE);
        if (manager != null) {
            manager.notify(medicineId.hashCode(), builder.build());
        }
    }

    private PendingIntent actionIntent(Context context, String action, String patientId, String medicineId, String medicineName) {
        Intent intent = new Intent(context, MedicineActionReceiver.class);
        intent.setAction(action);
        intent.putExtra("patientId", patientId);
        intent.putExtra("medicineId", medicineId);
        intent.putExtra("medicineName", medicineName);

        return PendingIntent.getBroadcast(
                context,
                (medicineId + action).hashCode(),
                intent,
                PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE
        );
    }

    private void createChannel(Context context) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            NotificationChannel channel = new NotificationChannel(
                    CHANNEL_ID,
                    "Medicine Reminders",
                    NotificationManager.IMPORTANCE_HIGH
            );

            NotificationManager manager = context.getSystemService(NotificationManager.class);
            if (manager != null) manager.createNotificationChannel(channel);
        }
    }
}