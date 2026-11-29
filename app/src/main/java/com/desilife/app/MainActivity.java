package com.desilife.app;

import android.app.Activity;
import android.graphics.Color;
import android.os.Build;
import android.os.Bundle;
import android.view.MotionEvent;
import android.view.View;
import android.view.ViewGroup;
import android.widget.FrameLayout;
import com.desilife.app.ui.DesiShellController;

public class MainActivity extends Activity {

    private DesiShellController shell;
    private boolean settingKotlinShellView = false;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        shell = new DesiShellController(this);
        shell.onCreate();
    }

    @Override
    public boolean dispatchTouchEvent(MotionEvent ev) {
        if (shell != null && ev != null && ev.getActionMasked() == MotionEvent.ACTION_DOWN) {
            shell.onScreenTouch(ev.getRawX(), ev.getRawY());
        }
        return super.dispatchTouchEvent(ev);
    }

    public void setShellContentView(View view) {
        settingKotlinShellView = true;
        try {
            super.setContentView(view);
        } finally {
            settingKotlinShellView = false;
        }
    }

    @Override
    public void setContentView(View view) {
        if (settingKotlinShellView || view == null) {
            super.setContentView(view);
            return;
        }
        // Automatically protect legacy Java manager screens from overlapping the status/nav bar
        FrameLayout safeWrapper = new FrameLayout(this);
        safeWrapper.setBackgroundColor(Color.parseColor("#081311"));
        safeWrapper.addView(view, new FrameLayout.LayoutParams(
            ViewGroup.LayoutParams.MATCH_PARENT,
            ViewGroup.LayoutParams.MATCH_PARENT
        ));
        if (Build.VERSION.SDK_INT >= 21) {
            safeWrapper.setOnApplyWindowInsetsListener((v, insets) -> {
                int top = insets.getSystemWindowInsetTop();
                int bottom = insets.getSystemWindowInsetBottom();
                v.setPadding(0, top, 0, bottom);
                return insets;
            });
        }
        super.setContentView(safeWrapper);
        if (Build.VERSION.SDK_INT >= 20) {
            safeWrapper.requestApplyInsets();
        }
    }

    @Override
    public void recreate() {
        if (shell != null) {
            runOnUiThread(() -> shell.returnToShell());
            return;
        }
        super.recreate();
    }

    @Override
    protected void onResume() {
        super.onResume();
        if (shell != null) {
            shell.onResume();
        }
    }

    @Override
    protected void onPause() {
        if (shell != null) {
            shell.onPause();
        }
        super.onPause();
    }

    @Override
    protected void onDestroy() {
        if (shell != null) {
            shell.onDestroy();
        }
        super.onDestroy();
    }

    @Override
    public void onBackPressed() {
        if (shell != null && shell.handleBackPress()) {
            return;
        }
        super.onBackPressed();
    }

    public void showDashboard() {
        if (shell != null) {
            runOnUiThread(() -> shell.returnToShell());
        }
    }
}
