package com.example.hyperdynamic;

import android.content.Intent;
import android.graphics.Color;
import android.net.Uri;
import android.os.Bundle;
import android.os.Handler;
import android.provider.Settings;
import android.view.LayoutInflater;
import android.view.View;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import java.util.Date;
import java.util.Locale;

public class MainActivity extends AppCompatActivity {
    private Handler handler = new Handler();
    private TextView tvTimer;
    private TextView tvVerticalTimer;
    private boolean running = false;
    private boolean firstLaunch = true;
    private boolean runningPaused = false, paused = false;
    private int seconds = 0, secondsPaused = 0;
    private TextView islandTimer;
    private View islandView;
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_main);
        addLog(
                new java.text.SimpleDateFormat("yyyy-MM-dd HH:mm:ss.SSS", java.util.Locale.getDefault())
                        .format(new java.util.Date()) + ": You created the app",
                (LinearLayout) findViewById(R.id.logsContainer),
                (ScrollView) findViewById(R.id.scrollableLogs)
        );
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });
        if (!android.provider.Settings.canDrawOverlays(this)) {
            Intent intent = new Intent(
                    android.provider.Settings.ACTION_MANAGE_OVERLAY_PERMISSION,
                    Uri.parse("package:" + getPackageName()));
            startActivity(intent);
        }
        islandView = LayoutInflater.from(this)
                .inflate(R.layout.hyper_island, null);
        islandTimer = islandView.findViewById(R.id.islandTimer);
        tvTimer = findViewById(R.id.tvTimer);
        tvVerticalTimer = findViewById(R.id.pausedTimer);
        runTimer();
        running = true;
        LinearLayout logsContainer = findViewById(R.id.logsContainer);
        ScrollView scrollableLogs = findViewById(R.id.scrollableLogs);
    }
    private void runTimer() {
        handler.post(new Runnable() {
            @Override
            public void run() {
                int hours = seconds / 3600;
                int minutes = (seconds % 3600) / 60;
                int secs = seconds % 60;
                int hoursPaused = secondsPaused / 3600;
                int minutesPaused = (secondsPaused % 3600) / 60;
                int secsPaused = secondsPaused % 60;
                String time = String.format(Locale.getDefault(),
                        "%02d:%02d:%02d", hours, minutes, secs);
                String timePaused = String.format(Locale.getDefault(),
                        "%02d:%02d:%02d", hoursPaused, minutesPaused, secsPaused);

                tvTimer.setText(time);
                tvVerticalTimer.setText(timePaused);
                if (paused && Settings.canDrawOverlays(MainActivity.this)) {
                    Intent intent = new Intent(MainActivity.this, HyperIslandService.class);
                    intent.putExtra("islandTimer", timePaused);
                    startService(intent);
                }
                if (runningPaused){
                    secondsPaused++;
                }
                if (running) {
                    seconds++;
                }

                handler.postDelayed(this, 1000);
            }
        });
    }
    private void addLog(String message, LinearLayout logsContainer, ScrollView scrollableLogs) {
        TextView logText = new TextView(this);
        logText.setText(message);
        logText.setTextSize(16f);
        logText.setTextColor(Color.BLACK);
        logText.setPadding(8, 4, 8, 4);

        logsContainer.addView(logText);

        scrollableLogs.post(() -> scrollableLogs.fullScroll(ScrollView.FOCUS_DOWN));
    }
    @Override
    protected  void onStart()
    {
        super.onStart();
        addLog(
                new java.text.SimpleDateFormat("yyyy-MM-dd HH:mm:ss.SSS", java.util.Locale.getDefault())
                        .format(new java.util.Date()) + ": You started the app",
                (LinearLayout) findViewById(R.id.logsContainer),
                (ScrollView) findViewById(R.id.scrollableLogs)
        );
    }

    @Override
    protected void onPause() {
        super.onPause();
        running = false;
        addLog(tvTimer.getText().toString() + ": You paused the app", findViewById(R.id.logsContainer), findViewById(R.id.scrollableLogs));
        runningPaused = true;
        paused = true;
    }

    @Override
    protected void onResume() {
        super.onResume();
        runningPaused = false;
        paused = false;
        if (!firstLaunch) {
            addLog(tvTimer.getText().toString() + ": You resumed the app",
                    findViewById(R.id.logsContainer),
                    findViewById(R.id.scrollableLogs));
            running = true;

        } else {
            firstLaunch = false;

        }

        stopService(new Intent(this, HyperIslandService.class));
    }
    @Override
    protected void onStop(){
        super.onStop();
        addLog(tvTimer.getText().toString() + ": You stopped the app", findViewById(R.id.logsContainer), findViewById(R.id.scrollableLogs));

        if (android.provider.Settings.canDrawOverlays(this)) {
            Intent intent = new Intent(this, HyperIslandService.class);
            intent.putExtra("island_text", "Paused time: ");
            startService(intent);
        }

    }
    @Override
    protected void onRestart(){
        super.onRestart();
        addLog(tvTimer.getText().toString() + ": You restarted the app", findViewById(R.id.logsContainer), findViewById(R.id.scrollableLogs));
    }
    @Override
    protected void onDestroy(){
        super.onDestroy();
        Toast.makeText(getApplicationContext(), "You destroyed the app", Toast.LENGTH_SHORT).show();
        stopService(new Intent(this, HyperIslandService.class));
    }
}