
package com.example.practic_4_rustimov;

import android.Manifest;
import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.app.PendingIntent;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.os.Build;
import android.os.Bundle;
import android.view.Gravity;
import android.view.View;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.constraintlayout.widget.ConstraintLayout;
import androidx.core.app.ActivityCompat;
import androidx.core.app.NotificationCompat;
import androidx.core.app.NotificationManagerCompat;

public class MainActivity extends AppCompatActivity {

    Button buttonMorning, buttonDay, buttonEvening, buttonNight;
    ImageView imageDay, imageEvening, imageNight;
    ConstraintLayout layoutMorning;

    private int currentLocation = 0;
    private static final String CHANNEL_ID = "kitten_channel";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        View root = findViewById(R.id.main);
        androidx.core.view.ViewCompat.setOnApplyWindowInsetsListener(root, (v, insets) -> {
            androidx.core.graphics.Insets bars = insets.getInsets(androidx.core.view.WindowInsetsCompat.Type.systemBars());
            v.setPadding(bars.left, bars.top, bars.right, bars.bottom);
            return insets;
        });
        androidx.core.view.ViewCompat.requestApplyInsets(root);
        createNotificationChannel();

        if (Build.VERSION.SDK_INT >= 33 &&
                checkSelfPermission(Manifest.permission.POST_NOTIFICATIONS)
                        != PackageManager.PERMISSION_GRANTED) {
            requestPermissions(
                    new String[]{Manifest.permission.POST_NOTIFICATIONS}, 1);
        }

        buttonMorning = findViewById(R.id.buttonMorning);
        buttonDay = findViewById(R.id.buttonDay);
        buttonEvening = findViewById(R.id.buttonEvening);
        buttonNight = findViewById(R.id.buttonNight);

        layoutMorning = findViewById(R.id.layoutMorning);
        imageDay = findViewById(R.id.imageDay);
        imageEvening = findViewById(R.id.imageEvening);
        imageNight = findViewById(R.id.imageNight);

        buttonMorning.setOnClickListener(v -> {
            showLocation(0);
            showNotification("Утро",
                    "Пора покормить котёнка",
                    R.drawable.cleaning, 1);
        });

        buttonDay.setOnClickListener(v -> {
            showLocation(1);
            showNotification("День",
                    "Поиграй с котёнком",
                    R.drawable.rose, 2);
        });

        buttonEvening.setOnClickListener(v -> {
            showLocation(2);
            showNotification("Вечер",
                    "Налей котёнку свежую воду",
                    R.drawable.home, 3);
        });

        buttonNight.setOnClickListener(v -> {
            showLocation(3);
            showNotification("Ночь",
                    "Пора спать. Выключи свет",
                    R.drawable.sunset, 4);
        });
        showLocation(savedInstanceState != null ? savedInstanceState.getInt("location", 0) : getIntent().getIntExtra("location", 0));
    }

    @Override
    protected void onSaveInstanceState(Bundle state) {
        state.putInt("location", currentLocation);
        super.onSaveInstanceState(state);
    }
    @Override
    protected void onNewIntent(Intent intent) {
        super.onNewIntent(intent);
        setIntent(intent);
        showLocation(intent.getIntExtra("location", 0));
    }
    private void showLocation(int location) {
        currentLocation = Math.max(0, Math.min(3, location));
        location = currentLocation;
        layoutMorning.setVisibility(View.INVISIBLE);
        imageDay.setVisibility(View.INVISIBLE);
        imageEvening.setVisibility(View.INVISIBLE);
        imageNight.setVisibility(View.INVISIBLE);

        switch (location) {
            case 0:
                layoutMorning.setVisibility(View.VISIBLE);
                break;
            case 1:
                imageDay.setVisibility(View.VISIBLE);
                break;
            case 2:
                imageEvening.setVisibility(View.VISIBLE);
                break;
            case 3:
                imageNight.setVisibility(View.VISIBLE);
                break;
        }
    }

    public void onPrinceClick(View view) {
        Toast toast = Toast.makeText(getApplicationContext(),
                "Это котёнок Барсик. Он любит играть и спать", Toast.LENGTH_LONG);
        toast.setGravity(Gravity.BOTTOM, 0, 0);
        toast.show();
    }

    public void onPlanetClick(View view) {
        Toast.makeText(getApplicationContext(),
                "Здесь завтрак Барсика",
                Toast.LENGTH_LONG).show();
    }

    public void onVolcanoClick(View view) {
        Toast.makeText(getApplicationContext(),
                "У Барсика всегда должна быть свежая вода",
                Toast.LENGTH_LONG).show();
    }

    public void onRoseClick(View view) {
        Toast.makeText(getApplicationContext(),
                "Любимая игрушка Барсика",
                Toast.LENGTH_LONG).show();
    }

    public void onBreakfastClick(View view) {
        Toast.makeText(getApplicationContext(),
                "Здесь Барсик отдыхает после игр",
                Toast.LENGTH_LONG).show();
    }

    private void createNotificationChannel() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            NotificationChannel channel = new NotificationChannel(
                    CHANNEL_ID,
                    "Забота о котёнке",
                    NotificationManager.IMPORTANCE_HIGH
            );

            channel.setDescription("Напоминания на каждый период дня");
            channel.enableVibration(true);
            channel.setLockscreenVisibility(
                    NotificationCompat.VISIBILITY_PUBLIC);

            NotificationManager manager =
                    getSystemService(NotificationManager.class);
            manager.createNotificationChannel(channel);
        }
    }

    private void showNotification(String title, String message,
                                  int icon, int id) {

        if (Build.VERSION.SDK_INT >= 33 &&
                ActivityCompat.checkSelfPermission(this,
                        Manifest.permission.POST_NOTIFICATIONS)
                        != PackageManager.PERMISSION_GRANTED) {
            return;
        }

        Intent intent = new Intent(this, MainActivity.class);
        intent.putExtra("location", id - 1);
        intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_SINGLE_TOP);

        PendingIntent pendingIntent = PendingIntent.getActivity(
                this, id, intent,
                PendingIntent.FLAG_UPDATE_CURRENT |
                        PendingIntent.FLAG_IMMUTABLE
        );

        NotificationCompat.Builder builder =
                new NotificationCompat.Builder(this, CHANNEL_ID)
                        .setSmallIcon(icon)
                        .setContentTitle(title)
                        .setContentText(message)
                        .setPriority(NotificationCompat.PRIORITY_HIGH)
                        .setVisibility(NotificationCompat.VISIBILITY_PUBLIC)
                        .setDefaults(NotificationCompat.DEFAULT_ALL)
                        .setAutoCancel(true)
                        .setContentIntent(pendingIntent);

        NotificationManagerCompat.from(this).notify(id, builder.build());
    }
}
