    package com.example.myapplicationtt.broadcastsExample;

    import android.annotation.SuppressLint;
    import android.app.Notification;
    import android.app.NotificationChannel;
    import android.app.NotificationManager;
    import android.app.Service;
    import android.bluetooth.BluetoothAdapter;
    import android.content.BroadcastReceiver;
    import android.content.Context;
    import android.content.Intent;
    import android.content.IntentFilter;
    import android.content.pm.PackageManager;
    import android.net.ConnectivityManager;
    import android.net.Network;
    import android.os.Build;
    import android.os.IBinder;
    import android.widget.Toast;

    import androidx.annotation.Nullable;
    import androidx.core.app.NotificationCompat;

    public class SystemBroadcastService extends Service {

        private int lastBatteryLevel = -1;
        private ConnectivityManager connectivityManager;

        private BroadcastReceiver systemReceiver = new BroadcastReceiver() {
            @Override
            public void onReceive(Context context, Intent intent) {
                String action = intent.getAction();
                if (action == null) return;

                // 🔵 Bluetooth
                if (BluetoothAdapter.ACTION_STATE_CHANGED.equals(action)) {
                    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S &&
                            checkSelfPermission(android.Manifest.permission.BLUETOOTH_CONNECT)
                                    != PackageManager.PERMISSION_GRANTED) return;

                    int state = intent.getIntExtra(BluetoothAdapter.EXTRA_STATE, BluetoothAdapter.ERROR);
                    if (state == BluetoothAdapter.STATE_ON)
                        Toast.makeText(context, "🔵 Bluetooth ON", Toast.LENGTH_SHORT).show();
                    else if (state == BluetoothAdapter.STATE_OFF)
                        Toast.makeText(context, "⚪ Bluetooth OFF", Toast.LENGTH_SHORT).show();
                }

                // 🔋 Battery % every 10%
                else if (Intent.ACTION_BATTERY_CHANGED.equals(action)) {
                    int level = intent.getIntExtra("level", -1);
                    int scale = intent.getIntExtra("scale", -1);
                    if (level == -1 || scale == -1) return;

                    int batteryPercent = (int) ((level / (float) scale) * 100);
                    if (batteryPercent % 10 == 0 && batteryPercent != lastBatteryLevel) {
                        lastBatteryLevel = batteryPercent;
                        Toast.makeText(context, "🔋 Battery: " + batteryPercent + "%", Toast.LENGTH_SHORT).show();
                    }
                }

                // 🔋 Battery LOW/OK
                else if (Intent.ACTION_BATTERY_LOW.equals(action))
                    Toast.makeText(context, "🔋 Battery Low! Please charge.", Toast.LENGTH_LONG).show();
                else if (Intent.ACTION_BATTERY_OKAY.equals(action))
                    Toast.makeText(context, "✅ Battery OK! You can unplug charger.", Toast.LENGTH_LONG).show();

                    // ✈️ Airplane Mode
                else if (Intent.ACTION_AIRPLANE_MODE_CHANGED.equals(action)) {
                    boolean isOn = intent.getBooleanExtra("state", false);
                    Toast.makeText(context,
                            isOn ? "✈️ Airplane Mode ON" : "🌐 Airplane Mode OFF",
                            Toast.LENGTH_LONG).show();
                }

                // 🔓 Screen ON / 🔒 Screen OFF
                else if (Intent.ACTION_SCREEN_ON.equals(action))
                    Toast.makeText(context, "🔓 Screen ON", Toast.LENGTH_SHORT).show();
                else if (Intent.ACTION_SCREEN_OFF.equals(action))
                    Toast.makeText(context, "🔒 Screen OFF", Toast.LENGTH_SHORT).show();
            }
        };

        // 🌍 Internet callback
        private ConnectivityManager.NetworkCallback networkCallback = new ConnectivityManager.NetworkCallback() {
            @Override
            public void onAvailable(Network network) {
                runOnUiThread(() ->
                        Toast.makeText(SystemBroadcastService.this, "🌍 Internet Connected", Toast.LENGTH_SHORT).show());
            }

            @Override
            public void onLost(Network network) {
                runOnUiThread(() ->
                        Toast.makeText(SystemBroadcastService.this, "❌ No Internet Connection", Toast.LENGTH_LONG).show());
            }
        };

        @SuppressLint("ForegroundServiceType")
        @Override
        public void onCreate() {
            super.onCreate();

            // 1️⃣ Start Foreground Notification
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                String channelId = "system_broadcast_service";
                NotificationChannel channel = new NotificationChannel(channelId,
                        "System Broadcast Service",
                        NotificationManager.IMPORTANCE_LOW);
                NotificationManager manager = getSystemService(NotificationManager.class);
                if (manager != null) manager.createNotificationChannel(channel);

                Notification notification = new NotificationCompat.Builder(this, channelId)
                        .setContentTitle("System Broadcast Listener")
                        .setContentText("Listening to Bluetooth, Battery, Network & Screen")
                        .setSmallIcon(android.R.drawable.ic_dialog_info)
                        .build();
                startForeground(1, notification);
            }

            // 2️⃣ Register Broadcast Receiver
            IntentFilter filter = new IntentFilter();
            filter.addAction(BluetoothAdapter.ACTION_STATE_CHANGED);
            filter.addAction(Intent.ACTION_BATTERY_CHANGED);
            filter.addAction(Intent.ACTION_BATTERY_LOW);
            filter.addAction(Intent.ACTION_BATTERY_OKAY);
            filter.addAction(Intent.ACTION_AIRPLANE_MODE_CHANGED);
            filter.addAction(Intent.ACTION_SCREEN_ON);
            filter.addAction(Intent.ACTION_SCREEN_OFF);
            registerReceiver(systemReceiver, filter);

            // 3️⃣ Register Internet Callback
            connectivityManager = (ConnectivityManager) getSystemService(Context.CONNECTIVITY_SERVICE);
            connectivityManager.registerDefaultNetworkCallback(networkCallback);
        }

        @Override
        public void onDestroy() {
            super.onDestroy();
            unregisterReceiver(systemReceiver);
            connectivityManager.unregisterNetworkCallback(networkCallback);
        }

        @Nullable
        @Override
        public IBinder onBind(Intent intent) {
            return null;
        }

        private void runOnUiThread(Runnable r) {
            new android.os.Handler(getMainLooper()).post(r);
        }
    }
