package io.github.abhishekkaisar.glassos;

import android.app.Activity;
import android.app.Application;
import android.content.ContentProvider;
import android.content.ContentValues;
import android.database.Cursor;
import android.media.MediaPlayer;
import android.net.Uri;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import java.io.File;

public class HomeMusic extends ContentProvider implements Application.ActivityLifecycleCallbacks {
    private MediaPlayer player;
    private Activity home;
    private final Handler handler = new Handler(Looper.getMainLooper());
    private final Runnable keepPlaying = new Runnable() {
        @Override public void run() {
            if (home == null) return;
            try {
                if (player == null) {
                    File f = new File(home.getExternalFilesDir(null), "home_music.mp3");
                    player = MediaPlayer.create(home.getApplicationContext(), Uri.fromFile(f));
                    if (player != null) {
                        player.setLooping(true);
                        player.setVolume(0.4f, 0.4f);
                    }
                }
                if (player != null && !player.isPlaying()) player.start();
            } catch (Exception e) {
                if (player != null) player.release();
                player = null;
            }
            handler.postDelayed(this, 3000);
        }
    };

    @Override public boolean onCreate() {
        ((Application) getContext().getApplicationContext()).registerActivityLifecycleCallbacks(this);
        return true;
    }
    @Override public void onActivityResumed(Activity a) {
        if (!a.getClass().getSimpleName().equals("MainActivity")) return;
        home = a;
        handler.removeCallbacks(keepPlaying);
        handler.post(keepPlaying);
    }
    @Override public void onActivityPaused(Activity a) {
        if (!a.getClass().getSimpleName().equals("MainActivity")) return;
        home = null;
        handler.removeCallbacks(keepPlaying);
        if (player != null && player.isPlaying()) player.pause();
    }
    @Override public void onActivityCreated(Activity a, Bundle b) {}
    @Override public void onActivityStarted(Activity a) {}
    @Override public void onActivityStopped(Activity a) {}
    @Override public void onActivitySaveInstanceState(Activity a, Bundle b) {}
    @Override public void onActivityDestroyed(Activity a) {}
    @Override public Cursor query(Uri u, String[] p, String s, String[] a, String o) { return null; }
    @Override public String getType(Uri u) { return null; }
    @Override public Uri insert(Uri u, ContentValues v) { return null; }
    @Override public int delete(Uri u, String s, String[] a) { return 0; }
    @Override public int update(Uri u, ContentValues v, String s, String[] a) { return 0; }
}
