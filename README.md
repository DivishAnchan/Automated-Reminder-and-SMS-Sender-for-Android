# Reminder App With Notification

A simple Android application that allows users to create reminders and receive notifications at the specified time. The app helps users keep track of important tasks, meetings, and events through timely reminders.

## Features

* Create and save reminders
* Set date and time for reminders
* Receive notifications when a reminder is due
* Simple and user-friendly interface
* Lightweight and easy to use

## Technologies Used

* Java
* Android SDK
* Android Studio
* AlarmManager
* NotificationManager
* BroadcastReceiver
* SQLite/SharedPreferences (if used)

## Project Structure

```text
app/
├── src/
│   ├── main/
│   │   ├── java/
│   │   ├── res/
│   │   └── AndroidManifest.xml
├── build.gradle
```

## Installation

### Clone the repository

```bash
git clone https://github.com/your-username/Reminder_App_With_Notification.git
```

### Open the project

1. Open Android Studio.
2. Select **Open an Existing Project**.
3. Choose the project folder.
4. Wait for Gradle synchronization to complete.

### Build the APK

```bash
./gradlew assembleDebug
```

### Install on an Android device

Enable USB debugging and run:

```bash
adb install -r app/build/outputs/apk/debug/app-debug.apk
```

## How It Works

1. The user creates a reminder.
2. The application schedules an alarm using `AlarmManager`.
3. At the specified time, a `BroadcastReceiver` is triggered.
4. A notification is displayed to the user.

## Requirements

* Android Studio
* Android SDK
* Android device or emulator
* Java Development Kit (JDK)

## Future Enhancements

* Edit and delete reminders
* Recurring reminders
* Custom notification sounds
* Dark mode support
* Cloud backup and synchronization
