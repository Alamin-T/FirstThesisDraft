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

public class LightActivity extends AppCompatActivity {

    private TextView lightValueBig;
    private TextView lightMin;
    private TextView lightMax;
    private Button lightMinInc;
    private Button lightMinDec;
    private Button lightMaxInc;
    private Button lightMaxDec;
    private Switch lightAuto;

    private DatabaseReference lightReference;

    private float minLight = 200.0f;
    private float maxLight = 800.0f;
    private float currentLight = 500.0f;

    private static final String CHANNEL_ID = "light_alerts";
    private static final int NOTIFICATION_ID_LOW = 7;
    private static final int NOTIFICATION_ID_HIGH = 8;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_light);

        if (FirebaseApp.getApps(this).isEmpty()) {
            FirebaseApp.initializeApp(this);
        }

        FirebaseDatabase database = FirebaseDatabase.getInstance();
        lightReference = database.getReference("sensor_data/readings/light");

        lightValueBig = findViewById(R.id.lightValueBig);
        lightMin = findViewById(R.id.lightMin);
        lightMax = findViewById(R.id.lightMax);
        lightMinInc = findViewById(R.id.lightMinInc);
        lightMinDec = findViewById(R.id.lightMinDec);
        lightMaxInc = findViewById(R.id.lightMaxInc);
        lightMaxDec = findViewById(R.id.lightMaxDec);
        lightAuto = findViewById(R.id.lightAuto);

        createNotificationChannel();

        lightMin.setText(String.format("%.1f", minLight));
        lightMax.setText(String.format("%.1f", maxLight));

        lightReference.addValueEventListener(new ValueEventListener() {
            @Override
            public void onDataChange(DataSnapshot dataSnapshot) {
                Float light = dataSnapshot.getValue(Float.class);
                if (light != null) {
                    currentLight = light;
                    lightValueBig.setText(String.format("%.1f lux", light));
                    checkLightAndNotify();
                }
            }

            @Override
            public void onCancelled(DatabaseError error) {
                System.out.println("Failed to read light value: " + error.toException());
            }
        });

        lightMinInc.setOnClickListener(v -> {
            minLight += 10.0f;
            if (minLight > maxLight) minLight = maxLight;
            lightMin.setText(String.format("%.1f", minLight));
            checkLightAndNotify();
        });

        lightMinDec.setOnClickListener(v -> {
            minLight -= 10.0f;
            if (minLight < 0.0f) minLight = 0.0f;
            lightMin.setText(String.format("%.1f", minLight));
            checkLightAndNotify();
        });

        lightMaxInc.setOnClickListener(v -> {
            maxLight += 10.0f;
            if (maxLight > 10000.0f) maxLight = 10000.0f;
            lightMax.setText(String.format("%.1f", maxLight));
            checkLightAndNotify();
        });

        lightMaxDec.setOnClickListener(v -> {
            maxLight -= 10.0f;
            if (maxLight < minLight) maxLight = minLight;
            lightMax.setText(String.format("%.1f", maxLight));
            checkLightAndNotify();
        });

        lightAuto.setOnCheckedChangeListener((buttonView, isChecked) -> {
            // Light has no actuators, only notifications
            checkLightAndNotify();
        });
    }

    private void checkLightAndNotify() {
        // Only send notifications (no actuators for light)

        if (currentLight < minLight) {
            sendNotification("Light Alert",
                    "Light level is below minimum (" + String.format("%.1f lux", minLight) + ")",
                    NOTIFICATION_ID_LOW);
        }

        if (currentLight > maxLight) {
            sendNotification("Light Alert",
                    "Light level is above maximum (" + String.format("%.1f lux", maxLight) + ")",
                    NOTIFICATION_ID_HIGH);
        }
    }

    private void createNotificationChannel() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            CharSequence name = "Light Alerts";
            String description = "Notifications for light level thresholds";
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