package com.tasks.medicine.study.reminderapp;

import android.app.Notification;
import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.app.PendingIntent;
import android.content.Context;
import android.content.Intent;
import android.graphics.Color;
import android.os.Build;
import android.telephony.SmsManager;
import android.util.Log;

import androidx.annotation.NonNull;
import androidx.core.app.NotificationCompat;
import androidx.work.Worker;
import androidx.work.WorkerParameters;

/**
 * WorkManager Worker:
 *  1. Fires a local notification for the reminder.
 *  2. If a phone number and message were stored, sends an SMS automatically.
 */
public class NotificationService extends Worker {

    public static final String KEY_REMINDER_TITLE   = "rRTitle";
    public static final String KEY_REMINDER_PHONE   = "rRPhone";
    public static final String KEY_REMINDER_MESSAGE = "rRMessage";

    private static final String CHANNEL_ID = "ra_c_id";
    private static int notificationId = 1;

    public NotificationService(@NonNull Context context, @NonNull WorkerParameters params) {
        super(context, params);
    }

    @NonNull
    @Override
    public Result doWork() {
        String title   = getInputData().getString(KEY_REMINDER_TITLE);
        String phone   = getInputData().getString(KEY_REMINDER_PHONE);
        String message = getInputData().getString(KEY_REMINDER_MESSAGE);

        if (title == null || title.isEmpty()) return Result.failure();

        showNotification(title, message);
        sendSmsIfNeeded(phone, message);

        return Result.success();
    }

    // ── Local Notification ────────────────────────────────────────────────────

    private void showNotification(String title, String smsMessage) {
        Context ctx = getApplicationContext();
        NotificationManager nm =
                (NotificationManager) ctx.getSystemService(Context.NOTIFICATION_SERVICE);

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            NotificationChannel ch = new NotificationChannel(
                    CHANNEL_ID,
                    ctx.getString(R.string.channel_name),
                    NotificationManager.IMPORTANCE_HIGH);
            ch.setDescription(ctx.getString(R.string.channel_description));
            ch.enableLights(true);
            ch.setLightColor(Color.rgb(108, 99, 255));
            ch.setVibrationPattern(new long[]{0, 500, 200, 500});
            ch.enableVibration(true);
            nm.createNotificationChannel(ch);
        }

        int flags = PendingIntent.FLAG_UPDATE_CURRENT;
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) flags |= PendingIntent.FLAG_IMMUTABLE;

        Intent openIntent = new Intent(ctx, RemindersActivity.class);
        openIntent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
        PendingIntent pi = PendingIntent.getActivity(ctx, notificationId, openIntent, flags);

        // Build notification body — include SMS note if scheduled
        String body = (smsMessage != null && !smsMessage.isEmpty())
                ? "📱 SMS sent: " + smsMessage
                : ctx.getString(R.string.notification_ctitle);

        NotificationCompat.Builder builder = new NotificationCompat.Builder(ctx, CHANNEL_ID)
                .setAutoCancel(true)
                .setDefaults(Notification.DEFAULT_ALL)
                .setWhen(System.currentTimeMillis())
                .setSmallIcon(R.drawable.ic_notification)
                .setPriority(NotificationCompat.PRIORITY_HIGH)
                .setContentTitle(title)
                .setContentText(body)
                .setStyle(new NotificationCompat.BigTextStyle().bigText(body))
                .setContentIntent(pi);

        nm.notify(notificationId++, builder.build());
    }

    // ── SMS Sending ───────────────────────────────────────────────────────────

    private void sendSmsIfNeeded(String phone, String message) {
        if (phone == null || phone.trim().isEmpty()) return;
        if (message == null || message.trim().isEmpty()) return;

        try {
            SmsManager smsManager = SmsManager.getDefault();
            // Split long messages automatically
            if (message.length() <= 160) {
                smsManager.sendTextMessage(phone.trim(), null, message.trim(), null, null);
            } else {
                smsManager.sendMultipartTextMessage(phone.trim(), null,
                        smsManager.divideMessage(message.trim()), null, null);
            }
            Log.d("NotificationService", "SMS sent to " + phone);
        } catch (Exception e) {
            Log.e("NotificationService", "SMS failed: " + e.getMessage());
        }
    }
}
