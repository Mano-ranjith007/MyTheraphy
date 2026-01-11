package com.medreminder;

import android.app.AlarmManager;
import android.app.PendingIntent;
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import com.google.android.material.button.MaterialButton;
import java.util.List;

public class MedicineListActivity extends AppCompatActivity {
    private RecyclerView recyclerView;
    private DatabaseHelper db;
    private SharedPreferences prefs;
    private TextView emptyView;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_medicine_list);

        db = new DatabaseHelper(this);
        prefs = getSharedPreferences("MedicineReminderPrefs", MODE_PRIVATE);

        recyclerView = findViewById(R.id.medicineRecyclerView);
        emptyView = findViewById(R.id.emptyView);
        recyclerView.setLayoutManager(new LinearLayoutManager(this));

        loadMedicines();
    }

    @Override
    protected void onResume() {
        super.onResume();
        loadMedicines();
    }

    private void loadMedicines() {
        int userId = prefs.getInt("userId", -1);
        List<Medicine> medicines = db.getAllMedicines(userId);

        if (medicines.isEmpty()) {
            recyclerView.setVisibility(View.GONE);
            emptyView.setVisibility(View.VISIBLE);
        } else {
            recyclerView.setVisibility(View.VISIBLE);
            emptyView.setVisibility(View.GONE);
            MedicineAdapter adapter = new MedicineAdapter(medicines);
            recyclerView.setAdapter(adapter);
        }
    }

    class MedicineAdapter extends RecyclerView.Adapter<MedicineAdapter.ViewHolder> {
        private List<Medicine> medicines;

        MedicineAdapter(List<Medicine> medicines) {
            this.medicines = medicines;
        }

        @NonNull
        @Override
        public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
            View view = LayoutInflater.from(parent.getContext())
                    .inflate(R.layout.item_medicine, parent, false);
            return new ViewHolder(view);
        }

        @Override
        public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
            Medicine medicine = medicines.get(position);
            holder.nameText.setText(medicine.getName());
            holder.dosageText.setText("Dosage: " + medicine.getDosage());
            holder.timeText.setText("Time: " + medicine.getTime());
            holder.frequencyText.setText("Frequency: " + medicine.getFrequency());
            holder.beforeAfterText.setText(medicine.getBeforeAfterFood());

            if (medicine.getInstructions() != null && !medicine.getInstructions().isEmpty()) {
                holder.instructionsText.setVisibility(View.VISIBLE);
                holder.instructionsText.setText("Note: " + medicine.getInstructions());
            } else {
                holder.instructionsText.setVisibility(View.GONE);
            }

            holder.deleteButton.setOnClickListener(v -> {
                new AlertDialog.Builder(MedicineListActivity.this)
                        .setTitle("Delete Medicine")
                        .setMessage("Are you sure you want to delete " + medicine.getName() + "?")
                        .setPositiveButton("Yes", (dialog, which) -> {
                            cancelAlarm(medicine.getId());
                            db.deleteMedicine(medicine.getId());
                            medicines.remove(position);
                            notifyItemRemoved(position);
                            notifyItemRangeChanged(position, medicines.size());

                            if (medicines.isEmpty()) {
                                recyclerView.setVisibility(View.GONE);
                                emptyView.setVisibility(View.VISIBLE);
                            }
                        })
                        .setNegativeButton("No", null)
                        .show();
            });
        }

        @Override
        public int getItemCount() {
            return medicines.size();
        }

        class ViewHolder extends RecyclerView.ViewHolder {
            TextView nameText, dosageText, timeText, frequencyText, beforeAfterText, instructionsText;
            MaterialButton deleteButton;

            ViewHolder(View itemView) {
                super(itemView);
                nameText = itemView.findViewById(R.id.medicineNameText);
                dosageText = itemView.findViewById(R.id.dosageText);
                timeText = itemView.findViewById(R.id.timeText);
                frequencyText = itemView.findViewById(R.id.frequencyText);
                beforeAfterText = itemView.findViewById(R.id.beforeAfterText);
                instructionsText = itemView.findViewById(R.id.instructionsText);
                deleteButton = itemView.findViewById(R.id.deleteButton);
            }
        }
    }

    private void cancelAlarm(int medicineId) {
        AlarmManager alarmManager = (AlarmManager) getSystemService(Context.ALARM_SERVICE);
        Intent intent = new Intent(this, AlarmReceiver.class);
        PendingIntent pendingIntent = PendingIntent.getBroadcast(this,
                medicineId, intent, PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE);

        if (alarmManager != null) {
            alarmManager.cancel(pendingIntent);
        }
    }
}