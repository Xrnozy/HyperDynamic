package com.example.hyperdynamic;


import android.app.Service;
import android.content.Intent;
import android.graphics.PixelFormat;
import android.os.Build;
import android.os.IBinder;
import android.view.Gravity;
import android.view.LayoutInflater;
import android.view.View;
import android.view.WindowManager;
import android.widget.TextView;

public class HyperIslandService extends Service {

    private WindowManager windowManager;
    private View islandView;
    private static TextView islandTimer;

    @Override
    public void onCreate() {
        super.onCreate();

        windowManager = (WindowManager) getSystemService(WINDOW_SERVICE);

        islandView = LayoutInflater.from(this)
                .inflate(R.layout.hyper_island, null);
        islandTimer = islandView.findViewById(R.id.islandTimer);
        int layoutType;

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            layoutType = WindowManager.LayoutParams.TYPE_APPLICATION_OVERLAY;
        } else {
            layoutType = WindowManager.LayoutParams.TYPE_PHONE;
        }

        WindowManager.LayoutParams params =
                new WindowManager.LayoutParams(
                        800,
                        150,
                        layoutType,
                        WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE,
                        PixelFormat.TRANSLUCENT
                );

        params.gravity = Gravity.TOP | Gravity.CENTER_HORIZONTAL;
        params.y = 100;

        windowManager.addView(islandView, params);
        islandView.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Intent intent = new Intent(HyperIslandService.this, MainActivity.class);
                intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
                intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP);
                intent.addFlags(Intent.FLAG_ACTIVITY_SINGLE_TOP);

                startActivity(intent);
            }
        });
    }

    @Override
    public void onDestroy() {
        super.onDestroy();
        if (islandView != null) {
            windowManager.removeView(islandView);
        }
    }

    @Override
    public IBinder onBind(Intent intent) {
        return null;
    }
    @Override
    public int onStartCommand(Intent intent, int flags, int startId) {
        if (intent != null && islandTimer != null && intent.hasExtra("islandTimer")) {
            String text = intent.getStringExtra("island_text");
            String islandTimer = intent.getStringExtra("islandTimer");
            TextView tvIslandTimer = islandView.findViewById(R.id.islandTimer);
            tvIslandTimer.setText(islandTimer);
        }
        if (intent != null && intent.hasExtra("island_text")) {
            String text = intent.getStringExtra("island_text");
            TextView tvIsland = islandView.findViewById(R.id.island);
            tvIsland.setText(text);
        }
        return START_STICKY;
    }

}