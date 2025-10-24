package com.example.firstthesisdraft;

import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.os.Build;
import android.os.Bundle;
import android.widget.Button;
import android.widget.Switch;
import android.widget.TextView;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.app.NotificationCompat;
import com.google.firebase.FirebaseApp;
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.ValueEventListener;

public class MoistureActivity extends AppCompatActivity {

    private TextView moisValueBig;
    private TextView moisMin;
    private TextView moisMax;
    private Button moisMinInc;
    private Button moisMinDec;
    private Button moisMaxInc;
    private Button moisMaxDec;
    private Switch moisAuto;

    private DatabaseReference moisReference;
    private DatabaseReference actuatorReference;

    private float minMois = 300.0f;
    private float maxMois = 700.0f;
    private float currentMois = 500.0f;
    private boolean isAutoMode = false;

    private static final String CHANNEL_ID = "moisture_alerts";
    private static final int NOTIFICATION_ID_LOW = 5;
    private static final int NOTIFICATION_ID_HIGH = 6;

    private boolean pumpState = false;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_moisture);

        if (FirebaseApp.getApps(this).isEmpty()) {
            FirebaseApp.initializeApp(this);
        }

        FirebaseDatabase database = FirebaseDatabase.getInstance();
        moisReference = database.getReference("sensor_data/readings/moisture");
        actuatorReference = database.getReference("actuator_data");

        moisValueBig = findViewById(R.id.moisValueBig);
        moisMin = findViewById(R.id.moisMin);
        moisMax = findViewById(R.id.moisMax);
        moisMinInc = findViewById(R.id.moisMinInc);
        moisMinDec = findViewById(R.id.moisMinDec);
        moisMaxInc = findViewById(R.id.moisMaxInc);
        moisMaxDec = findViewById(R.id.moisMaxDec);
        moisAuto = findViewById(R.id.moisAuto);

        createNotificationChannel();

        moisMin.setText(String.format("%.1f", minMois));
        moisMax.setText(String.format("%.1f", maxMois));

        moisReference.addValueEventListener(new ValueEventListener() {
            @Override
            public void onDataChange(DataSnapshot dataSnapshot) {
                Float moisture = dataSnapshot.getValue(Float.class);
                if (moisture != null) {
                    currentMois = moisture;
                    moisValueBig.setText(String.format("%.1f%%", moisture));
                    checkMoistureAndAct();
                }
            }

            @Override
            public void onCancelled(DatabaseError error) {
                System.out.println("Failed to read moisture value: " + error.toException());
            }
        });

        moisMinInc.setOnClickListener(v -> {
            minMois += 1.0f;
            if (minMois > maxMois) minMois = maxMois;
            moisMin.setText(String.format("%.1f", minMois));
            checkMoistureAndAct();
        });

        moisMinDec.setOnClickListener(v -> {
            minMois -= 1.0f;
            if (minMois < 0.0f) minMois = 0.0f;
            moisMin.setText(String.format("%.1f", minMois));
            checkMoistureAndAct();
        });

        moisMaxInc.setOnClickListener(v -> {
            maxMois += 1.0f;
            if (maxMois > 100.0f) maxMois = 100.0f;
            moisMax.setText(String.format("%.1f", maxMois));
            checkMoistureAndAct();
        });

        moisMaxDec.setOnClickListener(v -> {
            maxMois -= 1.0f;
            if (maxMois < minMois) maxMois = minMois;
            moisMax.setText(String.format("%.1f", maxMois));
            checkMoistureAndAct();
        });

        moisAuto.setOnCheckedChangeListener((buttonView, isChecked) -> {
            isAutoMode = isChecked;
            checkMoistureAndAct();
        });
    }

    private void checkMoistureAndAct() {
        if (isAutoMode) {
            // AUTO MODE: Control pump

            if (currentMois < minMois) {
                if (!pumpState) {
                    pumpState = true;
                    actuatorReference.child("Pump").setValue(true);
                }
            } else if (currentMois >= minMois) {
                if (pumpState) {
                    pumpState = false;
                    actuatorReference.child("Pump").setValue(false);
                }
            }

        } else {
            // MANUAL MODE: Send notifications

            if (currentMois < minMois) {
                sendNotification("Moisture Alert",
                        "Soil moisture is below minimum (" + String.format("%.1f%%", minMois) + ")",
                        NOTIFICATION_ID_LOW);
            }

            if (currentMois > maxMois) {
                sendNotification("Moisture Alert",
                        "Soil moisture is above maximum (" + String.format("%.1f%%", maxMois) + ")",
                        NOTIFICATION_ID_HIGH);
            }
        }
    }

    private void createNotificationChannel() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            CharSequence name = "Moisture Alerts";
            String description = "Notifications for moisture thresholds";
            int importance = NotificationManager.IMPORTANCE_HIGH;
            NotificationChannel channel = new NotificationChannel(CHANNEL_ID, name, importance);
            channel.setDescription(description);

            NotificationManager notificationManager = getSystemService(NotificationManager.class);
            notificationManager.createNotificationChannel(channel);
        }
    }

    private void sendNotification(String title, String message, int notificationId) {
        NotificationCompat.Builder builder = new NotificationCompat.Builder(this, CHANNEL_ID)
                .setSmallIcon(android.R.drawable.ic_dialog_alert)
                .setContentTitle(title)
                .setContentText(message)
                .setPriority(NotificationCompat.PRIORITY_HIGH)
                .setAutoCancel(true);

        NotificationManager notificationManager = (NotificationManager) getSystemService(NOTIFICATION_SERVICE);
        notificationManager.notify(notificationId, builder.build());
    }
}