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

    private float minTemp = 15.0f; // Initial minimum value
    private float maxTemp = 25.0f; // Initial maximum value

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_temperature);

        // Initialize Firebase App
        if (FirebaseApp.getApps(this).isEmpty()) {
            FirebaseApp.initializeApp(this);
        }

        // Initialize Firebase Database reference for temperature
        FirebaseDatabase database = FirebaseDatabase.getInstance();
        tempReference = database.getReference("sensor_data/readings/temperature");

        // Initialize UI components
        tempValueBig = findViewById(R.id.tempValueBig);
        tempMin = findViewById(R.id.tempMin);
        tempMax = findViewById(R.id.tempMax);
        tempMinInc = findViewById(R.id.tempMinInc);
        tempMinDec = findViewById(R.id.tempMinDec);
        tempMaxInc = findViewById(R.id.tempMaxInc);
        tempMaxDec = findViewById(R.id.tempMaxDec);
        tempAuto = findViewById(R.id.tempAuto);

        // Set initial values
        tempMin.setText(String.format("%.1f", minTemp));
        tempMax.setText(String.format("%.1f", maxTemp));

        // Add ValueEventListener for real-time temperature updates
        tempReference.addValueEventListener(new ValueEventListener() {
            @Override
            public void onDataChange(DataSnapshot dataSnapshot) {
                Float temperature = dataSnapshot.getValue(Float.class);
                if (temperature != null) {
                    tempValueBig.setText(String.format("%.1f°C", temperature));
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
            if (minTemp > maxTemp) minTemp = maxTemp; // Ensure min doesn't exceed max
            tempMin.setText(String.format("%.1f", minTemp));
        });

        tempMinDec.setOnClickListener(v -> {
            minTemp -= 1.0f;
            if (minTemp < -50.0f) minTemp = -50.0f; // Arbitrary lower bound
            tempMin.setText(String.format("%.1f", minTemp));
        });

        // Button click listeners for maximum temperature
        tempMaxInc.setOnClickListener(v -> {
            maxTemp += 1.0f;
            if (maxTemp < minTemp) maxTemp = minTemp; // Ensure max doesn't fall below min
            tempMax.setText(String.format("%.1f", maxTemp));
        });

        tempMaxDec.setOnClickListener(v -> {
            maxTemp -= 1.0f;
            if (maxTemp > 100.0f) maxTemp = 100.0f; // Arbitrary upper bound
            tempMax.setText(String.format("%.1f", maxTemp));
        });

        // Optional: Handle Switch (e.g., toggle automatic control)
        tempAuto.setOnCheckedChangeListener((buttonView, isChecked) -> {
            // Add logic for automatic mode (e.g., send min/max to Firebase or control Arduino)
            if (isChecked) {
                // Implement automatic control logic here (e.g., adjust based on sensor data)
            } else {
                // Manual mode
            }
        });
    }
}