package com.tasks.medicine.study.reminderapp;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.SQLException;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;

import java.text.DateFormat;
import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.Date;
import java.util.List;
import java.util.Locale;

public class ReminderDatabaseAdapter {

    private DatabaseHelper remindersDatabaseHelper;
    private static final String DATABASE_NAME  = "dba_reminders";
    private static final int    DATABASE_VERSION = 2; // bumped for new columns
    private final Context mCtx;
    private SQLiteDatabase remindersDatabase;

    private static final String TABLE_REMINDER   = "tbl_rmd";
    private static final String COL_REMINDER_ID      = "rmd_id";
    private static final String COL_REMINDER_TITLE   = "rmd_ttl";
    private static final String COL_REMINDER_DTS     = "rmd_dts";
    private static final String COL_REMINDER_PHONE   = "rmd_phone";
    private static final String COL_REMINDER_MESSAGE = "rmd_message";

    private static final int INDEX_REMINDER_ID      = 0;
    private static final int INDEX_REMINDER_TITLE   = 1;
    private static final int INDEX_REMINDER_DTS     = 2;
    private static final int INDEX_REMINDER_PHONE   = 3;
    private static final int INDEX_REMINDER_MESSAGE = 4;

    private static final String CREATE_TABLE_REMINDER =
            "CREATE TABLE if not exists " + TABLE_REMINDER + " ( " +
                    COL_REMINDER_ID      + " INTEGER PRIMARY KEY autoincrement, " +
                    COL_REMINDER_TITLE   + " TEXT, " +
                    COL_REMINDER_DTS     + " TEXT, " +
                    COL_REMINDER_PHONE   + " TEXT DEFAULT '', " +
                    COL_REMINDER_MESSAGE + " TEXT DEFAULT '' );";

    protected ReminderDatabaseAdapter(Context mCtx) {
        this.mCtx = mCtx;
    }

    protected void open() throws SQLException {
        remindersDatabaseHelper = new DatabaseHelper(mCtx);
        remindersDatabase = remindersDatabaseHelper.getWritableDatabase();
    }

    protected void updateReminder(int reminderId, String nTitle, String nDTS,
                                  String nPhone, String nMessage) {
        ContentValues values = new ContentValues();
        values.put(COL_REMINDER_TITLE,   nTitle);
        values.put(COL_REMINDER_DTS,     nDTS);
        values.put(COL_REMINDER_PHONE,   nPhone   == null ? "" : nPhone);
        values.put(COL_REMINDER_MESSAGE, nMessage == null ? "" : nMessage);
        remindersDatabase.update(TABLE_REMINDER, values,
                COL_REMINDER_ID + "=?", new String[]{String.valueOf(reminderId)});
    }

    protected void deleteReminder(int reminderId) {
        remindersDatabase.delete(TABLE_REMINDER,
                COL_REMINDER_ID + "=?", new String[]{String.valueOf(reminderId)});
    }

    protected int createReminder(String title, String dts, String phone, String message) {
        ContentValues values = new ContentValues();
        values.put(COL_REMINDER_TITLE,   title);
        values.put(COL_REMINDER_DTS,     dts);
        values.put(COL_REMINDER_PHONE,   phone   == null ? "" : phone);
        values.put(COL_REMINDER_MESSAGE, message == null ? "" : message);
        long newId = remindersDatabase.insert(TABLE_REMINDER, null, values);
        return (int) newId;
    }

    protected List<Reminder> fetchReminders() {
        List<Reminder> list = new ArrayList<>();

        Cursor cursor = remindersDatabase.query(
                TABLE_REMINDER,
                new String[]{COL_REMINDER_ID, COL_REMINDER_TITLE, COL_REMINDER_DTS,
                              COL_REMINDER_PHONE, COL_REMINDER_MESSAGE},
                null, null, null, null, COL_REMINDER_ID + " DESC", null);

        if (cursor != null) {
            while (cursor.moveToNext()) {
                int    id      = cursor.getInt(INDEX_REMINDER_ID);
                String title   = cursor.getString(INDEX_REMINDER_TITLE);
                String dts     = cursor.getString(INDEX_REMINDER_DTS);
                String phone   = cursor.getString(INDEX_REMINDER_PHONE);
                String message = cursor.getString(INDEX_REMINDER_MESSAGE);

                String dof = dts.substring(7, 17);
                String tof = dts.substring(0, 5);
                long   tim = getReminderTIMFromDTS(dts);

                list.add(new Reminder(id, title, dof, tof, tim,
                        phone == null ? "" : phone,
                        message == null ? "" : message));
            }
            cursor.close();
        }

        if (!list.isEmpty()) {
            Collections.sort(list, new ReminderComparator());
        }
        return list;
    }

    protected long getReminderTIMFromDTS(String dts) {
        DateFormat df = new SimpleDateFormat("HH:mm  dd/MM/yyyy", Locale.getDefault());
        Date date = null;
        try {
            date = df.parse(dts);
        } catch (ParseException e) {
            e.printStackTrace();
        }
        return date != null ? date.getTime() : 0;
    }

    // ── SQLiteOpenHelper ──────────────────────────────────────────────────────

    private static class DatabaseHelper extends SQLiteOpenHelper {
        DatabaseHelper(Context context) {
            super(context, DATABASE_NAME, null, DATABASE_VERSION);
        }

        @Override
        public void onCreate(SQLiteDatabase db) {
            db.execSQL(CREATE_TABLE_REMINDER);
        }

        @Override
        public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {
            // v1 → v2: add phone and message columns (non-destructive migration)
            if (oldVersion < 2) {
                db.execSQL("ALTER TABLE " + TABLE_REMINDER +
                        " ADD COLUMN " + COL_REMINDER_PHONE + " TEXT DEFAULT ''");
                db.execSQL("ALTER TABLE " + TABLE_REMINDER +
                        " ADD COLUMN " + COL_REMINDER_MESSAGE + " TEXT DEFAULT ''");
            }
        }
    }

    // ── Comparator ────────────────────────────────────────────────────────────

    protected static class ReminderComparator implements Comparator<Reminder> {
        public int compare(Reminder a, Reminder b) {
            return Long.compare(a.getReminderTIM(), b.getReminderTIM());
        }
    }
}
