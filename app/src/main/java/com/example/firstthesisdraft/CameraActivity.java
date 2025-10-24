package com.example.firstthesisdraft; // Change to your package name

import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.os.Bundle;
import android.os.Handler;
import android.view.View;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.ProgressBar;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import java.io.IOException;
import java.io.InputStream;
import java.net.HttpURLConnection;
import java.net.URL;

public class CameraActivity extends AppCompatActivity {

    // Replace with your ngrok URL
    private static final String IMAGE_URL = "https://ironhandedly-unwresting-loni.ngrok-free.dev/latest";
    private static final int AUTO_REFRESH_INTERVAL = 5000; // 5 seconds

    private ImageView cameraImageView;
    private Button refreshButton;
    private Button autoRefreshButton;
    private TextView statusText;
    private ProgressBar progressBar;

    private Handler autoRefreshHandler;
    private Runnable autoRefreshRunnable;
    private boolean isAutoRefreshEnabled = false;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_camera);

        // Initialize views
        cameraImageView = findViewById(R.id.cameraImageView);
        refreshButton = findViewById(R.id.refreshButton);
        autoRefreshButton = findViewById(R.id.autoRefreshButton);
        statusText = findViewById(R.id.statusText);
        progressBar = findViewById(R.id.progressBar);

        // Setup auto-refresh handler
        autoRefreshHandler = new Handler();
        autoRefreshRunnable = new Runnable() {
            @Override
            public void run() {
                loadImage();
                if (isAutoRefreshEnabled) {
                    autoRefreshHandler.postDelayed(this, AUTO_REFRESH_INTERVAL);
                }
            }
        };

        // Refresh button click
        refreshButton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                loadImage();
            }
        });

        // Auto-refresh toggle button
        autoRefreshButton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                toggleAutoRefresh();
            }
        });

        // Load image on startup
        loadImage();
    }

    private void loadImage() {
        progressBar.setVisibility(View.VISIBLE);
        statusText.setText("Loading image...");

        // Run network operation in background thread
        new Thread(new Runnable() {
            @Override
            public void run() {
                try {
                    // Download image
                    URL url = new URL(IMAGE_URL);
                    HttpURLConnection connection = (HttpURLConnection) url.openConnection();
                    connection.setDoInput(true);
                    connection.connect();

                    int responseCode = connection.getResponseCode();

                    if (responseCode == HttpURLConnection.HTTP_OK) {
                        InputStream input = connection.getInputStream();
                        final Bitmap bitmap = BitmapFactory.decodeStream(input);

                        // Update UI on main thread
                        runOnUiThread(new Runnable() {
                            @Override
                            public void run() {
                                if (bitmap != null) {
                                    cameraImageView.setImageBitmap(bitmap);
                                    statusText.setText("Image loaded successfully");
                                } else {
                                    statusText.setText("Error: Could not decode image");
                                    Toast.makeText(CameraActivity.this, "Failed to decode image", Toast.LENGTH_SHORT).show();
                                }
                                progressBar.setVisibility(View.GONE);
                            }
                        });
                    } else {
                        runOnUiThread(new Runnable() {
                            @Override
                            public void run() {
                                statusText.setText("Error: Server returned code " + responseCode);
                                progressBar.setVisibility(View.GONE);
                                Toast.makeText(CameraActivity.this, "Failed to load image", Toast.LENGTH_SHORT).show();
                            }
                        });
                    }

                    connection.disconnect();

                } catch (final IOException e) {
                    runOnUiThread(new Runnable() {
                        @Override
                        public void run() {
                            statusText.setText("Error: " + e.getMessage());
                            progressBar.setVisibility(View.GONE);
                            Toast.makeText(CameraActivity.this, "Network error: " + e.getMessage(), Toast.LENGTH_SHORT).show();
                        }
                    });
                }
            }
        }).start();
    }

    private void toggleAutoRefresh() {
        isAutoRefreshEnabled = !isAutoRefreshEnabled;

        if (isAutoRefreshEnabled) {
            autoRefreshButton.setText("Auto Refresh: ON");
            autoRefreshHandler.post(autoRefreshRunnable);
            Toast.makeText(this, "Auto-refresh enabled (every 5 seconds)", Toast.LENGTH_SHORT).show();
        } else {
            autoRefreshButton.setText("Auto Refresh: OFF");
            autoRefreshHandler.removeCallbacks(autoRefreshRunnable);
            Toast.makeText(this, "Auto-refresh disabled", Toast.LENGTH_SHORT).show();
        }
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        // Stop auto-refresh when activity is destroyed
        if (autoRefreshHandler != null) {
            autoRefreshHandler.removeCallbacks(autoRefreshRunnable);
        }
    }
}