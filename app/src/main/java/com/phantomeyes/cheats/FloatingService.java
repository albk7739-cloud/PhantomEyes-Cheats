
package com.phantomeyes.cheats;

import android.app.Service;
import android.content.Intent;
import android.graphics.PixelFormat;
import android.os.IBinder;
import android.view.Gravity;
import android.view.LayoutInflater;
import android.view.MotionEvent;
import android.view.View;
import android.view.WindowManager;
import android.widget.CheckBox;
import android.widget.SeekBar;
import android.widget.TextView;
import android.widget.Toast;

public class FloatingService extends Service {

    private WindowManager windowManager;
    private View floatingBall;
    private View menuPanel;
    private View fovCircle;
    private WindowManager.LayoutParams menuParams;
    private boolean isExpanded = false;

    @Override
    public IBinder onBind(Intent intent) {
        return null;
    }

    @Override
    public void onCreate() {
        super.onCreate();

        windowManager = (WindowManager) getSystemService(WINDOW_SERVICE);

        TextView ball = new TextView(this);
        ball.setText("PhantomEyes");
        ball.setTextColor(0xFF00FF00);
        ball.setBackgroundColor(0xFF222222);
        ball.setPadding(20, 15, 20, 15);
        ball.setGravity(Gravity.CENTER);
        floatingBall = ball;

        WindowManager.LayoutParams ballParams =
                new WindowManager.LayoutParams(
                        WindowManager.LayoutParams.WRAP_CONTENT,
                        WindowManager.LayoutParams.WRAP_CONTENT,
                        WindowManager.LayoutParams.TYPE_APPLICATION_OVERLAY,
                        WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE,
                        PixelFormat.TRANSLUCENT
                );

        ballParams.gravity = Gravity.TOP | Gravity.START;
        ballParams.x = 100;
        ballParams.y = 100;

        menuPanel = LayoutInflater.from(this)
                .inflate(R.layout.menu_layout, null);

        menuParams = new WindowManager.LayoutParams(
                WindowManager.LayoutParams.WRAP_CONTENT,
                WindowManager.LayoutParams.WRAP_CONTENT,
                WindowManager.LayoutParams.TYPE_APPLICATION_OVERLAY,
                WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE,
                PixelFormat.TRANSLUCENT
        );

        menuParams.gravity = Gravity.TOP | Gravity.START;
        menuParams.x = 100;
        menuParams.y = 100;

        fovCircle = new View(this);
        fovCircle.setBackgroundColor(0x4400FF00);

        WindowManager.LayoutParams fovParams =
                new WindowManager.LayoutParams(
                        200, 200,
                        WindowManager.LayoutParams.TYPE_APPLICATION_OVERLAY,
                        WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE
                                | WindowManager.LayoutParams.FLAG_NOT_TOUCHABLE,
                        PixelFormat.TRANSLUCENT
                );

        fovParams.gravity = Gravity.CENTER;

        windowManager.addView(floatingBall, ballParams);
        windowManager.addView(fovCircle, fovParams);
        fovCircle.setVisibility(View.GONE);

        setupTouchListener(floatingBall, ballParams);

        floatingBall.setOnClickListener(v -> {
            if (!isExpanded) {
                windowManager.addView(menuPanel, menuParams);
                floatingBall.setVisibility(View.GONE);
                isExpanded = true;
            }
        });

        SeekBar sbFov = menuPanel.findViewById(R.id.sb_fov);
        TextView tvFov = menuPanel.findViewById(R.id.tv_fov_val);
        CheckBox cbViewFov = menuPanel.findViewById(R.id.cb_viewfov);

        sbFov.setOnSeekBarChangeListener(
                new SeekBar.OnSeekBarChangeListener() {
                    @Override
                    public void onProgressChanged(
                            SeekBar seekBar, int progress, boolean fromUser) {
                        tvFov.setText("FOV: " + progress + "%");
                        int size = Math.max(1, progress * 5);
                        fovParams.width = size;
                        fovParams.height = size;
                        windowManager.updateViewLayout(fovCircle, fovParams);
                    }

                    @Override
                    public void onStartTrackingTouch(SeekBar seekBar) {}

                    @Override
                    public void onStopTrackingTouch(SeekBar seekBar) {}
                }
        );

        cbViewFov.setOnCheckedChangeListener((button, checked) ->
                fovCircle.setVisibility(checked ? View.VISIBLE : View.GONE));

        menuPanel.findViewById(R.id.btn_inject).setOnClickListener(v -> {
            Toast.makeText(this, "Menu ativado!", Toast.LENGTH_SHORT).show();
            launchFreeFire();
        });

        menuPanel.setOnLongClickListener(v -> {
            windowManager.removeView(menuPanel);
            floatingBall.setVisibility(View.VISIBLE);
            isExpanded = false;
            return true;
        });
    }

    private void setupTouchListener(
            View view, WindowManager.LayoutParams params) {

        view.setOnTouchListener(new View.OnTouchListener() {
            private int initialX, initialY;
            private float startX, startY;

            @Override
            public boolean onTouch(View v, MotionEvent event) {
                switch (event.getAction()) {
                    case MotionEvent.ACTION_DOWN:
                        initialX = params.x;
                        initialY = params.y;
                        startX = event.getRawX();
                        startY = event.getRawY();
                        return false;

                    case MotionEvent.ACTION_MOVE:
                        params.x = initialX + (int) (event.getRawX() - startX);
                        params.y = initialY + (int) (event.getRawY() - startY);
                        windowManager.updateViewLayout(view, params);
                        return true;
                }
                return false;
            }
        });
    }

    private void launchFreeFire() {
        Intent intent = getPackageManager()
                .getLaunchIntentForPackage("com.dts.freefireth");

        if (intent != null) {
            intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
            startActivity(intent);
        } else {
            Toast.makeText(this, "Free Fire não instalado!",
                    Toast.LENGTH_SHORT).show();
        }
    }

    @Override
    public void onDestroy() {
        super.onDestroy();

        if (windowManager != null) {
            if (floatingBall != null) windowManager.removeView(floatingBall);
            if (menuPanel != null && isExpanded) windowManager.removeView(menuPanel);
            if (fovCircle != null) windowManager.removeView(fovCircle);
        }
    }
}
