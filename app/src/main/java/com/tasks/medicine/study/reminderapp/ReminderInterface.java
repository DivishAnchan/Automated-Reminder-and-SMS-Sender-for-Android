package com.tasks.medicine.study.reminderapp;

public interface ReminderInterface {
    void hideActionBar();
    void showActionBar();
    void addReminder(String reminderTitle, String reminderDTS, long reminderTIM,
                     String phone, String message);
    void updateReminder(String reminderTitle, String reminderDTS, long reminderTIM,
                        int reminderId, int reminderPosition,
                        String phone, String message);
}
