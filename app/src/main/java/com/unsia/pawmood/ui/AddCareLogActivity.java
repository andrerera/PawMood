package com.unsia.pawmood.ui;

import android.content.Intent;
import android.os.Bundle;
import android.util.Log;
import android.view.View;
import android.widget.ArrayAdapter;
import android.widget.CheckBox;
import android.widget.RadioButton;
import android.widget.RadioGroup;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.SwitchCompat;

import com.google.android.material.textfield.TextInputEditText;
import com.unsia.pawmood.R;
import com.unsia.pawmood.model.CareLog;
import com.unsia.pawmood.util.CareLogValidator;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.UUID;

/**
 * Form input perawatan & mood anabul (Sesi 5 Input Controls + Date/Time Picker + setResult).
 */
public class AddCareLogActivity extends AppCompatActivity {

    private static final String TAG = AddCareLogActivity.class.getSimpleName();
    public static final String EXTRA_CARE_LOG = "com.unsia.pawmood.EXTRA_CARE_LOG";

    private TextInputEditText etCatName, etNotes, etVetPhone;
    private Spinner spinnerCareType;
    private RadioGroup rgMood;
    private CheckBox cbTailUp, cbSlowBlink, cbPurring;
    private SwitchCompat switchReminder;
    private TextView tvDate, tvTime;

    private String selectedDate = "";
    private String selectedTime = "10:00";
    private final CareLogValidator validator = new CareLogValidator();

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        Log.d(TAG, "onCreate() AddCareLogActivity");
        setContentView(R.layout.activity_add_care_log);

        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
        }

        etCatName = findViewById(R.id.et_cat_name);
        etNotes = findViewById(R.id.et_care_notes);
        etVetPhone = findViewById(R.id.et_vet_phone);
        spinnerCareType = findViewById(R.id.spinner_care_type);
        rgMood = findViewById(R.id.rg_cat_mood);
        cbTailUp = findViewById(R.id.cb_tail_up);
        cbSlowBlink = findViewById(R.id.cb_slow_blink);
        cbPurring = findViewById(R.id.cb_purring);
        switchReminder = findViewById(R.id.switch_care_reminder);
        tvDate = findViewById(R.id.tv_care_date);
        tvTime = findViewById(R.id.tv_care_time);

        ArrayAdapter<CharSequence> adapter = ArrayAdapter.createFromResource(
                this, R.array.care_types_array, android.R.layout.simple_spinner_item);
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spinnerCareType.setAdapter(adapter);

        findViewById(R.id.btn_save_care).setOnClickListener(v -> saveCareLog());

        // Terima teks dari Implicit Intent ACTION_SEND
        if (Intent.ACTION_SEND.equals(getIntent().getAction()) && "text/plain".equals(getIntent().getType())) {
            String shared = getIntent().getStringExtra(Intent.EXTRA_TEXT);
            if (shared != null) etNotes.setText(shared);
        }
    }

    public void showDatePicker(View view) {
        new DatePickerFragment().show(getSupportFragmentManager(), "careDatePicker");
    }

    public void showTimePicker(View view) {
        new TimePickerFragment().show(getSupportFragmentManager(), "careTimePicker");
    }

    public void onDatePicked(int y, int m, int d) {
        selectedDate = String.format(Locale.getDefault(), "%02d/%02d/%04d", d, m + 1, y);
        tvDate.setText(selectedDate);
    }

    public void onTimePicked(int h, int min) {
        selectedTime = String.format(Locale.getDefault(), "%02d:%02d", h, min);
        tvTime.setText(selectedTime + " WIB");
    }

    private void saveCareLog() {
        String name = etCatName.getText() != null ? etCatName.getText().toString().trim() : "";
        String notes = etNotes.getText() != null ? etNotes.getText().toString().trim() : "";
        String phone = etVetPhone.getText() != null ? etVetPhone.getText().toString().trim() : "";

        if (!validator.isValidCatName(name)) {
            etCatName.setError("Nama anabul minimal 2 huruf");
            etCatName.requestFocus();
            return;
        }
        if (!validator.isValidDate(selectedDate)) {
            Toast.makeText(this, "Pilih tanggal jadwal terlebih dahulu", Toast.LENGTH_SHORT).show();
            return;
        }

        RadioButton rb = findViewById(rgMood.getCheckedRadioButtonId());
        String mood = rb != null ? rb.getText().toString() : "Senang";

        List<String> signs = new ArrayList<>();
        if (cbTailUp.isChecked()) signs.add("Ekor Tegak");
        if (cbSlowBlink.isChecked()) signs.add("Slow Blink");
        if (cbPurring.isChecked()) signs.add("Mendengkur");
        String signsSummary = signs.isEmpty() ? "Tidak dicatat" : String.join(", ", signs);

        CareLog newLog = new CareLog(
                UUID.randomUUID().toString(),
                name,
                spinnerCareType.getSelectedItem().toString(),
                mood,
                selectedDate,
                selectedTime,
                signsSummary,
                notes.isEmpty() ? "Tidak ada catatan tambahan." : notes,
                phone.isEmpty() ? "02178880001" : phone,
                switchReminder.isChecked()
        );

        Intent reply = new Intent();
        reply.putExtra(EXTRA_CARE_LOG, newLog);
        setResult(RESULT_OK, reply);
        finish();
    }
}
