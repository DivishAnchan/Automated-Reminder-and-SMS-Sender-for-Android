package com.tasks.medicine.study.reminderapp;

public class Reminder {
    private int reminderId;
    private String reminderTitle;
    private String reminderDOF;   // display date  e.g. "01/07/2026"
    private String reminderTOF;   // display time  e.g. "09:30"
    private long reminderTIM;     // epoch millis
    private String reminderPhone; // optional phone number for SMS
    private String reminderMessage; // optional SMS message body

    public Reminder(int reminderId, String reminderTitle, String reminderDOF,
                    String reminderTOF, long reminderTIM,
                    String reminderPhone, String reminderMessage) {
        this.reminderId = reminderId;
        this.reminderTitle = reminderTitle;
        this.reminderDOF = reminderDOF;
        this.reminderTOF = reminderTOF;
        this.reminderTIM = reminderTIM;
        this.reminderPhone = reminderPhone == null ? "" : reminderPhone;
        this.reminderMessage = reminderMessage == null ? "" : reminderMessage;
    }

    public int getReminderId() { return reminderId; }
    public void setReminderId(int reminderId) { this.reminderId = reminderId; }

    public String getReminderTitle() { return reminderTitle; }
    public void setReminderTitle(String reminderTitle) { this.reminderTitle = reminderTitle; }

    public String getReminderDOF() { return reminderDOF; }
    public void setReminderDOF(String reminderDOF) { this.reminderDOF = reminderDOF; }

    public String getReminderTOF() { return reminderTOF; }
    public void setReminderTOF(String reminderTOF) { this.reminderTOF = reminderTOF; }

    public long getReminderTIM() { return reminderTIM; }
    public void setReminderTIM(long reminderTIM) { this.reminderTIM = reminderTIM; }

    public String getReminderPhone() { return reminderPhone; }
    public void setReminderPhone(String reminderPhone) { this.reminderPhone = reminderPhone == null ? "" : reminderPhone; }

    public String getReminderMessage() { return reminderMessage; }
    public void setReminderMessage(String reminderMessage) { this.reminderMessage = reminderMessage == null ? "" : reminderMessage; }

    /** Returns true if this reminder has an SMS scheduled */
    public boolean hasSms() {
        return reminderPhone != null && !reminderPhone.trim().isEmpty()
                && reminderMessage != null && !reminderMessage.trim().isEmpty();
    }
}
