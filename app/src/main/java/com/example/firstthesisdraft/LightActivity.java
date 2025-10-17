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

    private float minLight = 15.0f; // Initial minimum value
    private float maxLight = 25.0f; // Initial maximum value

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_light);

        // Initialize Firebase App
        if (FirebaseApp.getApps(this).isEmpty()) {
            FirebaseApp.initializeApp(this);
        }

        // Initialize Firebase Database reference for light
        FirebaseDatabase database = FirebaseDatabase.getInstance();
        lightReference = database.getReference("sensor_data/readings/light");

        // Initialize UI components
        lightValueBig = findViewById(R.id.lightValueBig);
        lightMin = findViewById(R.id.lightMin);
        lightMax = findViewById(R.id.lightMax);
        lightMinInc = findViewById(R.id.lightMinInc);
        lightMinDec = findViewById(R.id.lightMinDec);
        lightMaxInc = findViewById(R.id.lightMaxInc);
        lightMaxDec = findViewById(R.id.lightMaxDec);
        lightAuto = findViewById(R.id.lightAuto);

        // Set initial values
        lightMin.setText(String.format("%.1f", minLight));
        lightMax.setText(String.format("%.1f", maxLight));

        // Add ValueEventListener for real-time light updates
        lightReference.addValueEventListener(new ValueEventListener() {
            @Override
            public void onDataChange(DataSnapshot dataSnapshot) {
                Float light = dataSnapshot.getValue(Float.class);
                if (light != null) {
                    lightValueBig.setText(String.format("%.1f lux", light));
                }
            }

            @Override
            public void onCancelled(DatabaseError error) {
                System.out.println("Failed to read light value: " + error.toException());
            }
        });

        // Button click listeners for minimum light
        lightMinInc.setOnClickListener(v -> {
            minLight += 1.0f;
            if (minLight > maxLight) minLight = maxLight;
            lightMin.setText(String.format("%.1f", minLight));
        });

        lightMinDec.setOnClickListener(v -> {
            minLight -= 1.0f;
            if (minLight < 0.0f) minLight = 0.0f; // Lower bound for light
            lightMin.setText(String.format("%.1f", minLight));
        });

        // Button click listeners for maximum light
        lightMaxInc.setOnClickListener(v -> {
            maxLight += 1.0f;
            if (maxLight < minLight) maxLight = minLight;
            lightMax.setText(String.format("%.1f", maxLight));
        });

        lightMaxDec.setOnClickListener(v -> {
            maxLight -= 1.0f;
            if (maxLight > 1000.0f) maxLight = 1000.0f; // Upper bound for light (e.g., lux)
            lightMax.setText(String.format("%.1f", maxLight));
        });

        // Optional: Handle Switch (e.g., toggle automatic control)
        lightAuto.setOnCheckedChangeListener((buttonView, isChecked) -> {
            if (isChecked) {
                // Implement automatic control logic here
            } else {
                // Manual mode
            }
        });
    }
}