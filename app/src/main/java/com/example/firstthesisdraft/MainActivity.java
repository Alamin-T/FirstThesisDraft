package com.example.firstthesisdraft;

import android.os.Bundle;
import android.widget.TextView;
import androidx.appcompat.app.AppCompatActivity;
import com.google.firebase.FirebaseApp;
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.ValueEventListener;
import android.widget.Button;
import android.widget.ImageView;
import android.content.Intent;

public class MainActivity extends AppCompatActivity {

    // Declare TextView variables
    private TextView tempValue;
    private TextView humValue;
    private TextView moisValue;
    private TextView lightValue;
    private TextView phValue;

    // Declare ImageView variables for ic_expand
    private ImageView tempExpand;
    private ImageView humExpand;
    private ImageView moisExpand;
    private ImageView lightExpand;
    private ImageView phExpand;

    // Declare Button variables for Notes and Camera
    private Button notesButton;
    private Button cameraButton;

    // Firebase reference
    private DatabaseReference databaseReference;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        // Initialize Firebase App
        if (FirebaseApp.getApps(this).isEmpty()) {
            FirebaseApp.initializeApp(this);
        }

        // Use the default FirebaseDatabase instance (configured via google-services.json)
        FirebaseDatabase database = FirebaseDatabase.getInstance();
        database.setPersistenceEnabled(true); // Optional: Enable offline persistence

        // If the default instance doesn't work, use the explicit URL from your Arduino
        // Uncomment and adjust the line below if needed
        // FirebaseDatabase database = FirebaseDatabase.getInstance("https://mythesisproject-9336b-default-rtdb.europe-west1.firebasedatabase.app/");

        // Reference the specific path
        databaseReference = database.getReference("sensor_data/readings");

        // Initialize TextViews
        tempValue = findViewById(R.id.tempValue);
        humValue = findViewById(R.id.humValue);
        moisValue = findViewById(R.id.moisValue);
        lightValue = findViewById(R.id.lightValue);
        phValue = findViewById(R.id.phValue); // Placeholder, adjust if pH data is added

        // Initialize ImageViews for ic_expand
        tempExpand = findViewById(R.id.tempImageView);
        humExpand = findViewById(R.id.humImageView);
        moisExpand = findViewById(R.id.moisImageView);
        lightExpand = findViewById(R.id.lightImageView);
        phExpand = findViewById(R.id.phImageView);

        // Initialize Buttons for Notes and Camera
        notesButton = findViewById(R.id.notesButton);
        cameraButton = findViewById(R.id.cameraButton);

        // Add ValueEventListener for real-time updates
        databaseReference.addValueEventListener(new ValueEventListener() {
            @Override
            public void onDataChange(DataSnapshot dataSnapshot) {
                // Get the data from Firebase
                Float temperature = dataSnapshot.child("temperature").getValue(Float.class);
                Float humidity = dataSnapshot.child("humidity").getValue(Float.class);
                Float moisture = dataSnapshot.child("moisture").getValue(Float.class);
                Float light = dataSnapshot.child("light").getValue(Float.class);

                // Update TextViews with the latest values
                if (temperature != null) tempValue.setText(String.format("%.1f°C", temperature));
                if (humidity != null) humValue.setText(String.format("%.1f%%", humidity));
                if (moisture != null) moisValue.setText(String.format("%.1f", moisture));
                if (light != null) lightValue.setText(String.format("%.1f lux", light));
                // phValue remains unchanged unless pH data is added
            }

            @Override
            public void onCancelled(DatabaseError error) {
                // Handle errors (e.g., permission denied)
                System.out.println("Failed to read value: " + error.toException());
            }
        });

        // Set click listeners for ic_expand ImageViews
        tempExpand.setOnClickListener(v -> {
            Intent intent = new Intent(MainActivity.this, TemperatureActivity.class);
            startActivity(intent);
        });

        humExpand.setOnClickListener(v -> {
            Intent intent = new Intent(MainActivity.this, HumidityActivity.class);
            startActivity(intent);
        });

        moisExpand.setOnClickListener(v -> {
            Intent intent = new Intent(MainActivity.this, MoistureActivity.class);
            startActivity(intent);
        });

        lightExpand.setOnClickListener(v -> {
            Intent intent = new Intent(MainActivity.this, LightActivity.class);
            startActivity(intent);
        });

        phExpand.setOnClickListener(v -> {
            Intent intent = new Intent(MainActivity.this, pHActivity.class);
            startActivity(intent);
        });

        // Set click listeners for Notes and Camera buttons
        notesButton.setOnClickListener(v -> {
            Intent intent = new Intent(MainActivity.this, NotesActivity.class);
            startActivity(intent);
        });

        cameraButton.setOnClickListener(v -> {
            Intent intent = new Intent(MainActivity.this, CameraActivity.class);
            startActivity(intent);
        });
    }
}