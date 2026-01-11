package com.medreminder;

import android.Manifest;
import android.content.Intent;
import android.content.SharedPreferences;
import android.content.pm.PackageManager;
import android.os.Build;
import android.os.Bundle;
import android.widget.TextView;
import android.widget.Toast;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.cardview.widget.CardView;
import androidx.core.app.ActivityCompat;
import androidx.core.content.ContextCompat;

public class DashboardActivity extends AppCompatActivity {
    private SharedPreferences prefs;
    private static final int PERMISSION_REQUEST_CODE = 100;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        try {
            setContentView(R.layout.activity_dashboard);

            prefs = getSharedPreferences("MedicineReminderPrefs", MODE_PRIVATE);
            String userName = prefs.getString("userName", "User");

            // Set welcome text
            TextView welcomeText = findViewById(R.id.welcomeText);
            if (welcomeText != null) {
                welcomeText.setText("Welcome, " + userName + "!");
            }

            TextView subtitleText = findViewById(R.id.subtitleText);
            if (subtitleText != null) {
                subtitleText.setText("Your health companion");
            }

            // Request permissions
            requestPermissions();

            // Setup card clicks
            setupCardClicks();

        } catch (Exception e) {
            e.printStackTrace();
            Toast.makeText(this, "Error loading dashboard: " + e.getMessage(),
                    Toast.LENGTH_LONG).show();
            finish();
        }
    }

    private void setupCardClicks() {
        try {
            CardView addMedicineCard = findViewById(R.id.addMedicineCard);
            CardView scanPrescriptionCard = findViewById(R.id.scanPrescriptionCard);
            CardView myMedicinesCard = findViewById(R.id.myMedicinesCard);
            CardView logoutCard = findViewById(R.id.logoutCard);

            if (addMedicineCard != null) {
                addMedicineCard.setOnClickListener(v -> {
                    try {
                        Intent intent = new Intent(DashboardActivity.this, AddMedicineActivity.class);
                        startActivity(intent);
                    } catch (Exception e) {
                        Toast.makeText(this, "Error opening Add Medicine", Toast.LENGTH_SHORT).show();
                    }
                });
            }

            if (scanPrescriptionCard != null) {
                scanPrescriptionCard.setOnClickListener(v -> {
                    try {
                        Intent intent = new Intent(DashboardActivity.this, PrescriptionScanActivity.class);
                        startActivity(intent);
                    } catch (Exception e) {
                        Toast.makeText(this, "Error opening Scan", Toast.LENGTH_SHORT).show();
                    }
                });
            }

            if (myMedicinesCard != null) {
                myMedicinesCard.setOnClickListener(v -> {
                    try {
                        Intent intent = new Intent(DashboardActivity.this, MedicineListActivity.class);
                        startActivity(intent);
                    } catch (Exception e) {
                        Toast.makeText(this, "Error opening Medicine List", Toast.LENGTH_SHORT).show();
                    }
                });
            }

            if (logoutCard != null) {
                logoutCard.setOnClickListener(v -> showLogoutDialog());
            }

        } catch (Exception e) {
            e.printStackTrace();
            Toast.makeText(this, "Error setting up buttons", Toast.LENGTH_SHORT).show();
        }
    }

    private void requestPermissions() {
        try {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                String[] permissions = {
                        Manifest.permission.CAMERA,
                        Manifest.permission.POST_NOTIFICATIONS
                };

                boolean allGranted = true;
                for (String permission : permissions) {
                    if (ContextCompat.checkSelfPermission(this, permission)
                            != PackageManager.PERMISSION_GRANTED) {
                        allGranted = false;
                        break;
                    }
                }

                if (!allGranted) {
                    ActivityCompat.requestPermissions(this, permissions, PERMISSION_REQUEST_CODE);
                }
            } else {
                String[] permissions = {
                        Manifest.permission.CAMERA
                };

                boolean allGranted = true;
                for (String permission : permissions) {
                    if (ContextCompat.checkSelfPermission(this, permission)
                            != PackageManager.PERMISSION_GRANTED) {
                        allGranted = false;
                        break;
                    }
                }

                if (!allGranted) {
                    ActivityCompat.requestPermissions(this, permissions, PERMISSION_REQUEST_CODE);
                }
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    @Override
    public void onRequestPermissionsResult(int requestCode, String[] permissions, int[] grantResults) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults);
        if (requestCode == PERMISSION_REQUEST_CODE) {
            boolean allGranted = true;
            for (int result : grantResults) {
                if (result != PackageManager.PERMISSION_GRANTED) {
                    allGranted = false;
                    break;
                }
            }
            if (!allGranted) {
                Toast.makeText(this, "Some permissions denied. App may not work properly.",
                        Toast.LENGTH_LONG).show();
            }
        }
    }

    private void showLogoutDialog() {
        try {
            new AlertDialog.Builder(this)
                    .setTitle("Logout")
                    .setMessage("Are you sure you want to logout?")
                    .setPositiveButton("Yes", (dialog, which) -> logout())
                    .setNegativeButton("No", null)
                    .show();
        } catch (Exception e) {
            logout();
        }
    }

    private void logout() {
        try {
            prefs.edit().clear().apply();
            Intent intent = new Intent(DashboardActivity.this, LoginActivity.class);
            intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
            startActivity(intent);
            finish();
            Toast.makeText(this, "Logged out successfully", Toast.LENGTH_SHORT).show();
        } catch (Exception e) {
            e.printStackTrace();
            finish();
        }
    }

    @Override
    public void onBackPressed() {
        try {
            new AlertDialog.Builder(this)
                    .setTitle("Exit App")
                    .setMessage("Are you sure you want to exit?")
                    .setPositiveButton("Yes", (dialog, which) -> {
                        finishAffinity();
                    })
                    .setNegativeButton("No", null)
                    .show();
        } catch (Exception e) {
            super.onBackPressed();
        }
    }
}