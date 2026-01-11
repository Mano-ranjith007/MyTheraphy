package com.medreminder;

import android.app.AlarmManager;
import android.app.PendingIntent;
import android.app.TimePickerDialog;
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.widget.ArrayAdapter;
import android.widget.Spinner;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import com.google.android.material.button.MaterialButton;
import com.google.android.material.textfield.TextInputEditText;
import java.util.Calendar;

public class AddMedicineActivity extends AppCompatActivity {
    private TextInputEditText nameInput, dosageInput, timeInput, instructionsInput;
    private Spinner frequencySpinner, beforeAfterSpinner;
    private MaterialButton saveButton;
    private DatabaseHelper db;
    private SharedPreferences prefs;
    private int selectedHour = 8, selectedMinute = 0;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_add_medicine);

        db = new DatabaseHelper(this);
        prefs = getSharedPreferences("MedicineReminderPrefs", MODE_PRIVATE);

        nameInput = findViewById(R.id.medicineNameInput);
        dosageInput = findViewById(R.id.dosageInput);
        timeInput = findViewById(R.id.timeInput);
        instructionsInput = findViewById(R.id.instructionsInput);
        frequencySpinner = findViewById(R.id.frequencySpinner);
        beforeAfterSpinner = findViewById(R.id.beforeAfterSpinner);
        saveButton = findViewById(R.id.saveMedicineButton);

        setupSpinners();

        timeInput.setOnClickListener(v -> showTimePicker());
        timeInput.setFocusable(false);
        timeInput.setClickable(true);

        saveButton.setOnClickListener(v -> saveMedicine());
    }

    private void setupSpinners() {
        String[] frequencies = {"Once Daily", "Twice Daily", "Three Times Daily", "As Needed"};
        ArrayAdapter<String> freqAdapter = new ArrayAdapter<>(this,
                android.R.layout.simple_spinner_item, frequencies);
        freqAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        frequencySpinner.setAdapter(freqAdapter);

        String[] beforeAfter = {"Before Food", "After Food", "With Food", "Empty Stomach"};
        ArrayAdapter<String> baAdapter = new ArrayAdapter<>(this,
                android.R.layout.simple_spinner_item, beforeAfter);
        baAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        beforeAfterSpinner.setAdapter(baAdapter);
        beforeAfterSpinner.setSelection(1); // Default to "After Food"
    }

    private void showTimePicker() {
        TimePickerDialog timePicker = new TimePickerDialog(this,
                (view, hourOfDay, minute) -> {
                    selectedHour = hourOfDay;
                    selectedMinute = minute;
                    String time = String.format("%02d:%02d", hourOfDay, minute);
                    timeInput.setText(time);
                }, selectedHour, selectedMinute, true);
        timePicker.show();
    }

    private void saveMedicine() {
        String name = nameInput.getText().toString().trim();
        String dosage = dosageInput.getText().toString().trim();
        String time = timeInput.getText().toString().trim();
        String frequency = frequencySpinner.getSelectedItem().toString();
        String beforeAfter = beforeAfterSpinner.getSelectedItem().toString();
        String instructions = instructionsInput.getText().toString().trim();

        if (name.isEmpty() || dosage.isEmpty() || time.isEmpty()) {
            Toast.makeText(this, "Please fill required fields", Toast.LENGTH_SHORT).show();
            return;
        }

        int userId = prefs.getInt("userId", -1);
        Medicine medicine = new Medicine(name, dosage, time, frequency,
                beforeAfter, instructions, userId);

        long id = db.addMedicine(medicine);

        if (id > 0) {
            medicine.setId((int) id);
            scheduleAlarm(medicine);
            Toast.makeText(this, "Medicine added successfully!", Toast.LENGTH_SHORT).show();
            finish();
        } else {
            Toast.makeText(this, "Failed to add medicine", Toast.LENGTH_SHORT).show();
        }
    }

    private void scheduleAlarm(Medicine medicine) {
        AlarmManager alarmManager = (AlarmManager) getSystemService(Context.ALARM_SERVICE);
        Intent intent = new Intent(this, AlarmReceiver.class);
        intent.putExtra("medicineId", medicine.getId());
        intent.putExtra("medicineName", medicine.getName());
        intent.putExtra("dosage", medicine.getDosage());
        intent.putExtra("beforeAfter", medicine.getBeforeAfterFood());

        PendingIntent pendingIntent = PendingIntent.getBroadcast(this,
                medicine.getId(), intent,
                PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE);

        Calendar calendar = Calendar.getInstance();
        calendar.set(Calendar.HOUR_OF_DAY, selectedHour);
        calendar.set(Calendar.MINUTE, selectedMinute);
        calendar.set(Calendar.SECOND, 0);

        if (calendar.getTimeInMillis() < System.currentTimeMillis()) {
            calendar.add(Calendar.DAY_OF_MONTH, 1);
        }

        if (alarmManager != null) {
            try {
                alarmManager.setRepeating(AlarmManager.RTC_WAKEUP,
                        calendar.getTimeInMillis(),
                        AlarmManager.INTERVAL_DAY,
                        pendingIntent);
            } catch (SecurityException e) {
                Toast.makeText(this, "Please grant alarm permission", Toast.LENGTH_SHORT).show();
            }
        }
    }
}