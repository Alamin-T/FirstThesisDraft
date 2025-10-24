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

public class HumidityActivity extends AppCompatActivity {

    private TextView humValueBig;
    private TextView humMin;
    private TextView humMax;
    private Button humMinInc;
    private Button humMinDec;
    private Button humMaxInc;
    private Button humMaxDec;
    private Switch humAuto;

    private DatabaseReference humReference;
    private DatabaseReference actuatorReference;

    private float minHum = 40.0f;
    private float maxHum = 60.0f;
    private float currentHum = 50.0f;
    private boolean isAutoMode = false;

    private static final String CHANNEL_ID = "humidity_alerts";
    private static final int NOTIFICATION_ID_LOW = 3;
    private static final int NOTIFICATION_ID_HIGH = 4;

    private boolean humidifierState = false;
    private boolean fanState = false;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_humidity);

        if (FirebaseApp.getApps(this).isEmpty()) {
            FirebaseApp.initializeApp(this);
        }

        FirebaseDatabase database = FirebaseDatabase.getInstance();
        humReference = database.getReference("sensor_data/readings/humidity");
        actuatorReference = database.getReference("actuator_data");

        humValueBig = findViewById(R.id.humValueBig);
        humMin = findViewById(R.id.humMin);
        humMax = findViewById(R.id.humMax);
        humMinInc = findViewById(R.id.humMinInc);
        humMinDec = findViewById(R.id.humMinDec);
        humMaxInc = findViewById(R.id.humMaxInc);
        humMaxDec = findViewById(R.id.humMaxDec);
        humAuto = findViewById(R.id.humAuto);

        createNotificationChannel();

        humMin.setText(String.format("%.1f", minHum));
        humMax.setText(String.format("%.1f", maxHum));

        humReference.addValueEventListener(new ValueEventListener() {
            @Override
            public void onDataChange(DataSnapshot dataSnapshot) {
                Float humidity = dataSnapshot.getValue(Float.class);
                if (humidity != null) {
                    currentHum = humidity;
                    humValueBig.setText(String.format("%.1f%%", humidity));
                    checkHumidityAndAct();
                }
            }

            @Override
            public void onCancelled(DatabaseError error) {
                System.out.println("Failed to read humidity value: " + error.toException());
            }
        });

        humMinInc.setOnClickListener(v -> {
            minHum += 1.0f;
            if (minHum > maxHum) minHum = maxHum;
            humMin.setText(String.format("%.1f", minHum));
            checkHumidityAndAct();
        });

        humMinDec.setOnClickListener(v -> {
            minHum -= 1.0f;
            if (minHum < 0.0f) minHum = 0.0f;
            humMin.setText(String.format("%.1f", minHum));
            checkHumidityAndAct();
        });

        humMaxInc.setOnClickListener(v -> {
            maxHum += 1.0f;
            if (maxHum > 100.0f) maxHum = 100.0f;
            humMax.setText(String.format("%.1f", maxHum));
            checkHumidityAndAct();
        });

        humMaxDec.setOnClickListener(v -> {
            maxHum -= 1.0f;
            if (maxHum < minHum) maxHum = minHum;
            humMax.setText(String.format("%.1f", maxHum));
            checkHumidityAndAct();
        });

        humAuto.setOnCheckedChangeListener((buttonView, isChecked) -> {
            isAutoMode = isChecked;
            checkHumidityAndAct();
        });
    }

    private void checkHumidityAndAct() {
        if (isAutoMode) {
            // AUTO MODE: Control actuators

            // Humidifier control
            if (currentHum < minHum) {
                if (!humidifierState) {
                    humidifierState = true;
                    actuatorReference.child("Humidifier").setValue(true);
                }
            } else if (currentHum >= minHum) {
                if (humidifierState) {
                    humidifierState = false;
                    actuatorReference.child("Humidifier").setValue(false);
                }
            }

            // Fan control - check if humidity needs fan
            if (currentHum > maxHum) {
                actuatorReference.child("FanHum").setValue(true);
            } else if (currentHum <= maxHum) {
                actuatorReference.child("FanHum").setValue(false);
            }

            // Update combined Fan state
            updateFanState();

        } else {
            // MANUAL MODE: Send notifications

            if (currentHum < minHum) {
                sendNotification("Humidity Alert",
                        "Humidity is below minimum (" + String.format("%.1f%%", minHum) + ")",
                        NOTIFICATION_ID_LOW);
            }

            if (currentHum > maxHum) {
                sendNotification("Humidity Alert",
                        "Humidity is above maximum (" + String.format("%.1f%%", maxHum) + ")",
                        NOTIFICATION_ID_HIGH);
            }
        }
    }

    private void updateFanState() {
        // Read both FanTemp and FanHum to determine final Fan state
        actuatorReference.child("FanTemp").get().addOnCompleteListener(task1 -> {
            boolean fanTemp = task1.isSuccessful() && task1.getResult().getValue(Boolean.class) != null
                    && task1.getResult().getValue(Boolean.class);

            actuatorReference.child("FanHum").get().addOnCompleteListener(task2 -> {
                boolean fanHum = task2.isSuccessful() && task2.getResult().getValue(Boolean.class) != null
                        && task2.getResult().getValue(Boolean.class);

                // Fan is ON if EITHER temperature OR humidity needs it
                boolean finalFanState = fanTemp || fanHum;
                actuatorReference.child("Fan").setValue(finalFanState);
            });
        });
    }

    private void createNotificationChannel() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            CharSequence name = "Humidity Alerts";
            String description = "Notifications for humidity thresholds";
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