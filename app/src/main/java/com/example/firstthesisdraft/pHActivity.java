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

public class pHActivity extends AppCompatActivity {

    private TextView phValueBig;
    private TextView phMin;
    private TextView phMax;
    private Button phMinInc;
    private Button phMinDec;
    private Button phMaxInc;
    private Button phMaxDec;
    private Switch phAuto;

    private DatabaseReference phReference;

    private float minPh = 6.0f;
    private float maxPh = 8.0f;
    private float currentPh = 7.0f;

    private static final String CHANNEL_ID = "ph_alerts";
    private static final int NOTIFICATION_ID_LOW = 9;
    private static final int NOTIFICATION_ID_HIGH = 10;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_ph);

        if (FirebaseApp.getApps(this).isEmpty()) {
            FirebaseApp.initializeApp(this);
        }

        FirebaseDatabase database = FirebaseDatabase.getInstance();
        phReference = database.getReference("sensor_data/readings/ph");

        phValueBig = findViewById(R.id.phValueBig);
        phMin = findViewById(R.id.phMin);
        phMax = findViewById(R.id.phMax);
        phMinInc = findViewById(R.id.phMinInc);
        phMinDec = findViewById(R.id.phMinDec);
        phMaxInc = findViewById(R.id.phMaxInc);
        phMaxDec = findViewById(R.id.phMaxDec);
        phAuto = findViewById(R.id.phAuto);

        createNotificationChannel();

        phMin.setText(String.format("%.1f", minPh));
        phMax.setText(String.format("%.1f", maxPh));

        phReference.addValueEventListener(new ValueEventListener() {
            @Override
            public void onDataChange(DataSnapshot dataSnapshot) {
                Float ph = dataSnapshot.getValue(Float.class);
                if (ph != null) {
                    currentPh = ph;
                    phValueBig.setText(String.format("%.1f", ph));
                    checkPhAndNotify();
                } else {
                    phValueBig.setText("N/A");
                }
            }

            @Override
            public void onCancelled(DatabaseError error) {
                System.out.println("Failed to read pH value: " + error.toException());
            }
        });

        phMinInc.setOnClickListener(v -> {
            minPh += 0.1f;
            if (minPh > maxPh) minPh = maxPh;
            phMin.setText(String.format("%.1f", minPh));
            checkPhAndNotify();
        });

        phMinDec.setOnClickListener(v -> {
            minPh -= 0.1f;
            if (minPh < 0.0f) minPh = 0.0f;
            phMin.setText(String.format("%.1f", minPh));
            checkPhAndNotify();
        });

        phMaxInc.setOnClickListener(v -> {
            maxPh += 0.1f;
            if (maxPh > 14.0f) maxPh = 14.0f;
            phMax.setText(String.format("%.1f", maxPh));
            checkPhAndNotify();
        });

        phMaxDec.setOnClickListener(v -> {
            maxPh -= 0.1f;
            if (maxPh < minPh) maxPh = minPh;
            phMax.setText(String.format("%.1f", maxPh));
            checkPhAndNotify();
        });

        phAuto.setOnCheckedChangeListener((buttonView, isChecked) -> {
            // pH has no actuators, only notifications
            checkPhAndNotify();
        });
    }

    private void checkPhAndNotify() {
        // Only send notifications (no actuators for pH)

        if (currentPh < minPh) {
            sendNotification("pH Alert",
                    "pH level is below minimum (" + String.format("%.1f", minPh) + ")",
                    NOTIFICATION_ID_LOW);
        }

        if (currentPh > maxPh) {
            sendNotification("pH Alert",
                    "pH level is above maximum (" + String.format("%.1f", maxPh) + ")",
                    NOTIFICATION_ID_HIGH);
        }
    }

    private void createNotificationChannel() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            CharSequence name = "pH Alerts";
            String description = "Notifications for pH level thresholds";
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