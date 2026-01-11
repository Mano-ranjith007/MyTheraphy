package com.medreminder;

import android.Manifest;
import android.app.AlarmManager;
import android.app.PendingIntent;
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.content.pm.PackageManager;
import android.graphics.Bitmap;
import android.net.Uri;
import android.os.Bundle;
import android.provider.MediaStore;
import android.view.View;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.app.ActivityCompat;
import androidx.core.content.ContextCompat;
import com.google.android.gms.tasks.OnFailureListener;
import com.google.android.gms.tasks.OnSuccessListener;
import com.google.android.material.button.MaterialButton;
import com.google.mlkit.vision.common.InputImage;
import com.google.mlkit.vision.text.Text;
import com.google.mlkit.vision.text.TextRecognition;
import com.google.mlkit.vision.text.TextRecognizer;
import com.google.mlkit.vision.text.latin.TextRecognizerOptions;
import java.io.IOException;
import java.util.Calendar;

public class PrescriptionScanActivity extends AppCompatActivity {
    private static final int CAMERA_REQUEST = 1001;
    private static final int GALLERY_REQUEST = 1002;
    private static final int CAMERA_PERMISSION_CODE = 100;

    private MaterialButton captureButton, galleryButton;
    private ImageView previewImage;
    private TextView statusText;
    private TextRecognizer recognizer;
    private DatabaseHelper db;
    private SharedPreferences prefs;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_prescription_scan);

        db = new DatabaseHelper(this);
        prefs = getSharedPreferences("MedicineReminderPrefs", MODE_PRIVATE);

        // Initialize ML Kit Text Recognizer
        recognizer = TextRecognition.getClient(TextRecognizerOptions.DEFAULT_OPTIONS);

        captureButton = findViewById(R.id.captureButton);
        galleryButton = findViewById(R.id.galleryButton);
        previewImage = findViewById(R.id.previewImage);
        statusText = findViewById(R.id.statusText);

        captureButton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                openCamera();
            }
        });

        galleryButton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                openGallery();
            }
        });
    }

    private void openCamera() {
        if (ContextCompat.checkSelfPermission(this, Manifest.permission.CAMERA)
                != PackageManager.PERMISSION_GRANTED) {
            ActivityCompat.requestPermissions(this,
                    new String[]{Manifest.permission.CAMERA}, CAMERA_PERMISSION_CODE);
        } else {
            Intent cameraIntent = new Intent(MediaStore.ACTION_IMAGE_CAPTURE);
            if (cameraIntent.resolveActivity(getPackageManager()) != null) {
                startActivityForResult(cameraIntent, CAMERA_REQUEST);
            } else {
                Toast.makeText(this, "No camera app found", Toast.LENGTH_SHORT).show();
            }
        }
    }

    private void openGallery() {
        Intent galleryIntent = new Intent(Intent.ACTION_PICK);
        galleryIntent.setType("image/*");
        startActivityForResult(galleryIntent, GALLERY_REQUEST);
    }

    @Override
    public void onRequestPermissionsResult(int requestCode, @NonNull String[] permissions,
                                           @NonNull int[] grantResults) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults);
        if (requestCode == CAMERA_PERMISSION_CODE) {
            if (grantResults.length > 0 && grantResults[0] == PackageManager.PERMISSION_GRANTED) {
                openCamera();
            } else {
                Toast.makeText(this, "Camera permission is required", Toast.LENGTH_SHORT).show();
            }
        }
    }

    @Override
    protected void onActivityResult(int requestCode, int resultCode, Intent data) {
        super.onActivityResult(requestCode, resultCode, data);

        if (resultCode == RESULT_OK && data != null) {
            try {
                Bitmap bitmap = null;
                if (requestCode == CAMERA_REQUEST) {
                    bitmap = (Bitmap) data.getExtras().get("data");
                } else if (requestCode == GALLERY_REQUEST) {
                    Uri imageUri = data.getData();
                    bitmap = MediaStore.Images.Media.getBitmap(getContentResolver(), imageUri);
                }

                if (bitmap != null) {
                    previewImage.setImageBitmap(bitmap);
                    previewImage.setVisibility(View.VISIBLE);
                    statusText.setText("Processing prescription...");
                    processImage(bitmap);
                }
            } catch (IOException e) {
                e.printStackTrace();
                Toast.makeText(this, "Error loading image", Toast.LENGTH_SHORT).show();
            }
        }
    }

    private void processImage(Bitmap bitmap) {
        InputImage image = InputImage.fromBitmap(bitmap, 0);

        recognizer.process(image)
                .addOnSuccessListener(new OnSuccessListener<Text>() {
                    @Override
                    public void onSuccess(Text visionText) {
                        String extractedText = visionText.getText();
                        if (extractedText != null && !extractedText.isEmpty()) {
                            parsePrescription(extractedText);
                        } else {
                            statusText.setText("No text found. Please try again.");
                            Toast.makeText(PrescriptionScanActivity.this,
                                    "Could not read text from image", Toast.LENGTH_SHORT).show();
                        }
                    }
                })
                .addOnFailureListener(new OnFailureListener() {
                    @Override
                    public void onFailure(@NonNull Exception e) {
                        statusText.setText("Failed to read prescription. Please try again or add manually.");
                        Toast.makeText(PrescriptionScanActivity.this,
                                "OCR failed: " + e.getMessage(), Toast.LENGTH_LONG).show();
                    }
                });
    }

    private void parsePrescription(String text) {
        String[] lines = text.split("\n");
        String medicineName = "";
        String dosage = "";
        String timing = "";
        String beforeAfter = "After Food";

        for (String line : lines) {
            String lower = line.toLowerCase().trim();

            if ((lower.contains("tab") || lower.contains("cap") ||
                    lower.contains("syrup") || lower.contains("mg")) && medicineName.isEmpty()) {
                medicineName = line.trim();

                if (lower.contains("mg")) {
                    int mgIndex = lower.indexOf("mg");
                    int start = Math.max(0, mgIndex - 5);
                    int end = Math.min(line.length(), mgIndex + 2);
                    dosage = line.substring(start, end).trim();
                }
            }

            if (lower.contains("morning") || lower.contains("8") || lower.contains("am")) {
                timing = "08:00";
            } else if (lower.contains("afternoon") || lower.contains("1") ||
                    lower.contains("2") || lower.contains("pm")) {
                timing = "14:00";
            } else if (lower.contains("evening") || lower.contains("6")) {
                timing = "18:00";
            } else if (lower.contains("night") || lower.contains("9") ||
                    lower.contains("10")) {
                timing = "21:00";
            }

            if (lower.contains("before food") || lower.contains("empty stomach")) {
                beforeAfter = "Before Food";
            } else if (lower.contains("with food")) {
                beforeAfter = "With Food";
            } else if (lower.contains("after food")) {
                beforeAfter = "After Food";
            }
        }

        if (!medicineName.isEmpty()) {
            int userId = prefs.getInt("userId", -1);
            Medicine medicine = new Medicine(
                    medicineName,
                    dosage.isEmpty() ? "As prescribed" : dosage,
                    timing.isEmpty() ? "08:00" : timing,
                    "Once Daily",
                    beforeAfter,
                    "Scanned from prescription",
                    userId
            );

            long id = db.addMedicine(medicine);
            if (id > 0) {
                medicine.setId((int) id);
                scheduleAlarm(medicine);
                statusText.setText("✓ Medicine added successfully!");
                Toast.makeText(this, "Medicine added: " + medicineName, Toast.LENGTH_LONG).show();

                statusText.postDelayed(new Runnable() {
                    @Override
                    public void run() {
                        finish();
                    }
                }, 2000);
            }
        } else {
            statusText.setText("Could not extract medicine details. Please add manually.");
            Toast.makeText(this, "Could not read prescription clearly. Please add medicine manually.",
                    Toast.LENGTH_LONG).show();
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

        String[] timeParts = medicine.getTime().split(":");
        int hour = Integer.parseInt(timeParts[0]);
        int minute = Integer.parseInt(timeParts[1]);

        Calendar calendar = Calendar.getInstance();
        calendar.set(Calendar.HOUR_OF_DAY, hour);
        calendar.set(Calendar.MINUTE, minute);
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
                e.printStackTrace();
            }
        }
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        if (recognizer != null) {
            recognizer.close();
        }
    }
}