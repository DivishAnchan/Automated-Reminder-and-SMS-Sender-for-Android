# Reminder Feature

This application allows users to create reminders that trigger at a specific date and time. When a reminder is due, the app:

1. Displays a notification on the device.
2. Automatically sends an SMS to the stored phone number using the device's SIM card.

## How It Works

1. The user creates a reminder by entering:

   * Title
   * Date and Time
   * Phone Number
   * Message

2. The reminder information is saved locally in an SQLite database.

3. The app uses `AlarmManager` to schedule an exact alarm for the selected time.

4. When the alarm fires:

   * `NotificationReceiver` receives the broadcast.
   * `WorkManager` starts `NotificationService`.
   * `NotificationService`:

     * Shows a notification.
     * Sends the SMS using `SmsManager`.

## Reminder Flow

```text
User creates reminder
        ↓
SQLite Database stores reminder
        ↓
AlarmManager schedules exact alarm
        ↓
Alarm triggers at scheduled time
        ↓
NotificationReceiver receives broadcast
        ↓
WorkManager starts NotificationService
        ↓
Notification displayed + SMS sent
```

## Features

* Create, edit, and delete reminders.
* Exact alarm scheduling even in battery-saving mode.
* Automatic SMS sending without internet.
* Local storage using SQLite.
* Reminders persist after device restart.
* Fully offline application.

## APK Installation

Install the generated APK using ADB:

```bash
"C:\Users\hp\AppData\Local\Android\Sdk\platform-tools\adb.exe" install "C:\Users\hp\Documents\Reminder_App_With_Notification-master\app\build\outputs\apk\debug\app-debug.apk"
```

If the app is already installed, use:

```bash
adb install -r "C:\Users\hp\Documents\Reminder_App_With_Notification-master\app\build\outputs\apk\debug\app-debug.apk"
```
