package com.tasks.medicine.study.reminderapp;

import android.app.AlarmManager;
import android.app.AlertDialog;
import android.app.PendingIntent;
import android.content.ClipData;
import android.content.ClipboardManager;
import android.content.Context;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.os.Build;
import android.os.Bundle;
import android.view.Menu;
import android.view.MenuItem;
import android.view.View;
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.view.ActionMode;          // ← AndroidX ActionMode (not android.view)
import androidx.appcompat.widget.Toolbar;
import androidx.core.content.ContextCompat;
import androidx.fragment.app.FragmentTransaction;
import androidx.recyclerview.widget.DefaultItemAnimator;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.android.material.appbar.MaterialToolbar;
import com.google.android.material.floatingactionbutton.ExtendedFloatingActionButton;
import com.google.android.material.snackbar.Snackbar;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Date;
import java.util.List;

import static android.view.View.GONE;

public class RemindersActivity extends AppCompatActivity
        implements ActionMode.Callback, ReminderInterface {

    private List<Reminder> reminderList = new ArrayList<>();
    private RecyclerView reminderRecyclerView;
    private ReminderAdapter reminderLAdapter;
    private ReminderDatabaseAdapter remindersDatabaseAdapter;
    private ActionMode rAActionMode;
    private boolean rAIsMultiSelect = false;
    private List<Integer> rASelectedPositions = new ArrayList<>();
    private ExtendedFloatingActionButton rAActionButton;
    protected TextView rAESTitleTextView;
    protected TextView rAESContentTextView;
    protected LinearLayout rAESLinearLayout;
    View rARootLayout;

    // Runtime notification permission (API 33+)
    private final ActivityResultLauncher<String> notifPermLauncher =
            registerForActivityResult(new ActivityResultContracts.RequestPermission(), granted -> {});

    // Runtime SMS permission
    private final ActivityResultLauncher<String> smsPermLauncher =
            registerForActivityResult(new ActivityResultContracts.RequestPermission(), granted -> {});

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_reminders);

        MaterialToolbar toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);

        rARootLayout = findViewById(R.id.ch_root_layout);

        remindersDatabaseAdapter = new ReminderDatabaseAdapter(this);
        remindersDatabaseAdapter.open();

        initializeReminderList();

        reminderRecyclerView = findViewById(R.id.reminders_recycler_view);
        rAESTitleTextView    = findViewById(R.id.ra_empty_state_title_text_view);
        rAESContentTextView  = findViewById(R.id.ra_empty_state_text_view);
        rAESLinearLayout     = findViewById(R.id.ra_empty_state_linear_layout);

        reminderLAdapter = new ReminderAdapter(this, reminderList);
        reminderRecyclerView.setLayoutManager(new LinearLayoutManager(this));
        reminderRecyclerView.setItemAnimator(new DefaultItemAnimator());
        reminderRecyclerView.addOnItemTouchListener(
                new RecyclerTouchListener(this, reminderRecyclerView,
                        new RecyclerTouchListener.OnItemClickListener() {
                            @Override
                            public void onItemClick(View view, int position) {
                                if (rAIsMultiSelect) multiSelect(position);
                                else openEditDialog(position);
                            }

                            @Override
                            public void onItemLongClick(View view, int position) {
                                if (!rAIsMultiSelect) {
                                    rASelectedPositions = new ArrayList<>();
                                    rAIsMultiSelect = true;
                                    if (rAActionMode == null) {
                                        rAActionButton.hide();
                                        rAActionMode = startSupportActionMode(RemindersActivity.this);
                                    }
                                }
                                multiSelect(position);
                            }
                        }));
        reminderRecyclerView.setAdapter(reminderLAdapter);

        setNextReminderAlarm();
        setRAEmptyState();

        rAActionButton = findViewById(R.id.new_reminder_fab);
        rAActionButton.setOnClickListener(v -> openNewReminderDialog());

        requestPermissions();
    }

    // ── Permission requests ───────────────────────────────────────────────────

    private void requestPermissions() {
        if (ContextCompat.checkSelfPermission(this, android.Manifest.permission.SEND_SMS)
                != PackageManager.PERMISSION_GRANTED) {
            smsPermLauncher.launch(android.Manifest.permission.SEND_SMS);
        }
        if (Build.VERSION.SDK_INT >= 33) {
            if (ContextCompat.checkSelfPermission(this, "android.permission.POST_NOTIFICATIONS")
                    != PackageManager.PERMISSION_GRANTED) {
                notifPermLauncher.launch("android.permission.POST_NOTIFICATIONS");
            }
        }
    }

    // ── Navigation ────────────────────────────────────────────────────────────

    private void openNewReminderDialog() {
        ReminderFSD f = ReminderFSD.newInstance(0, "", "", "", 0, 0, false, "", "");
        getSupportFragmentManager().beginTransaction()
                .setTransition(FragmentTransaction.TRANSIT_FRAGMENT_OPEN)
                .add(android.R.id.content, f)
                .addToBackStack(null)
                .commit();
    }

    private void openEditDialog(int position) {
        Reminder r = reminderList.get(position);
        ReminderFSD f = ReminderFSD.newInstance(
                r.getReminderId(), r.getReminderTitle(),
                r.getReminderDOF(), r.getReminderTOF(),
                r.getReminderTIM(), position, true,
                r.getReminderPhone(), r.getReminderMessage());
        getSupportFragmentManager().beginTransaction()
                .setTransition(FragmentTransaction.TRANSIT_FRAGMENT_OPEN)
                .add(android.R.id.content, f)
                .addToBackStack(null)
                .commit();
    }

    // ── ReminderInterface ─────────────────────────────────────────────────────

    @Override
    public void addReminder(String title, String dts, long tim, String phone, String message) {
        final int[] newId = {0};
        Thread t = new Thread(() ->
                newId[0] = remindersDatabaseAdapter.createReminder(title, dts, phone, message));
        t.start();
        try { t.join(); } catch (InterruptedException e) { e.printStackTrace(); }

        String dof = dts.substring(7, 17);
        String tof = dts.substring(0, 5);
        Reminder newR = new Reminder(newId[0], title, dof, tof, tim, phone, message);
        addReminderToList(newR);
        setRAEmptyState();
        setNextReminderAlarm();
        Snackbar.make(rARootLayout, R.string.reminder_set_c, Snackbar.LENGTH_SHORT).show();
    }

    @Override
    public void updateReminder(String title, String dts, long tim,
                               int reminderId, int position,
                               String phone, String message) {
        Thread t = new Thread(() ->
                remindersDatabaseAdapter.updateReminder(reminderId, title, dts, phone, message));
        t.start();
        try { t.join(); } catch (InterruptedException e) { e.printStackTrace(); }

        String dof = dts.substring(7, 17);
        String tof = dts.substring(0, 5);
        Reminder r = reminderList.get(position);
        r.setReminderTitle(title);
        r.setReminderDOF(dof);
        r.setReminderTOF(tof);
        r.setReminderTIM(tim);
        r.setReminderPhone(phone);
        r.setReminderMessage(message);

        Collections.sort(reminderList, new ReminderDatabaseAdapter.ReminderComparator());
        reminderLAdapter.notifyDataSetChanged();
        setNextReminderAlarm();
        Snackbar.make(rARootLayout, "Reminder updated", Snackbar.LENGTH_SHORT).show();
    }

    @Override
    public void hideActionBar() {
        if (getSupportActionBar() != null) getSupportActionBar().hide();
    }

    @Override
    public void showActionBar() {
        if (getSupportActionBar() != null) getSupportActionBar().show();
    }

    // ── Alarm scheduling ─────────────────────────────────────────────────────

    private int getNextReminderAPosition() {
        long now = getNowTIM();
        for (int i = 0; i < reminderList.size(); i++) {
            if (reminderList.get(i).getReminderTIM() > now) return i;
        }
        return -1;
    }

    private void setNextReminderAlarm() {
        if (reminderList == null || reminderList.isEmpty()) return;
        int pos = getNextReminderAPosition();
        if (pos == -1) return;

        Reminder next = reminderList.get(pos);
        long lTIM = next.getReminderTIM();
        if (lTIM < getNowTIM()) return;

        Intent intent = new Intent(this, NotificationReceiver.class);
        intent.putExtra("lReminderTitle",   next.getReminderTitle());
        intent.putExtra("lReminderPhone",   next.getReminderPhone());
        intent.putExtra("lReminderMessage", next.getReminderMessage());

        int flags = PendingIntent.FLAG_UPDATE_CURRENT;
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) flags |= PendingIntent.FLAG_IMMUTABLE;

        PendingIntent pi = PendingIntent.getBroadcast(this, 100, intent, flags);
        AlarmManager am = (AlarmManager) getSystemService(Context.ALARM_SERVICE);
        if (am == null) return;

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
            am.setExactAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, lTIM, pi);
        } else if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.KITKAT) {
            am.setExact(AlarmManager.RTC_WAKEUP, lTIM, pi);
        } else {
            am.set(AlarmManager.RTC_WAKEUP, lTIM, pi);
        }
    }

    // ── List helpers ─────────────────────────────────────────────────────────

    private void initializeReminderList() {
        Thread t = new Thread(() -> reminderList = remindersDatabaseAdapter.fetchReminders());
        t.start();
        try { t.join(); } catch (InterruptedException e) { e.printStackTrace(); }
    }

    private void addReminderToList(Reminder r) {
        reminderList.add(r);
        Collections.sort(reminderList, new ReminderDatabaseAdapter.ReminderComparator());
        reminderLAdapter.notifyDataSetChanged();
        int pos = reminderList.indexOf(r);
        if (pos >= 0) reminderRecyclerView.scrollToPosition(pos);
    }

    private void deleteReminderListItem(int position) {
        reminderList.remove(position);
        reminderLAdapter.notifyItemRemoved(position);
        setNextReminderAlarm();
    }

    private void setRAEmptyState() {
        if (reminderList.isEmpty()) {
            reminderRecyclerView.setVisibility(GONE);
            rAESLinearLayout.setVisibility(View.VISIBLE);
            rAESTitleTextView.setText(R.string.ra_empty_state_title);
            rAESContentTextView.setText(R.string.ra_empty_state_text);
        } else {
            rAESLinearLayout.setVisibility(GONE);
            reminderRecyclerView.setVisibility(View.VISIBLE);
        }
    }

    private long getNowTIM() { return new Date().getTime(); }

    private void multiSelect(int position) {
        if (rAActionMode == null) return;
        int prev = rASelectedPositions.isEmpty() ? -1 : rASelectedPositions.get(0);
        rASelectedPositions.clear();
        rASelectedPositions.add(position);
        reminderLAdapter.setSelectedPositions(prev, rASelectedPositions);
    }

    // ── Options Menu ──────────────────────────────────────────────────────────

    @Override
    public boolean onCreateOptionsMenu(Menu menu) {
        getMenuInflater().inflate(R.menu.rem_activity_options_menu, menu);
        return true;
    }

    @Override
    public boolean onOptionsItemSelected(MenuItem item) {
        int id = item.getItemId();
        if (id == R.id.action_share) { shareApp(); return true; }
        if (id == R.id.action_help)  { openHelp();  return true; }
        return super.onOptionsItemSelected(item);
    }

    // ── ActionMode (Contextual Action Bar) ────────────────────────────────────

    @Override
    public boolean onCreateActionMode(ActionMode mode, Menu menu) {
        // Inflate menu ONCE here, not in onPrepareActionMode
        mode.getMenuInflater().inflate(R.menu.ra_action_view_menu, menu);
        return true;
    }

    @Override
    public boolean onPrepareActionMode(ActionMode mode, Menu menu) {
        return false; // Nothing to update
    }

    @Override
    public boolean onActionItemClicked(ActionMode mode, MenuItem item) {
        int id = item.getItemId();

        if (id == R.id.ra_action_copy) {
            if (!rASelectedPositions.isEmpty()) {
                String title = reminderList.get(rASelectedPositions.get(0)).getReminderTitle();
                ClipboardManager cb = (ClipboardManager) getSystemService(Context.CLIPBOARD_SERVICE);
                if (cb != null) cb.setPrimaryClip(ClipData.newPlainText("reminder_title", title));
            }
            rAActionMode.finish();
            Snackbar.make(rARootLayout, R.string.ra_copy_confirmation_text, Snackbar.LENGTH_SHORT).show();
            return true;

        } else if (id == R.id.ra_action_edit) {
            if (!rASelectedPositions.isEmpty()) openEditDialog(rASelectedPositions.get(0));
            rAActionMode.finish();
            return true;

        } else if (id == R.id.ra_action_delete) {
            new AlertDialog.Builder(this)
                    .setTitle(R.string.delete_reminder_dialog_title)
                    .setMessage(R.string.delete_reminder_dialog_message)
                    .setNegativeButton(R.string.del_reminder_dialog_negative_button,
                            (d, i) -> { d.dismiss(); rAActionMode.finish(); })
                    .setPositiveButton(R.string.delete_reminder_dialog_positive_button,
                            (d, i) -> {
                                if (!rASelectedPositions.isEmpty()) {
                                    int selPos = rASelectedPositions.get(0);
                                    final int rid = reminderList.get(selPos).getReminderId();
                                    Thread dt = new Thread(() ->
                                            remindersDatabaseAdapter.deleteReminder(rid));
                                    dt.start();
                                    try { dt.join(); } catch (InterruptedException ex) { ex.printStackTrace(); }
                                    deleteReminderListItem(selPos);
                                    setRAEmptyState();
                                }
                                d.dismiss();
                                rAActionMode.finish();
                            })
                    .create().show();
            return true;
        }
        return false;
    }

    @Override
    public void onDestroyActionMode(ActionMode mode) {
        rAActionButton.show();
        rAActionMode    = null;
        rAIsMultiSelect = false;
        int prev = rASelectedPositions.isEmpty() ? -1 : rASelectedPositions.get(0);
        rASelectedPositions = new ArrayList<>();
        reminderLAdapter.setSelectedPositions(prev, new ArrayList<>());
    }

    // ── Share / Help ──────────────────────────────────────────────────────────

    protected void shareApp() {
        Intent i = new Intent(Intent.ACTION_SEND);
        i.setType("text/plain");
        i.putExtra(Intent.EXTRA_TEXT,
                "Remindly — schedule reminders & auto-send SMS.\nGet it: "
                        + "https://play.google.com/store/apps/details?id=" + getPackageName());
        startActivity(Intent.createChooser(i, "Share via"));
    }

    protected void openHelp() {
        startActivity(new Intent(this, HelpActivity.class));
    }
}
