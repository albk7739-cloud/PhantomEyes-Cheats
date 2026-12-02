
package com.phantomeyes.cheats;

import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.provider.Settings;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;

public class MainActivity extends AppCompatActivity {
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        if (!hasRootAccess()) {
            Toast.makeText(this, "Acesso Root Necessário para usar o PhantomEyes!", Toast.LENGTH_LONG).show();
            finish();
            return;
        }

        if (!Settings.canDrawOverlays(this)) {
            Intent intent = new Intent(Settings.ACTION_MANAGE_OVERLAY_PERMISSION,
                    Uri.parse("package:" + getPackageName()));
            startActivityForResult(intent, 123);
        } else {
            startFloatingService();
        }
    }

    private void startFloatingService() {
        startService(new Intent(this, FloatingService.class));
        finish();
    }

    @Override
    protected void onActivityResult(int requestCode, int resultCode, Intent data) {
        super.onActivityResult(requestCode, resultCode, data);
        if (requestCode == 123 && Settings.canDrawOverlays(this)) {
            startFloatingService();
        }
    }

    private boolean hasRootAccess() {
        try {
            Process process = Runtime.getRuntime().exec("su");
            if (process == null) return false;
            process.destroy();
            return true;
        } catch (Exception e) {
            return false;
        }
    }
}
