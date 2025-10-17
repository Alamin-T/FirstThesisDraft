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

    private float minMois = 15.0f; // Initial minimum value
    private float maxMois = 25.0f; // Initial maximum value

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_moisture);

        // Initialize Firebase App
        if (FirebaseApp.getApps(this).isEmpty()) {
            FirebaseApp.initializeApp(this);
        }

        // Initialize Firebase Database reference for moisture
        FirebaseDatabase database = FirebaseDatabase.getInstance();
        moisReference = database.getReference("sensor_data/readings/moisture");

        // Initialize UI components
        moisValueBig = findViewById(R.id.moisValueBig);
        moisMin = findViewById(R.id.moisMin);
        moisMax = findViewById(R.id.moisMax);
        moisMinInc = findViewById(R.id.moisMinInc);
        moisMinDec = findViewById(R.id.moisMinDec);
        moisMaxInc = findViewById(R.id.moisMaxInc);
        moisMaxDec = findViewById(R.id.moisMaxDec);
        moisAuto = findViewById(R.id.moisAuto);

        // Set initial values
        moisMin.setText(String.format("%.1f", minMois));
        moisMax.setText(String.format("%.1f", maxMois));

        // Add ValueEventListener for real-time moisture updates
        moisReference.addValueEventListener(new ValueEventListener() {
            @Override
            public void onDataChange(DataSnapshot dataSnapshot) {
                Float moisture = dataSnapshot.getValue(Float.class);
                if (moisture != null) {
                    moisValueBig.setText(String.format("%.1f%%", moisture));
                }
            }

            @Override
            public void onCancelled(DatabaseError error) {
                System.out.println("Failed to read moisture value: " + error.toException());
            }
        });

        // Button click listeners for minimum moisture
        moisMinInc.setOnClickListener(v -> {
            minMois += 1.0f;
            if (minMois > maxMois) minMois = maxMois;
            moisMin.setText(String.format("%.1f", minMois));
        });

        moisMinDec.setOnClickListener(v -> {
            minMois -= 1.0f;
            if (minMois < 0.0f) minMois = 0.0f; // Lower bound for moisture
            moisMin.setText(String.format("%.1f", minMois));
        });

        // Button click listeners for maximum moisture
        moisMaxInc.setOnClickListener(v -> {
            maxMois += 1.0f;
            if (maxMois < minMois) maxMois = minMois;
            moisMax.setText(String.format("%.1f", maxMois));
        });

        moisMaxDec.setOnClickListener(v -> {
            maxMois -= 1.0f;
            if (maxMois > 100.0f) maxMois = 100.0f; // Upper bound for moisture
            moisMax.setText(String.format("%.1f", maxMois));
        });

        // Optional: Handle Switch (e.g., toggle automatic control)
        moisAuto.setOnCheckedChangeListener((buttonView, isChecked) -> {
            if (isChecked) {
                // Implement automatic control logic here
            } else {
                // Manual mode
            }
        });
    }
}