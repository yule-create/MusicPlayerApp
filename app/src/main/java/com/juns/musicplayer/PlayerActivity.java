package com.juns.musicplayer;

import android.animation.ObjectAnimator;
import android.content.ComponentName;
import android.content.Intent;
import android.content.ServiceConnection;
import android.os.Bundle;
import android.os.Handler;
import android.os.IBinder;
import android.view.View;
import android.view.animation.LinearInterpolator;
import android.widget.ImageView;
import android.widget.SeekBar;
import android.widget.TextView;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import com.bumptech.glide.Glide;
import com.juns.musicplayer.model.Music;
import com.juns.musicplayer.service.MusicService;
import com.juns.musicplayer.utils.MusicUtils;
import de.hdodenhof.circleimageview.CircleImageView;

public class PlayerActivity extends AppCompatActivity {

    private CircleImageView ivAlbum;
    private ImageView ivPlayPause;
    private ImageView ivNext;
    private ImageView ivPrevious;
    private ImageView ivRepeat;
    private ImageView ivShuffle;
    private ImageView ivBack;
    private SeekBar seekBar;
    private TextView tvCurrentTime;
    private TextView tvTotalTime;
    private TextView tvTitle;
    private TextView tvArtist;
    private TextView tvAlbum;

    private MusicService musicService;
    private boolean isBound = false;
    private Handler handler = new Handler();
    private Runnable updateSeekBar;
    private ObjectAnimator rotationAnimator;

