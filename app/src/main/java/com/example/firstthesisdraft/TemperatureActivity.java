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

public class TemperatureActivity extends AppCompatActivity {

    private TextView tempValueBig;
    private TextView tempMin;
    private TextView tempMax;
    private Button tempMinInc;
    private Button tempMinDec;
    private Button tempMaxInc;
    private Button tempMaxDec;
    private Switch tempAuto;

    private DatabaseReference tempReference;
    private DatabaseReference actuatorReference;

    private float minTemp = 15.0f;
    private float maxTemp = 25.0f;
    private float currentTemp = 20.0f;
    private boolean isAutoMode = false;

    private static final String CHANNEL_ID = "temperature_alerts";
    private static final int NOTIFICATION_ID_LOW = 1;
    private static final int NOTIFICATION_ID_HIGH = 2;

    private boolean heaterState = false;
    private boolean fanState = false;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_temperature);

        // Initialize Firebase App
        if (FirebaseApp.getApps(this).isEmpty()) {
            FirebaseApp.initializeApp(this);
        }

        // Initialize Firebase Database references
        FirebaseDatabase database = FirebaseDatabase.getInstance();
        tempReference = database.getReference("sensor_data/readings/temperature");
        actuatorReference = database.getReference("actuator_data");

        // Initialize UI components
        tempValueBig = findViewById(R.id.tempValueBig);
        tempMin = findViewById(R.id.tempMin);
        tempMax = findViewById(R.id.tempMax);
        tempMinInc = findViewById(R.id.tempMinInc);
        tempMinDec = findViewById(R.id.tempMinDec);
        tempMaxInc = findViewById(R.id.tempMaxInc);
        tempMaxDec = findViewById(R.id.tempMaxDec);
        tempAuto = findViewById(R.id.tempAuto);

        // Create notification channel
        createNotificationChannel();

        // Set initial values
        tempMin.setText(String.format("%.1f", minTemp));
        tempMax.setText(String.format("%.1f", maxTemp));

        // Add ValueEventListener for real-time temperature updates
        tempReference.addValueEventListener(new ValueEventListener() {
            @Override
            public void onDataChange(DataSnapshot dataSnapshot) {
                Float temperature = dataSnapshot.getValue(Float.class);
                if (temperature != null) {
                    currentTemp = temperature;
                    tempValueBig.setText(String.format("%.1f°C", temperature));

                    // Check temperature and take action
                    checkTemperatureAndAct();
                }
            }

            @Override
            public void onCancelled(DatabaseError error) {
                System.out.println("Failed to read temperature value: " + error.toException());
            }
        });

        // Button click listeners for minimum temperature
        tempMinInc.setOnClickListener(v -> {
            minTemp += 1.0f;
            if (minTemp > maxTemp) minTemp = maxTemp;
            tempMin.setText(String.format("%.1f", minTemp));
            checkTemperatureAndAct();
        });

        tempMinDec.setOnClickListener(v -> {
            minTemp -= 1.0f;
            if (minTemp < -50.0f) minTemp = -50.0f;
            tempMin.setText(String.format("%.1f", minTemp));
            checkTemperatureAndAct();
        });

        // Button click listeners for maximum temperature
        tempMaxInc.setOnClickListener(v -> {
            maxTemp += 1.0f;
            if (maxTemp > 100.0f) maxTemp = 100.0f;
            tempMax.setText(String.format("%.1f", maxTemp));
            checkTemperatureAndAct();
        });

        tempMaxDec.setOnClickListener(v -> {
            maxTemp -= 1.0f;
            if (maxTemp < minTemp) maxTemp = minTemp;
            tempMax.setText(String.format("%.1f", maxTemp));
            checkTemperatureAndAct();
        });

        // Switch for automatic mode
        tempAuto.setOnCheckedChangeListener((buttonView, isChecked) -> {
            isAutoMode = isChecked;
            checkTemperatureAndAct();
        });
    }

    private void checkTemperatureAndAct() {
        if (isAutoMode) {
            // AUTO MODE: Control actuators via Firebase

            // Heater control
            if (currentTemp < minTemp) {
                if (!heaterState) {
                    heaterState = true;
                    actuatorReference.child("Heater").setValue(true);
                }
            } else if (currentTemp >= minTemp) {
                if (heaterState) {
                    heaterState = false;
                    actuatorReference.child("Heater").setValue(false);
                }
            }

            // Fan control - check if temperature needs fan
            if (currentTemp > maxTemp) {
                actuatorReference.child("FanTemp").setValue(true);
            } else if (currentTemp <= maxTemp) {
                actuatorReference.child("FanTemp").setValue(false);
            }

            // Update combined Fan state
            updateFanState();

        } else {
            // MANUAL MODE: Send notifications only

            if (currentTemp < minTemp) {
                sendNotification("Temperature Alert",
                        "Temperature is below minimum (" + String.format("%.1f°C", minTemp) + ")",
                        NOTIFICATION_ID_LOW);
            }

            if (currentTemp > maxTemp) {
                sendNotification("Temperature Alert",
                        "Temperature is above maximum (" + String.format("%.1f°C", maxTemp) + ")",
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
            CharSequence name = "Temperature Alerts";
            String description = "Notifications for temperature thresholds";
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