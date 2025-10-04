package com.example.a2022_271501.views;

import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.os.Handler;

import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;
import com.example.a2022_271501.R;

public class SplashActivity extends AppCompatActivity {

    private static final int SPLASH_DELAY = 2000; // 2 sekunde
    public static final String PREFS_NAME = "UserPrefs";
    public static final String KEY_USER_LOGGED_IN = "isLoggedIn";
    public static final String KEY_USER_ID = "userId";

    @Override
    protected void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_splash);

        new Handler().postDelayed(() -> checkLoginStatus(), SPLASH_DELAY);
    }

    private void checkLoginStatus() {
        SharedPreferences preferences = getSharedPreferences(PREFS_NAME, MODE_PRIVATE);
        boolean isLoggedIn = preferences.getBoolean(KEY_USER_LOGGED_IN, false);
        int userId = preferences.getInt(KEY_USER_ID, 0);

        Intent intent;
        if (isLoggedIn && userId != 0) {

            intent = new Intent(SplashActivity.this, MainActivity.class);
            intent.putExtra("id", userId);
        } else {

            intent = new Intent(SplashActivity.this, MainActivity.class);
        }

        startActivity(intent);
        finish();
    }
}
