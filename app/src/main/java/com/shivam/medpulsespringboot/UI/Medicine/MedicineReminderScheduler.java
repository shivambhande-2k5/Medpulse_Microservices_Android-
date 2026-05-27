package com.shivam.medpulsespringboot.UI.Medicine;

import android.app.AlarmManager;
import android.app.PendingIntent;
import android.content.Context;
import android.content.Intent;
import android.os.Build;

import com.shivam.medpulsespringboot.Models.Medicine;

import java.util.Calendar;

public class MedicineReminderScheduler {

    public static void scheduleReminder(Context context, Medicine medicine) {
        if (medicine == null || medicine.getMedicineId() == null) {
            return;
        }

        Calendar calendar = getReminderCalendar(medicine.getReminderTime());

        Intent intent = new Intent(context, MedicineReminderReceiver.class);
        intent.putExtra("patientId", medicine.getPatientId());
        intent.putExtra("medicineId", medicine.getMedicineId());
        intent.putExtra("medicineName", medicine.getName());

        int requestCode = medicine.getMedicineId().hashCode();

        PendingIntent pendingIntent = PendingIntent.getBroadcast(
                context,
                requestCode,
                intent,
                PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE
        );

        AlarmManager alarmManager = (AlarmManager) context.getSystemService(Context.ALARM_SERVICE);

        if (alarmManager != null) {
            setAlarm(alarmManager, pendingIntent, calendar.getTimeInMillis());
        }
    }

    public static void snoozeReminder(Context context, String patientId, String medicineId, String medicineName) {
        if (medicineId == null) {
            return;
        }

        Intent intent = new Intent(context, MedicineReminderReceiver.class);
        intent.putExtra("patientId", patientId);
        intent.putExtra("medicineId", medicineId);
        intent.putExtra("medicineName", medicineName);

        PendingIntent pendingIntent = PendingIntent.getBroadcast(
                context,
                medicineId.hashCode(),
                intent,
                PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE
        );

        AlarmManager alarmManager = (AlarmManager) context.getSystemService(Context.ALARM_SERVICE);

        if (alarmManager != null) {
            setAlarm(alarmManager, pendingIntent, System.currentTimeMillis() + 10 * 60 * 1000);
        }
    }

    private static void setAlarm(AlarmManager alarmManager, PendingIntent pendingIntent, long triggerTime) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            if (alarmManager.canScheduleExactAlarms()) {
                alarmManager.setExactAndAllowWhileIdle(
                        AlarmManager.RTC_WAKEUP,
                        triggerTime,
                        pendingIntent
                );
            } else {
                alarmManager.set(
                        AlarmManager.RTC_WAKEUP,
                        triggerTime,
                        pendingIntent
                );
            }
        } else {
            alarmManager.setExactAndAllowWhileIdle(
                    AlarmManager.RTC_WAKEUP,
                    triggerTime,
                    pendingIntent
            );
        }
    }

    private static Calendar getReminderCalendar(String reminderTime) {
        Calendar calendar = Calendar.getInstance();

        int hour = 8;
        int minute = 0;

        try {
            if (reminderTime != null && (reminderTime.contains("AM") || reminderTime.contains("PM"))) {
                String[] parts = reminderTime.split(" ");
                String[] hm = parts[0].split(":");

                hour = Integer.parseInt(hm[0]);
                minute = Integer.parseInt(hm[1]);

                if (parts[1].equalsIgnoreCase("PM") && hour != 12) {
                    hour += 12;
                }

                if (parts[1].equalsIgnoreCase("AM") && hour == 12) {
                    hour = 0;
                }
            } else if (reminderTime != null) {
                String[] hm = reminderTime.split(":");
                hour = Integer.parseInt(hm[0]);
                minute = Integer.parseInt(hm[1]);
            }
        } catch (Exception ignored) {
        }

        calendar.set(Calendar.HOUR_OF_DAY, hour);
        calendar.set(Calendar.MINUTE, minute);
        calendar.set(Calendar.SECOND, 0);
        calendar.set(Calendar.MILLISECOND, 0);

        if (calendar.getTimeInMillis() <= System.currentTimeMillis()) {
            calendar.add(Calendar.DAY_OF_MONTH, 1);
        }

        return calendar;
    }
}