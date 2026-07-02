package com.tasks.medicine.study.reminderapp;

import android.app.AlarmManager;
import android.app.PendingIntent;
import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.os.Build;
import android.os.Bundle;

import androidx.work.Data;
import androidx.work.OneTimeWorkRequest;
import androidx.work.WorkManager;

import java.util.ArrayList;
import java.util.Date;
import java.util.List;

public class NotificationReceiver extends BroadcastReceiver {

    private ReminderDatabaseAdapter remindersDatabaseAdapter;
    private List<Reminder> reminderList = new ArrayList<>();

    @Override
    public void onReceive(Context context, Intent intent) {
        Bundle extras = intent.getExtras();

        if (extras != null) {
            String title   = extras.getString("lReminderTitle", "");
            String phone   = extras.getString("lReminderPhone", "");
            String message = extras.getString("lReminderMessage", "");

            if (!title.isEmpty()) {
                Data inputData = new Data.Builder()
                        .putString(NotificationService.KEY_REMINDER_TITLE,   title)
                        .putString(NotificationService.KEY_REMINDER_PHONE,   phone)
                        .putString(NotificationService.KEY_REMINDER_MESSAGE, message)
                        .build();

                OneTimeWorkRequest workRequest = new OneTimeWorkRequest.Builder(NotificationService.class)
                        .setInputData(inputData)
                        .build();

                WorkManager.getInstance(context).enqueue(workRequest);
            }
        }

        setNextReminderAlarm(context);
    }

    /** Returns index of the next future reminder, or -1 if none. */
    private int getNextReminderAPosition() {
        long nowTIM = getNowTIM();
        for (int i = 0; i < reminderList.size(); i++) {
            if (reminderList.get(i).getReminderTIM() > nowTIM) return i;
        }
        return -1;
    }

    public void setNextReminderAlarm(Context context) {
        remindersDatabaseAdapter = new ReminderDatabaseAdapter(context);
        remindersDatabaseAdapter.open();

        Thread t = new Thread(() -> reminderList = remindersDatabaseAdapter.fetchReminders());
        t.start();
        try { t.join(); } catch (InterruptedException e) { e.printStackTrace(); }

        if (reminderList == null || reminderList.isEmpty()) return;

        int pos = getNextReminderAPosition();
        if (pos == -1) return;

        Reminder next = reminderList.get(pos);
        long lReminderTIM = next.getReminderTIM();
        if (lReminderTIM < getNowTIM()) return;

        Intent alarmIntent = new Intent(context, NotificationReceiver.class);
        alarmIntent.putExtra("lReminderTitle",   next.getReminderTitle());
        alarmIntent.putExtra("lReminderPhone",   next.getReminderPhone());
        alarmIntent.putExtra("lReminderMessage", next.getReminderMessage());

        int pendingFlags = PendingIntent.FLAG_UPDATE_CURRENT;
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) pendingFlags |= PendingIntent.FLAG_IMMUTABLE;

        PendingIntent pi = PendingIntent.getBroadcast(context, 100, alarmIntent, pendingFlags);
        AlarmManager am = (AlarmManager) context.getSystemService(Context.ALARM_SERVICE);
        if (am == null) return;

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
            am.setExactAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, lReminderTIM, pi);
        } else if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.KITKAT) {
            am.setExact(AlarmManager.RTC_WAKEUP, lReminderTIM, pi);
        } else {
            am.set(AlarmManager.RTC_WAKEUP, lReminderTIM, pi);
        }
    }

    protected long getNowTIM() { return new Date().getTime(); }
}
