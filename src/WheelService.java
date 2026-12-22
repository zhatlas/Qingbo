package local.han.qingbo;

import android.app.*;
import android.content.*;
import android.content.res.Configuration;
import android.media.AudioManager;
import android.os.*;
import android.view.KeyEvent;

public final class WheelService extends Service {
    private static final String VOLUME = "android.media.VOLUME_CHANGED_ACTION";
    private static final String MUTE = "android.media.STREAM_MUTE_CHANGED_ACTION";
    private static final String CHANNEL = "gesture";
    static final String INTERVAL = "interval_ms";
    private Gesture gesture;
    private final Handler handler = new Handler(Looper.getMainLooper());
    private AudioManager audio;
    private boolean registered, resumeAllowed;
    private int expectedVolume;
    static boolean running;
    static int error;
    static Runnable onChange;

    static SharedPreferences prefs(Context c) {
        return c.getSharedPreferences("wheel", MODE_PRIVATE);
    }

    static int interval(Context c) {
        return prefs(c).getInt(INTERVAL, Gesture.DEFAULT_MS);
    }

    static void refresh() {
        if (onChange != null) onChange.run();
    }

    static void start(Context context) {
        error = 0;
        try {
            context.startForegroundService(new Intent(context, WheelService.class));
        } catch (IllegalStateException | SecurityException blocked) {
            error = R.string.startup_error;
            refresh();
        }
    }

    @Override public void onCreate() {
        super.onCreate();
        audio = getSystemService(AudioManager.class);
        showNotification();
    }

    @Override public void onConfigurationChanged(Configuration config) {
        super.onConfigurationChanged(config);
        if (running) showNotification();
    }

    private void showNotification() {
        NotificationManager manager = getSystemService(NotificationManager.class);
        manager.createNotificationChannel(new NotificationChannel(CHANNEL, getString(R.string.channel),
                NotificationManager.IMPORTANCE_LOW));
        PendingIntent open = PendingIntent.getActivity(this, 0, new Intent(this, MainActivity.class),
                PendingIntent.FLAG_IMMUTABLE);
        startForeground(1, new Notification.Builder(this, CHANNEL)
                .setSmallIcon(R.drawable.notification)
                .setContentTitle(getString(R.string.notification_title))
                .setContentText(getString(R.string.notification_text))
                .setOngoing(true).setContentIntent(open).build());
    }

    @Override public int onStartCommand(Intent intent, int flags, int id) {
        if (!prefs(this).getBoolean("enabled", false)) {
            stopSelf();
            return START_NOT_STICKY;
        }
        if (!registered) {
            gesture = new Gesture(interval(this));
            IntentFilter filter = new IntentFilter(VOLUME);
            filter.addAction(MUTE);
            try {
                if (Build.VERSION.SDK_INT >= 33) registerReceiver(receiver, filter, RECEIVER_NOT_EXPORTED);
                else registerReceiver(receiver, filter);
                registered = true;
            } catch (SecurityException blocked) {
                error = R.string.volume_error;
                prefs(this).edit().putBoolean("enabled", false).apply();
                stopSelf();
                return START_NOT_STICKY;
            }
        }
        running = true;
        refresh();
        return START_STICKY;
    }

    private final BroadcastReceiver receiver = new BroadcastReceiver() {
        @Override public void onReceive(Context c, Intent i) {
            int stream = i.getIntExtra("android.media.EXTRA_VOLUME_STREAM_TYPE", -1);
            if (stream != AudioManager.STREAM_MUSIC || !prefs(c).getBoolean("enabled", false)) return;
            handler.removeCallbacks(confirm);
            if (MUTE.equals(i.getAction())) {
                gesture.reset();
                return;
            }
            if (!VOLUME.equals(i.getAction())) return;
            int from = i.getIntExtra("android.media.EXTRA_PREV_VOLUME_STREAM_VALUE", -1);
            int to = i.getIntExtra("android.media.EXTRA_VOLUME_STREAM_VALUE", -1);
            if (gesture.change(stream, from, to, SystemClock.elapsedRealtime(),
                    audio.getMode() == AudioManager.MODE_NORMAL)) {
                expectedVolume = to;
                handler.postDelayed(confirm, 180);
            }
        }
    };

    // A third movement cancels the pending action. Never wake an idle player on first use.
    private final Runnable confirm = new Runnable() {
        @Override public void run() {
            if (!prefs(WheelService.this).getBoolean("enabled", false)
                    || audio.getMode() != AudioManager.MODE_NORMAL
                    || audio.isStreamMute(AudioManager.STREAM_MUSIC)
                    || audio.getStreamVolume(AudioManager.STREAM_MUSIC) != expectedVolume) return;
            boolean playing = audio.isMusicActive();
            if (!playing && !resumeAllowed) return;
            long now = SystemClock.uptimeMillis();
            int key = KeyEvent.KEYCODE_MEDIA_PLAY_PAUSE;
            try {
                audio.dispatchMediaKeyEvent(new KeyEvent(now, now, KeyEvent.ACTION_DOWN, key, 0));
                audio.dispatchMediaKeyEvent(new KeyEvent(now, now, KeyEvent.ACTION_UP, key, 0));
                resumeAllowed = playing;
            } catch (SecurityException denied) {
                error = R.string.media_error;
                prefs(WheelService.this).edit().putBoolean("enabled", false).apply();
                stopSelf();
            }
        }
    };

    @Override public void onDestroy() {
        handler.removeCallbacks(confirm);
        if (registered) unregisterReceiver(receiver);
        running = false;
        stopForeground(STOP_FOREGROUND_REMOVE);
        refresh();
        super.onDestroy();
    }

    @Override public IBinder onBind(Intent intent) { return null; }
}
