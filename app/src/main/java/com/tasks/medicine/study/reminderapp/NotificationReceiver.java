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
            String rRTitle = extras.getString("lReminderTitle");

            if (rRTitle != null && rRTitle.length() > 0) {
                // Dispatch notification via WorkManager (replaces deprecated JobIntentService)
                Data inputData = new Data.Builder()
                        .putString(NotificationService.KEY_REMINDER_TITLE, rRTitle)
                        .build();

                OneTimeWorkRequest workRequest = new OneTimeWorkRequest.Builder(NotificationService.class)
                        .setInputData(inputData)
                        .build();

                WorkManager.getInstance(context).enqueue(workRequest);
            }
        }

        setNextReminderAlarm(context);
    }

    private int getNextReminderAPosition() {
        int nRAPosition = -1; // -1 means "no future reminder found"

        int i = 0;
        while (i >= 0 && i <= (reminderList.size() - 1)) {
            Reminder bReminder = reminderList.get(i);
            long nowTIM = getNowTIM();
            long bReminderTIM = bReminder.getReminderTIM();

            if (bReminderTIM > nowTIM) {
                nRAPosition = i;
                i = reminderList.size(); // break
            }

            ++i;
        }

        return nRAPosition;
    }

    public void setNextReminderAlarm(Context context) {
        remindersDatabaseAdapter = new ReminderDatabaseAdapter(context);
        remindersDatabaseAdapter.open();

        Runnable initializeReminderListRunnable = new Runnable() {
            @Override
            public void run() {
                reminderList = remindersDatabaseAdapter.fetchReminders();
            }
        };
        Thread initializeReminderListThread = new Thread(initializeReminderListRunnable);
        initializeReminderListThread.start();
        try {
            initializeReminderListThread.join();
        } catch (InterruptedException e) {
            e.printStackTrace();
        }

        if (reminderList == null || reminderList.size() == 0) {
            return;
        }

        int nRAPosition = getNextReminderAPosition();
        if (nRAPosition == -1) {
            // No future reminders — nothing to schedule
            return;
        }

        Reminder latestReminder = reminderList.get(nRAPosition);
        long nowTIM = getNowTIM();
        long lReminderTIM = latestReminder.getReminderTIM();

        if (lReminderTIM < nowTIM) {
            return; // reminder is in the past, skip
        }

        Intent rARIntent = new Intent(context, NotificationReceiver.class);
        rARIntent.putExtra("lReminderTitle", latestReminder.getReminderTitle());

        // FLAG_IMMUTABLE required on API 31+
        int pendingFlags = PendingIntent.FLAG_UPDATE_CURRENT;
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
            pendingFlags |= PendingIntent.FLAG_IMMUTABLE;
        }
        PendingIntent rARPIntent = PendingIntent.getBroadcast(context, 100, rARIntent, pendingFlags);
        AlarmManager rAAlarmManager = (AlarmManager) context.getSystemService(Context.ALARM_SERVICE);

        if (rAAlarmManager == null) return;

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
            rAAlarmManager.setExactAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, lReminderTIM, rARPIntent);
        } else if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.KITKAT) {
            rAAlarmManager.setExact(AlarmManager.RTC_WAKEUP, lReminderTIM, rARPIntent);
        } else {
            rAAlarmManager.set(AlarmManager.RTC_WAKEUP, lReminderTIM, rARPIntent);
        }
    }

    protected long getNowTIM() {
        return new Date().getTime();
    }
}
