package com.juns.musicplayer.service;

import android.app.Notification;
import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.app.PendingIntent;
import android.app.Service;
import android.content.Intent;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.media.MediaPlayer;
import android.os.Binder;
import android.os.Build;
import android.os.IBinder;
import android.os.PowerManager;
import android.util.Log;
import androidx.core.app.NotificationCompat;
import com.juns.musicplayer.MainActivity;
import com.juns.musicplayer.R;
import com.juns.musicplayer.model.Music;
import com.juns.musicplayer.utils.StorageUtil;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import java.util.Random;

public class MusicService extends Service implements
        MediaPlayer.OnPreparedListener,
        MediaPlayer.OnCompletionListener {

    private static final String TAG = "MusicService";
    private static final String CHANNEL_ID = "music_channel";
    private static final int NOTIFICATION_ID = 1;

    private MediaPlayer mediaPlayer;
    private List<Music> musicList = new ArrayList<>();
    private int currentPosition = -1;
    private boolean isShuffle = false;
    private int repeatMode = 0;
    private StorageUtil storageUtil;

    private final IBinder binder = new MusicBinder();

    public class MusicBinder extends Binder {
        public MusicService getService() {
            return MusicService.this;
        }
    }

    @Override
    public void onCreate() {
        super.onCreate();
        Log.d(TAG, "Service onCreate");

        storageUtil = new StorageUtil(this);
        initMediaPlayer();
        loadSettings();
        createNotificationChannel();
    }

    private void initMediaPlayer() {
        mediaPlayer = new MediaPlayer();
        mediaPlayer.setWakeMode(getApplicationContext(), PowerManager.PARTIAL_WAKE_LOCK);
        mediaPlayer.setAudioStreamType(android.media.AudioManager.STREAM_MUSIC);
        mediaPlayer.setOnPreparedListener(this);
        mediaPlayer.setOnCompletionListener(this);
    }

    private void createNotificationChannel() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            NotificationChannel channel = new NotificationChannel(
                    CHANNEL_ID,
                    "音乐播放",
                    NotificationManager.IMPORTANCE_LOW
            );
            channel.setDescription("音乐播放控制");
            NotificationManager manager = getSystemService(NotificationManager.class);
            manager.createNotificationChannel(channel);
        }
    }

    private void loadSettings() {
        currentPosition = storageUtil.loadAudioIndex();
        repeatMode = storageUtil.loadRepeatMode();
        isShuffle = storageUtil.loadShuffleMode();
    }

    @Override
    public int onStartCommand(Intent intent, int flags, int startId) {
        if (intent != null) {
            String action = intent.getAction();
            if (action != null) {
                handleAction(action);
            }
        }
        return START_STICKY;
    }

    private void handleAction(String action) {
        switch (action) {
            case "com.musicplayer.ACTION_PLAY":
                playPause();
                break;
            case "com.musicplayer.ACTION_NEXT":
                playNext();
                break;
            case "com.musicplayer.ACTION_PREVIOUS":
                playPrevious();
                break;
            case "com.musicplayer.ACTION_CLOSE":
                stopSelf();
                break;
        }
    }

    @Override
    public IBinder onBind(Intent intent) {
        return binder;
    }

    public void setMusicList(List<Music> musicList) {
        this.musicList = musicList;
    }

    public void playMusic(int position) {
        if (musicList == null || musicList.isEmpty()) {
            Log.e(TAG, "音乐列表为空");
            return;
        }

        if (position < 0 || position >= musicList.size()) {
            position = 0;
        }

        currentPosition = position;
        storageUtil.storeAudioIndex(position);

        Music music = musicList.get(position);
        Log.d(TAG, "播放音乐: " + music.getTitle());

        try {
            mediaPlayer.reset();
            mediaPlayer.setDataSource(music.getPath());
            mediaPlayer.prepareAsync();
        } catch (IOException e) {
            Log.e(TAG, "播放音乐错误: " + e.getMessage());
        }
    }

    public void playPause() {
        if (mediaPlayer == null) return;

        if (mediaPlayer.isPlaying()) {
            mediaPlayer.pause();
        } else {
            if (currentPosition == -1 && !musicList.isEmpty()) {
                playMusic(0);
            } else {
                mediaPlayer.start();
            }
        }
        updateNotification();
    }

    public void playNext() {
        if (musicList.isEmpty()) return;

        if (isShuffle) {
            currentPosition = new Random().nextInt(musicList.size());
        } else {
            currentPosition++;
            if (currentPosition >= musicList.size()) {
                currentPosition = 0;
            }
        }

        playMusic(currentPosition);
    }

    public void playPrevious() {
        if (musicList.isEmpty()) return;

        if (mediaPlayer.getCurrentPosition() > 3000) {
            mediaPlayer.seekTo(0);
            return;
        }

        if (isShuffle) {
            currentPosition = new Random().nextInt(musicList.size());
        } else {
            currentPosition--;
            if (currentPosition < 0) {
                currentPosition = musicList.size() - 1;
            }
        }

        playMusic(currentPosition);
    }

    public void seekTo(int position) {
        if (mediaPlayer != null) {
            mediaPlayer.seekTo(position);
        }
    }

    public boolean isPlaying() {
        return mediaPlayer != null && mediaPlayer.isPlaying();
    }

    public int getCurrentPosition() {
        return mediaPlayer != null ? mediaPlayer.getCurrentPosition() : 0;
    }

    public int getDuration() {
        return mediaPlayer != null ? mediaPlayer.getDuration() : 0;
    }

    public Music getCurrentMusic() {
        if (currentPosition >= 0 && currentPosition < musicList.size()) {
            return musicList.get(currentPosition);
        }
        return null;
    }

    public int getCurrentIndex() {
        return currentPosition;
    }

    public void setShuffle(boolean shuffle) {
        isShuffle = shuffle;
        storageUtil.storeShuffleMode(shuffle);
    }

    public boolean isShuffle() {
        return isShuffle;
    }

    public void setRepeatMode(int mode) {
        repeatMode = mode;
        storageUtil.storeRepeatMode(mode);
    }

    public int getRepeatMode() {
        return repeatMode;
    }

    @Override
    public void onPrepared(MediaPlayer mp) {
        mp.start();
        startForeground(NOTIFICATION_ID, createNotification());
        // 发送广播通知UI更新
        Intent intent = new Intent("MUSIC_PREPARED");
        sendBroadcast(intent);
    }

    @Override
    public void onCompletion(MediaPlayer mp) {
        switch (repeatMode) {
            case 1: // 单曲循环
                mp.seekTo(0);
                mp.start();
                break;
            case 2: // 列表循环
                playNext();
                break;
            default: // 不重复
                if (currentPosition < musicList.size() - 1) {
                    playNext();
                }
                break;
        }
    }

    private Notification createNotification() {
        Music currentMusic = getCurrentMusic();
        String title = currentMusic != null ? currentMusic.getTitle() : "未播放";
        String artist = currentMusic != null ? currentMusic.getArtist() : "";

        // 主界面Intent
        Intent intent = new Intent(this, MainActivity.class);
        PendingIntent pendingIntent = PendingIntent.getActivity(this, 0, intent,
                PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE);

        // 播放/暂停Intent
        Intent playIntent = new Intent("com.musicplayer.ACTION_PLAY");
        PendingIntent playPendingIntent = PendingIntent.getBroadcast(this, 0, playIntent,
                PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE);

        // 下一首Intent
        Intent nextIntent = new Intent("com.musicplayer.ACTION_NEXT");
        PendingIntent nextPendingIntent = PendingIntent.getBroadcast(this, 0, nextIntent,
                PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE);

        // 上一首Intent
        Intent prevIntent = new Intent("com.musicplayer.ACTION_PREVIOUS");
        PendingIntent prevPendingIntent = PendingIntent.getBroadcast(this, 0, prevIntent,
                PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE);

        // 关闭Intent
        Intent closeIntent = new Intent("com.musicplayer.ACTION_CLOSE");
        PendingIntent closePendingIntent = PendingIntent.getBroadcast(this, 0, closeIntent,
                PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE);

        int playIcon = isPlaying() ? R.drawable.ic_pause : R.drawable.ic_play;

        NotificationCompat.Builder builder = new NotificationCompat.Builder(this, CHANNEL_ID)
                .setSmallIcon(R.drawable.ic_music_note)
                .setContentTitle(title)
                .setContentText(artist)
                .setContentIntent(pendingIntent)
                .setPriority(NotificationCompat.PRIORITY_LOW)
                .setVisibility(NotificationCompat.VISIBILITY_PUBLIC)
                .addAction(R.drawable.ic_skip_previous, "上一首", prevPendingIntent)
                .addAction(playIcon, isPlaying() ? "暂停" : "播放", playPendingIntent)
                .addAction(R.drawable.ic_skip_next, "下一首", nextPendingIntent)
                .addAction(R.drawable.ic_close, "关闭", closePendingIntent)
                .setStyle(new androidx.media.app.NotificationCompat.MediaStyle()
                        .setShowActionsInCompactView(0, 1, 2));

        return builder.build();
    }

    private void updateNotification() {
        NotificationManager manager = (NotificationManager) getSystemService(NOTIFICATION_SERVICE);
        if (manager != null) {
            manager.notify(NOTIFICATION_ID, createNotification());
        }
    }

    @Override
    public void onDestroy() {
        super.onDestroy();
        if (mediaPlayer != null) {
            if (mediaPlayer.isPlaying()) {
                mediaPlayer.stop();
            }
            mediaPlayer.release();
            mediaPlayer = null;
        }
        stopForeground(true);
    }
}