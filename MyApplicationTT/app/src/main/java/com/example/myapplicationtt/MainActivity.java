package com.example.myapplicationtt;

import android.content.Intent;
import android.os.Build;
import android.os.Bundle;
import androidx.appcompat.app.AppCompatActivity;

import com.example.myapplicationtt.broadcastsExample.SystemBroadcastService;
import com.example.myapplicationtt.layouts.HomeActivity;
import com.example.myapplicationtt.layouts2.HomeActivity2;
import com.example.myapplicationtt.testActivity.FormActivityUpdated;
import com.example.myapplicationtt.testActivity.TestActivity;
import com.example.myapplicationtt.testActivity.TestFormActivity;
import com.example.myapplicationtt.testActivity.TostExampleActivity;
import com.example.myapplicationtt.testActivity.UserListActivity;
import com.example.myapplicationtt.testActivity.UserListActivityUpdated;

public class MainActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        Intent serviceIntent = new Intent(this, SystemBroadcastService.class);
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            startForegroundService(serviceIntent);
        } else {
            startService(serviceIntent);
        }


        // Grid 1 → Toast Example
        findViewById(R.id.grid1).setOnClickListener(v ->
                startActivity(new Intent(this, TostExampleActivity.class)));

        // Grid 2 → Test Activity
        findViewById(R.id.grid2).setOnClickListener(v ->
                startActivity(new Intent(this, TestActivity.class)));

        // Grid 3 → Home Activity 1
        findViewById(R.id.grid3).setOnClickListener(v ->
                startActivity(new Intent(this, HomeActivity.class)));

        // Grid 4 → Home Activity 2
        findViewById(R.id.grid4).setOnClickListener(v ->
                startActivity(new Intent(this, HomeActivity2.class)));

        // Grid 5 → Form Activity
        findViewById(R.id.grid5).setOnClickListener(v ->
                startActivity(new Intent(this, TestFormActivity.class)));

        // Grid 6 → Form With Image
        findViewById(R.id.grid6).setOnClickListener(v ->
                startActivity(new Intent(this, UserListActivity.class)));

        // Grid 5 → Form Activity
        findViewById(R.id.grid7).setOnClickListener(v ->
                startActivity(new Intent(this, FormActivityUpdated.class)));

        // Grid 6 → Form With Image
        findViewById(R.id.grid8).setOnClickListener(v ->
                startActivity(new Intent(this, UserListActivityUpdated.class)));
    }
}