    private ServiceConnection connection = new ServiceConnection() {
        @Override
        public void onServiceConnected(ComponentName name, IBinder service) {
            MusicService.MusicBinder binder = (MusicService.MusicBinder) service;
            musicService = binder.getService();
            isBound = true;
            updateUI();
            startUpdatingSeekBar();
        }

        @Override
        public void onServiceDisconnected(ComponentName name) {
            isBound = false;
        }
    };

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_player);

        initViews();
        setupListeners();

        // 绑定服务
        Intent intent = new Intent(this, MusicService.class);
        bindService(intent, connection, BIND_AUTO_CREATE);
    }

    private void initViews() {
        ivAlbum = findViewById(R.id.ivAlbum);
        ivPlayPause = findViewById(R.id.ivPlayPause);
        ivNext = findViewById(R.id.ivNext);
        ivPrevious = findViewById(R.id.ivPrevious);
        ivRepeat = findViewById(R.id.ivRepeat);
        ivShuffle = findViewById(R.id.ivShuffle);
        ivBack = findViewById(R.id.ivBack);
        seekBar = findViewById(R.id.seekBar);
        tvCurrentTime = findViewById(R.id.tvCurrentTime);
        tvTotalTime = findViewById(R.id.tvTotalTime);
        tvTitle = findViewById(R.id.tvTitle);
        tvArtist = findViewById(R.id.tvArtist);
        tvAlbum = findViewById(R.id.tvAlbum);
    }

    private void setupListeners() {
        ivBack.setOnClickListener(v -> finish());

        ivPlayPause.setOnClickListener(v -> {
            if (isBound && musicService != null) {
                musicService.playPause();
                updatePlayButton();
                if (musicService.isPlaying()) {
                    startAlbumRotation();
                } else {
                    stopAlbumRotation();
                }
            }
        });

        ivNext.setOnClickListener(v -> {
            if (isBound && musicService != null) {
                musicService.playNext();
                updateUI();
            }
        });

        ivPrevious.setOnClickListener(v -> {
            if (isBound && musicService != null) {
                musicService.playPrevious();
                updateUI();
            }
        });

        ivRepeat.setOnClickListener(v -> {
            if (isBound && musicService != null) {
                int mode = musicService.getRepeatMode();
                mode = (mode + 1) % 3;
                musicService.setRepeatMode(mode);
                updateRepeatButton(mode);
                String[] modeTexts = {"不重复", "单曲循环", "列表循环"};
                Toast.makeText(this, modeTexts[mode], Toast.LENGTH_SHORT).show();
            }
        });

        ivShuffle.setOnClickListener(v -> {
            if (isBound && musicService != null) {
                boolean shuffle = !musicService.isShuffle();
                musicService.setShuffle(shuffle);
                updateShuffleButton(shuffle);
                Toast.makeText(this, shuffle ? "随机播放" : "顺序播放", Toast.LENGTH_SHORT).show();
            }
        });

        seekBar.setOnSeekBarChangeListener(new SeekBar.OnSeekBarChangeListener() {
            @Override
            public void onProgressChanged(SeekBar seekBar, int progress, boolean fromUser) {
                if (fromUser) {
                    tvCurrentTime.setText(MusicUtils.formatDuration(progress));
                }
            }

            @Override
            public void onStartTrackingTouch(SeekBar seekBar) {}

            @Override
            public void onStopTrackingTouch(SeekBar seekBar) {
                if (isBound && musicService != null) {
                    musicService.seekTo(seekBar.getProgress());
                }
            }
        });
    }

    private void updateUI() {
        if (isBound && musicService != null) {
            Music currentMusic = musicService.getCurrentMusic();
            if (currentMusic != null) {
                // 加载专辑封面
                try {
                    Glide.with(this)
                            .load(currentMusic.getAlbumArt())
                            .placeholder(R.drawable.ic_music_note)
                            .error(R.drawable.ic_music_note)
                            .into(ivAlbum);
                } catch (Exception e) {
                    ivAlbum.setImageResource(R.drawable.ic_music_note);
                }

                // 更新文本
                tvTitle.setText(currentMusic.getTitle());
                tvArtist.setText(currentMusic.getArtist());
                tvAlbum.setText(currentMusic.getAlbum());

                // 更新进度条
                int duration = musicService.getDuration();
                seekBar.setMax(duration);
                tvTotalTime.setText(MusicUtils.formatDuration(duration));

                // 更新按钮状态
                updatePlayButton();
                updateRepeatButton(musicService.getRepeatMode());
                updateShuffleButton(musicService.isShuffle());

                // 开始旋转动画
                if (musicService.isPlaying()) {
                    startAlbumRotation();
                }
            }
        }
    }

    private void updatePlayButton() {
        if (isBound && musicService != null) {
            int icon = musicService.isPlaying() ? R.drawable.ic_pause : R.drawable.ic_play;
            ivPlayPause.setImageResource(icon);
        }
    }

    private void updateRepeatButton(int mode) {
        int icon;
        switch (mode) {
            case 1:
                icon = R.drawable.ic_repeat_one;
                break;
            case 2:
                icon = R.drawable.ic_repeat;
                break;
            default:
                icon = R.drawable.ic_repeat_disabled;
                break;
        }
        ivRepeat.setImageResource(icon);
    }

    private void updateShuffleButton(boolean shuffle) {
        int icon = shuffle ? R.drawable.ic_shuffle_on : R.drawable.ic_shuffle_off;
        ivShuffle.setImageResource(icon);
    }

    private void startAlbumRotation() {
        if (rotationAnimator != null && rotationAnimator.isRunning()) {
            return;
        }
        rotationAnimator = ObjectAnimator.ofFloat(ivAlbum, "rotation", 0f, 360f);
        rotationAnimator.setDuration(10000);
        rotationAnimator.setInterpolator(new LinearInterpolator());
        rotationAnimator.setRepeatCount(ObjectAnimator.INFINITE);
        rotationAnimator.start();
    }

    private void stopAlbumRotation() {
        if (rotationAnimator != null) {
            rotationAnimator.cancel();
        }
    }

    private void startUpdatingSeekBar() {
        updateSeekBar = new Runnable() {
            @Override
            public void run() {
                if (isBound && musicService != null) {
                    int currentPosition = musicService.getCurrentPosition();
                    seekBar.setProgress(currentPosition);
                    tvCurrentTime.setText(MusicUtils.formatDuration(currentPosition));
                }
                handler.postDelayed(this, 1000);
            }
        };
        handler.post(updateSeekBar);
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        if (isBound) {
            unbindService(connection);
            isBound = false;
        }
        if (updateSeekBar != null) {
            handler.removeCallbacks(updateSeekBar);
        }
        stopAlbumRotation();
    }
}