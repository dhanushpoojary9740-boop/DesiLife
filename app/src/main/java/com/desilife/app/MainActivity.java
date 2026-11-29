package com.desilife.app;

import android.app.Activity;
import android.os.Bundle;
import com.desilife.app.ui.DesiShellController;

public class MainActivity extends Activity {

    private DesiShellController shell;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        shell = new DesiShellController(this);
        shell.onCreate();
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

    // Preserved for legacy Java managers (AssetsManager, FamilyManager, SocialManager)
    public void showDashboard() {
        if (shell != null) {
            shell.returnToShell();
        }
    }
}
