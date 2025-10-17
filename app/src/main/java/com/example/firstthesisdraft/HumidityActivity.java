package com.example.firstthesisdraft;

import android.os.Bundle;
import android.widget.Button;
import android.widget.Switch;
import android.widget.TextView;
import androidx.appcompat.app.AppCompatActivity;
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

    private float minHum = 15.0f; // Initial minimum value
    private float maxHum = 25.0f; // Initial maximum value

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_humidity);

        // Initialize Firebase App
        if (FirebaseApp.getApps(this).isEmpty()) {
            FirebaseApp.initializeApp(this);
        }

        // Initialize Firebase Database reference for humidity
        FirebaseDatabase database = FirebaseDatabase.getInstance();
        humReference = database.getReference("sensor_data/readings/humidity");

        // Initialize UI components
        humValueBig = findViewById(R.id.humValueBig);
        humMin = findViewById(R.id.humMin);
        humMax = findViewById(R.id.humMax);
        humMinInc = findViewById(R.id.humMinInc);
        humMinDec = findViewById(R.id.humMinDec);
        humMaxInc = findViewById(R.id.humMaxInc);
        humMaxDec = findViewById(R.id.humMaxDec);
        humAuto = findViewById(R.id.humAuto);

        // Set initial values
        humMin.setText(String.format("%.1f", minHum));
        humMax.setText(String.format("%.1f", maxHum));

        // Add ValueEventListener for real-time humidity updates
        humReference.addValueEventListener(new ValueEventListener() {
            @Override
            public void onDataChange(DataSnapshot dataSnapshot) {
                Float humidity = dataSnapshot.getValue(Float.class);
                if (humidity != null) {
                    humValueBig.setText(String.format("%.1f%%", humidity));
                }
            }

            @Override
            public void onCancelled(DatabaseError error) {
                System.out.println("Failed to read humidity value: " + error.toException());
            }
        });

        // Button click listeners for minimum humidity
        humMinInc.setOnClickListener(v -> {
            minHum += 1.0f;
            if (minHum > maxHum) minHum = maxHum;
            humMin.setText(String.format("%.1f", minHum));
        });

        humMinDec.setOnClickListener(v -> {
            minHum -= 1.0f;
            if (minHum < 0.0f) minHum = 0.0f; // Lower bound for humidity
            humMin.setText(String.format("%.1f", minHum));
        });

        // Button click listeners for maximum humidity
        humMaxInc.setOnClickListener(v -> {
            maxHum += 1.0f;
            if (maxHum < minHum) maxHum = minHum;
            humMax.setText(String.format("%.1f", maxHum));
        });

        humMaxDec.setOnClickListener(v -> {
            maxHum -= 1.0f;
            if (maxHum > 100.0f) maxHum = 100.0f; // Upper bound for humidity
            humMax.setText(String.format("%.1f", maxHum));
        });

        // Optional: Handle Switch (e.g., toggle automatic control)
        humAuto.setOnCheckedChangeListener((buttonView, isChecked) -> {
            if (isChecked) {
                // Implement automatic control logic here
            } else {
                // Manual mode
            }
        });
    }
}