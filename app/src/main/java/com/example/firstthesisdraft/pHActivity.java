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

    private float minPh = 6.0f; // Initial minimum value
    private float maxPh = 8.0f; // Initial maximum value

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_ph);

        // Initialize Firebase App
        if (FirebaseApp.getApps(this).isEmpty()) {
            FirebaseApp.initializeApp(this);
        }

        // Initialize Firebase Database reference for pH (placeholder, as pH isn't sent by Arduino)
        FirebaseDatabase database = FirebaseDatabase.getInstance();
        phReference = database.getReference("sensor_data/readings/ph"); // Placeholder path

        // Initialize UI components
        phValueBig = findViewById(R.id.phValueBig);
        phMin = findViewById(R.id.phMin);
        phMax = findViewById(R.id.phMax);
        phMinInc = findViewById(R.id.phMinInc);
        phMinDec = findViewById(R.id.phMinDec);
        phMaxInc = findViewById(R.id.phMaxInc);
        phMaxDec = findViewById(R.id.phMaxDec);
        phAuto = findViewById(R.id.phAuto);

        // Set initial values
        phMin.setText(String.format("%.1f", minPh));
        phMax.setText(String.format("%.1f", maxPh));

        // Add ValueEventListener for real-time pH updates (placeholder)
        phReference.addValueEventListener(new ValueEventListener() {
            @Override
            public void onDataChange(DataSnapshot dataSnapshot) {
                Float ph = dataSnapshot.getValue(Float.class);
                if (ph != null) {
                    phValueBig.setText(String.format("%.1f", ph));
                } else {
                    phValueBig.setText("N/A"); // No pH data from Arduino yet
                }
            }

            @Override
            public void onCancelled(DatabaseError error) {
                System.out.println("Failed to read pH value: " + error.toException());
            }
        });

        // Button click listeners for minimum pH
        phMinInc.setOnClickListener(v -> {
            minPh += 0.1f; // Smaller increments for pH
            if (minPh > maxPh) minPh = maxPh;
            phMin.setText(String.format("%.1f", minPh));
        });

        phMinDec.setOnClickListener(v -> {
            minPh -= 0.1f; // Smaller decrements for pH
            if (minPh < 0.0f) minPh = 0.0f; // Lower bound for pH
            phMin.setText(String.format("%.1f", minPh));
        });

        // Button click listeners for maximum pH
        phMaxInc.setOnClickListener(v -> {
            maxPh += 0.1f; // Smaller increments for pH
            if (maxPh < minPh) maxPh = minPh;
            phMax.setText(String.format("%.1f", maxPh));
        });

        phMaxDec.setOnClickListener(v -> {
            maxPh -= 0.1f; // Smaller decrements for pH
            if (maxPh > 14.0f) maxPh = 14.0f; // Upper bound for pH
            phMax.setText(String.format("%.1f", maxPh));
        });

        // Optional: Handle Switch (e.g., toggle automatic control)
        phAuto.setOnCheckedChangeListener((buttonView, isChecked) -> {
            if (isChecked) {
                // Implement automatic control logic here
            } else {
                // Manual mode
            }
        });
    }
}