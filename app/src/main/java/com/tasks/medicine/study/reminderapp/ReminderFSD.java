package com.tasks.medicine.study.reminderapp;

import android.app.DatePickerDialog;
import android.app.Dialog;
import android.app.TimePickerDialog;
import android.content.Context;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.view.Window;
import android.view.inputmethod.InputMethodManager;
import android.widget.Button;
import android.widget.DatePicker;
import android.widget.ImageButton;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.TimePicker;

import androidx.annotation.NonNull;
import androidx.fragment.app.DialogFragment;

import com.google.android.material.textfield.TextInputEditText;
import com.google.android.material.textfield.TextInputLayout;

import java.text.DateFormat;
import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.Date;
import java.util.Locale;

public class ReminderFSD extends DialogFragment
        implements DatePickerDialog.OnDateSetListener, TimePickerDialog.OnTimeSetListener {

    // Views
    protected LinearLayout nRDL, nRTL;
    protected TextView nRDateTvw, nRTimeTvw;
    protected TextInputEditText nRTitleTIEditT;
    protected TextInputLayout nRTitleTILayout;
    protected TextInputEditText nRPhoneTIEditT;
    protected TextInputLayout nRPhoneTILayout;
    protected TextInputEditText nRMessageTIEditT;
    protected TextInputLayout nRMessageTILayout;
    protected ImageButton actionBarCloseButton;
    protected TextView titleTvw;

    // State
    private int setDay, setMonth, setYear, setHour, setMinute;
    protected Calendar setCalendar;
    protected DatePickerDialog nRDatePDialog;
    protected TimePickerDialog nRTimePDialog;
    protected ReminderInterface reminderInterface;

    // Arguments
    protected int reminderId;
    protected String reminderTitle;
    protected String reminderDOF;
    protected String reminderTOF;
    protected long reminderTIM;
    protected int reminderPosition;
    protected boolean isEditMode;
    protected String reminderPhone;
    protected String reminderMessage;

    // ── Factory ──────────────────────────────────────────────────────────────

    protected static ReminderFSD newInstance(int reminderId, String reminderTitle,
            String reminderDOF, String reminderTOF, long reminderTIM,
            int reminderPosition, boolean isEditMode,
            String phone, String message) {

        ReminderFSD f = new ReminderFSD();
        Bundle args = new Bundle();
        args.putInt("reminderId", reminderId);
        args.putString("reminderTitle", reminderTitle != null ? reminderTitle : "");
        args.putString("reminderDOF",   reminderDOF   != null ? reminderDOF   : "");
        args.putString("reminderTOF",   reminderTOF   != null ? reminderTOF   : "");
        args.putLong("reminderTIM",      reminderTIM);
        args.putInt("reminderPosition",  reminderPosition);
        args.putBoolean("isEditMode",    isEditMode);
        args.putString("phone",   phone   != null ? phone   : "");
        args.putString("message", message != null ? message : "");
        f.setArguments(args);
        return f;
    }

    // ── Lifecycle ────────────────────────────────────────────────────────────

    @Override
    public void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        Bundle a = getArguments();
        if (a == null) return;
        reminderId       = a.getInt("reminderId");
        reminderTitle    = a.getString("reminderTitle", "");
        reminderDOF      = a.getString("reminderDOF",   "");
        reminderTOF      = a.getString("reminderTOF",   "");
        reminderTIM      = a.getLong("reminderTIM");
        reminderPosition = a.getInt("reminderPosition");
        isEditMode       = a.getBoolean("isEditMode");
        reminderPhone    = a.getString("phone",   "");
        reminderMessage  = a.getString("message", "");
    }

    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {
        final View root = inflater.inflate(R.layout.fragment_rfsd, container, false);

        // Toolbar close button
        actionBarCloseButton = root.findViewById(R.id.action_bar_close_button);
        actionBarCloseButton.setOnClickListener(v -> {
            hideKeyboard(root);
            dismiss();
        });

        titleTvw = root.findViewById(R.id.action_bar_title_tvw);
        titleTvw.setText(isEditMode ? "Edit Reminder" : "New Reminder");

        // Reminder detail inputs
        nRTitleTILayout  = root.findViewById(R.id.nr_title_til);
        nRTitleTIEditT   = root.findViewById(R.id.nr_title_tiet);

        // SMS inputs
        nRPhoneTILayout   = root.findViewById(R.id.nr_phone_til);
        nRPhoneTIEditT    = root.findViewById(R.id.nr_phone_tiet);
        nRMessageTILayout = root.findViewById(R.id.nr_message_til);
        nRMessageTIEditT  = root.findViewById(R.id.nr_message_tiet);

        // Date / Time picker rows
        nRDL      = root.findViewById(R.id.new_reminder_date_layout);
        nRDateTvw = root.findViewById(R.id.nrdl_date_value_tvw);
        nRTL      = root.findViewById(R.id.new_reminder_time_layout);
        nRTimeTvw = root.findViewById(R.id.nrtl_time_value_tvw);

        reminderInterface = (ReminderInterface) getActivity();

        // Show current time as default
        String nowDTS = getDTS(getNowTIM());
        nRDateTvw.setText(nowDTS.substring(7, 17));
        nRTimeTvw.setText(nowDTS.substring(0, 5));

        setCalendar = Calendar.getInstance();
        initializeDateAndTimePickerDialogs();

        nRDL.setOnClickListener(v -> nRDatePDialog.show());
        nRTL.setOnClickListener(v -> nRTimePDialog.show());

        if (isEditMode) setEditMode();

        // Save button
        Button saveBtn = root.findViewById(R.id.action_bar_save_button);
        saveBtn.setOnClickListener(v -> {
            String title   = nRTitleTIEditT.getText() != null ? nRTitleTIEditT.getText().toString().trim() : "";
            String phone   = nRPhoneTIEditT.getText()   != null ? nRPhoneTIEditT.getText().toString().trim()   : "";
            String message = nRMessageTIEditT.getText() != null ? nRMessageTIEditT.getText().toString().trim() : "";

            boolean valid = true;

            if (title.isEmpty()) {
                nRTitleTILayout.setErrorEnabled(true);
                nRTitleTILayout.setError(getString(R.string.teit_error_text));
                valid = false;
            } else {
                nRTitleTILayout.setErrorEnabled(false);
            }

            if (!phone.isEmpty() && !isValidPhone(phone)) {
                nRPhoneTILayout.setErrorEnabled(true);
                nRPhoneTILayout.setError(getString(R.string.phone_error));
                valid = false;
            } else {
                nRPhoneTILayout.setErrorEnabled(false);
            }

            if (!valid) return;

            long nReminderTIM = setCalendar.getTimeInMillis();
            String nReminderDTS = getDTS(nReminderTIM);

            if (!isEditMode) {
                reminderInterface.addReminder(title, nReminderDTS, nReminderTIM, phone, message);
            } else {
                reminderInterface.updateReminder(title, nReminderDTS, nReminderTIM,
                        reminderId, reminderPosition, phone, message);
            }
            hideKeyboard(root);
            dismiss();
        });

        // Clear title error as user types
        nRTitleTIEditT.addTextChangedListener(new TextWatcher() {
            public void beforeTextChanged(CharSequence s, int st, int c, int a2) {}
            public void onTextChanged(CharSequence s, int st, int b, int c) {
                if (s.toString().trim().length() > 0) nRTitleTILayout.setErrorEnabled(false);
            }
            public void afterTextChanged(Editable e) {}
        });

        if (reminderInterface != null) reminderInterface.hideActionBar();
        return root;
    }

    // ── Helpers ──────────────────────────────────────────────────────────────

    private boolean isValidPhone(String phone) {
        return phone.matches("^\\+?[0-9]{7,15}$");
    }

    private void setEditMode() {
        nRTitleTIEditT.setText(reminderTitle);
        nRDateTvw.setText(reminderDOF);
        nRTimeTvw.setText(reminderTOF);
        if (!reminderPhone.isEmpty())   nRPhoneTIEditT.setText(reminderPhone);
        if (!reminderMessage.isEmpty()) nRMessageTIEditT.setText(reminderMessage);
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        if (reminderInterface != null) reminderInterface.showActionBar();
    }

    @NonNull
    @Override
    public Dialog onCreateDialog(Bundle savedInstanceState) {
        Dialog d = super.onCreateDialog(savedInstanceState);
        d.requestWindowFeature(Window.FEATURE_NO_TITLE);
        return d;
    }

    private long getNowTIM() { return new Date().getTime(); }

    private String getDTS(long millis) {
        DateFormat df = new SimpleDateFormat("HH:mm  dd/MM/yyyy", Locale.getDefault());
        return df.format(new Date(millis));
    }

    private void initializeDateAndTimePickerDialogs() {
        setCalendar.setTimeInMillis(isEditMode ? reminderTIM : getNowTIM());

        setYear   = setCalendar.get(Calendar.YEAR);
        setMonth  = setCalendar.get(Calendar.MONTH);
        setDay    = setCalendar.get(Calendar.DAY_OF_MONTH);
        setHour   = setCalendar.get(Calendar.HOUR_OF_DAY);
        setMinute = setCalendar.get(Calendar.MINUTE);

        nRDatePDialog = new DatePickerDialog(getContext(), this, setYear, setMonth, setDay);
        nRTimePDialog = new TimePickerDialog(getContext(), this, setHour, setMinute, true);
        nRDatePDialog.setCanceledOnTouchOutside(true);
        nRTimePDialog.setCanceledOnTouchOutside(true);
        nRDatePDialog.setTitle("Set Reminder Date");
        nRTimePDialog.setTitle("Set Reminder Time");
    }

    private void hideKeyboard(View view) {
        InputMethodManager imm = (InputMethodManager)
                requireActivity().getSystemService(Context.INPUT_METHOD_SERVICE);
        imm.hideSoftInputFromWindow(view.getWindowToken(), 0);
    }

    private void updateDateDisplay() {
        setCalendar.set(setYear, setMonth, setDay, setHour, setMinute);
        nRDateTvw.setText(getDTS(setCalendar.getTimeInMillis()).substring(7, 17));
    }

    private void updateTimeDisplay() {
        setCalendar.set(setYear, setMonth, setDay, setHour, setMinute);
        nRTimeTvw.setText(getDTS(setCalendar.getTimeInMillis()).substring(0, 5));
    }

    @Override
    public void onDateSet(DatePicker dp, int y, int m, int d) {
        setYear = y; setMonth = m; setDay = d;
        updateDateDisplay();
    }

    @Override
    public void onTimeSet(TimePicker tp, int h, int min) {
        setHour = h; setMinute = min;
        updateTimeDisplay();
    }
}
