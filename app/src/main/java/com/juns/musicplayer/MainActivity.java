//
//package com.juns.musicplayer;
//
//import android.Manifest;
//import android.content.ComponentName;
//import android.content.Intent;
//import android.content.ServiceConnection;
//import android.os.Build;
//import android.os.Bundle;
//import android.os.IBinder;
//import android.util.Log;
//import android.view.View;
//import android.widget.Button;
//import android.widget.ImageView;
//import android.widget.TextView;
//import android.widget.Toast;
//import androidx.annotation.NonNull;
//import androidx.appcompat.app.AppCompatActivity;
//import androidx.core.app.ActivityCompat;
//import androidx.core.content.ContextCompat;
//import androidx.recyclerview.widget.LinearLayoutManager;
//import androidx.recyclerview.widget.RecyclerView;
//import com.juns.musicplayer.adapter.MusicAdapter;
//import com.juns.musicplayer.model.Music;
//import com.juns.musicplayer.service.MusicService;
//import com.juns.musicplayer.utils.MusicUtils;
//import java.util.ArrayList;
//import java.util.List;
//
//public class MainActivity extends AppCompatActivity {
//
//    private static final String TAG = "MainActivity";
//    private static final int PERMISSION_REQUEST_CODE = 1001;
//
//    private RecyclerView recyclerView;
//    private MusicAdapter adapter;
//    private List<Music> musicList = new ArrayList<>();
//
//    // 底部播放控制
//    private View bottomPlayer;
//    private ImageView ivAlbum;
//    private TextView tvTitle;
//    private TextView tvArtist;
//    private ImageView ivPlayPause;
//    private ImageView ivNext;
//    private Button btnLoadMusic;  // 添加加载按钮
//
//    private MusicService musicService;
//    private boolean isBound = false;
//
//    private ServiceConnection connection = new ServiceConnection() {
//        @Override
//        public void onServiceConnected(ComponentName name, IBinder service) {
//            Log.d(TAG, "Service connected");
//            MusicService.MusicBinder binder = (MusicService.MusicBinder) service;
//            musicService = binder.getService();
//            isBound = true;
//            musicService.setMusicList(musicList);
//        }
//
//        @Override
//        public void onServiceDisconnected(ComponentName name) {
//            Log.d(TAG, "Service disconnected");
//            isBound = false;
//        }
//    };
//
//    @Override
//    protected void onCreate(Bundle savedInstanceState) {
//        super.onCreate(savedInstanceState);
//        Log.d(TAG, "=== MainActivity onCreate ===");
//
//        try {
//            setContentView(R.layout.activity_main);
//            Log.d(TAG, "布局加载成功");
//        } catch (Exception e) {
//            Log.e(TAG, "布局加载失败: " + e.getMessage());
//            Toast.makeText(this, "布局加载失败", Toast.LENGTH_SHORT).show();
//            return;
//        }
//
//        initViews();
//
//        // 先添加测试音乐
//        loadSampleMusic();
//
//        setupRecyclerView();
//        setupBottomPlayer();
//        setupLoadButton();
//
//        // 启动并绑定服务
//        Intent serviceIntent = new Intent(this, MusicService.class);
//        startService(serviceIntent);
//        bindService(serviceIntent, connection, BIND_AUTO_CREATE);
//
//        // 请求权限
//        requestPermissions();
//    }
//
//    private void initViews() {
//        Log.d(TAG, "初始化视图");
//        try {
//            recyclerView = findViewById(R.id.recyclerView);
//            bottomPlayer = findViewById(R.id.bottomPlayer);
//            ivAlbum = findViewById(R.id.ivAlbum);
//            tvTitle = findViewById(R.id.tvTitle);
//            tvArtist = findViewById(R.id.tvArtist);
//            ivPlayPause = findViewById(R.id.ivPlayPause);
//            ivNext = findViewById(R.id.ivNext);
//            btnLoadMusic = findViewById(R.id.btnLoadMusic);  // 需要先在布局中添加这个按钮
//
//            Log.d(TAG, "所有视图初始化完成");
//        } catch (Exception e) {
//            Log.e(TAG, "视图初始化失败: " + e.getMessage());
//            Toast.makeText(this, "部分视图初始化失败: " + e.getMessage(), Toast.LENGTH_SHORT).show();
//        }
//    }
//
//    private void requestPermissions() {
//        Log.d(TAG, "检查权限");
//
//        String[] permissions;
//        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
//            // Android 13+
//            permissions = new String[]{
//                    Manifest.permission.READ_MEDIA_AUDIO,
//                    Manifest.permission.POST_NOTIFICATIONS
//            };
//        } else if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
//            // Android 11-12
//            permissions = new String[]{Manifest.permission.READ_EXTERNAL_STORAGE};
//        } else {
//            // Android 10及以下
//            permissions = new String[]{
//                    Manifest.permission.READ_EXTERNAL_STORAGE,
//                    Manifest.permission.WRITE_EXTERNAL_STORAGE
//            };
//        }
//
//        // 检查是否已有权限
//        boolean allGranted = true;
//        for (String permission : permissions) {
//            if (ContextCompat.checkSelfPermission(this, permission)
//                    != android.content.pm.PackageManager.PERMISSION_GRANTED) {
//                allGranted = false;
//                break;
//            }
//        }
//
//        if (allGranted) {
//            Log.d(TAG, "所有权限已授予");
//            Toast.makeText(this, "权限已授予，点击加载按钮扫描音乐", Toast.LENGTH_SHORT).show();
//        } else {
//            Log.d(TAG, "请求权限");
//            ActivityCompat.requestPermissions(this, permissions, PERMISSION_REQUEST_CODE);
//        }
//    }
//
//    @Override
//    public void onRequestPermissionsResult(int requestCode, @NonNull String[] permissions,
//                                           @NonNull int[] grantResults) {
//        super.onRequestPermissionsResult(requestCode, permissions, grantResults);
//
//        if (requestCode == PERMISSION_REQUEST_CODE) {
//            boolean allGranted = true;
//            for (int result : grantResults) {
//                if (result != android.content.pm.PackageManager.PERMISSION_GRANTED) {
//                    allGranted = false;
//                    break;
//                }
//            }
//
//            if (allGranted) {
//                Log.d(TAG, "权限已授予");
//                Toast.makeText(this, "权限已授予，点击加载按钮扫描音乐", Toast.LENGTH_SHORT).show();
//            } else {
//                Log.d(TAG, "权限被拒绝");
//                Toast.makeText(this, "需要存储权限才能扫描本地音乐", Toast.LENGTH_LONG).show();
//            }
//        }
//    }
//
//    private void loadSampleMusic() {
//        Log.d(TAG, "加载示例音乐");
//        // 清空列表
//        musicList.clear();
//
//        // 添加示例音乐
//        musicList.add(new Music(1, "测试歌曲1", "测试歌手", "测试专辑",
//                "/storage/emulated/0/Music/test1.mp3", 180000, null, 5000000));
//        musicList.add(new Music(2, "测试歌曲2", "测试歌手", "测试专辑",
//                "/storage/emulated/0/Music/test2.mp3", 200000, null, 6000000));
//        musicList.add(new Music(3, "测试歌曲3", "测试歌手", "测试专辑",
//                "/storage/emulated/0/Download/test3.mp3", 240000, null, 7000000));
//
//        Log.d(TAG, "添加了 " + musicList.size() + " 首示例音乐");
//    }
//
//    private void loadLocalMusic() {
//        Log.d(TAG, "=== 开始加载本地音乐 ===");
//
//        new Thread(() -> {
//            // 在后台线程加载音乐
//            List<Music> loadedMusic = MusicUtils.getLocalMusics(MainActivity.this);
//
//            runOnUiThread(() -> {
//                if (loadedMusic.isEmpty()) {
//                    Log.d(TAG, "没有找到本地音乐文件");
//                    Toast.makeText(MainActivity.this,
//                            "没有找到本地音乐文件，请确认:\n1. 手机中有音乐文件\n2. 文件格式正确(MP3/M4A/WAV等)\n3. 文件在Music或Download目录",
//                            Toast.LENGTH_LONG).show();
//                } else {
//                    // 清空并添加新音乐
//                    musicList.clear();
//                    musicList.addAll(loadedMusic);
//
//                    // 更新适配器
//                    if (adapter != null) {
//                        adapter.setMusicList(musicList);
//                        adapter.notifyDataSetChanged();
//                    }
//
//                    // 更新服务中的音乐列表
//                    if (isBound && musicService != null) {
//                        musicService.setMusicList(musicList);
//                    }
//
//                    Log.d(TAG, "成功加载 " + musicList.size() + " 首音乐");
//                    Toast.makeText(MainActivity.this,
//                            "成功加载 " + musicList.size() + " 首音乐",
//                            Toast.LENGTH_SHORT).show();
//                }
//            });
//        }).start();
//    }
//
//    private void setupRecyclerView() {
//        Log.d(TAG, "设置RecyclerView");
//        if (recyclerView == null) {
//            Log.e(TAG, "RecyclerView为空");
//            Toast.makeText(this, "RecyclerView未找到", Toast.LENGTH_SHORT).show();
//            return;
//        }
//
//        adapter = new MusicAdapter(musicList, this);
//        adapter.setOnItemClickListener(position -> {
//            Log.d(TAG, "点击第 " + position + " 首音乐");
//            if (isBound && musicService != null) {
//                musicService.playMusic(position);
//                if (bottomPlayer != null) {
//                    bottomPlayer.setVisibility(View.VISIBLE);
//                    updateBottomPlayer();  // 更新底部播放器显示
//                }
//            }
//        });
//
//        recyclerView.setLayoutManager(new LinearLayoutManager(this));
//        recyclerView.setAdapter(adapter);
//
//        Log.d(TAG, "RecyclerView设置完成");
//    }
//
//    private void updateBottomPlayer() {
//        if (isBound && musicService != null) {
//            Music currentMusic = musicService.getCurrentMusic();
//            if (currentMusic != null) {
//                tvTitle.setText(currentMusic.getTitle());
//                tvArtist.setText(currentMusic.getArtist());
//            }
//        }
//    }
//
//    private void setupBottomPlayer() {
//        if (bottomPlayer == null) {
//            Log.e(TAG, "bottomPlayer为空");
//            return;
//        }
//
//        Log.d(TAG, "设置底部播放器");
//
//        bottomPlayer.setOnClickListener(v -> {
//            Log.d(TAG, "点击底部播放器，跳转到播放页面");
//            Intent intent = new Intent(MainActivity.this, PlayerActivity.class);
//            startActivity(intent);
//        });
//
//        if (ivPlayPause != null) {
//            ivPlayPause.setOnClickListener(v -> {
//                Log.d(TAG, "点击播放/暂停按钮");
//                if (isBound && musicService != null) {
//                    musicService.playPause();
//                }
//            });
//        }
//
//        if (ivNext != null) {
//            ivNext.setOnClickListener(v -> {
//                Log.d(TAG, "点击下一首按钮");
//                if (isBound && musicService != null) {
//                    musicService.playNext();
//                    updateBottomPlayer();
//                }
//            });
//        }
//    }
//
//    private void setupLoadButton() {
//        if (btnLoadMusic != null) {
//            btnLoadMusic.setOnClickListener(v -> {
//                Log.d(TAG, "点击加载音乐按钮");
//                loadLocalMusic();
//            });
//        }
//    }
//
//    @Override
//    protected void onDestroy() {
//        super.onDestroy();
//        Log.d(TAG, "MainActivity onDestroy");
//        if (isBound) {
//            unbindService(connection);
//            isBound = false;
//        }
//    }
//
//}
package com.juns.musicplayer;

import android.Manifest;
import android.content.ComponentName;
import android.content.Intent;
import android.content.ServiceConnection;
import android.media.MediaScannerConnection;
import android.net.Uri;
import android.os.Build;
import android.os.Bundle;
import android.os.Handler;
import android.os.IBinder;
import android.util.Log;
import android.view.View;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.app.ActivityCompat;
import androidx.core.content.ContextCompat;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import com.juns.musicplayer.adapter.MusicAdapter;
import com.juns.musicplayer.model.Music;
import com.juns.musicplayer.service.MusicService;
import com.juns.musicplayer.utils.MusicUtils;
import java.io.File;
import java.util.ArrayList;
import java.util.List;

public class MainActivity extends AppCompatActivity {

    private static final String TAG = "MainActivity";
    private static final int PERMISSION_REQUEST_CODE = 1001;

    private RecyclerView recyclerView;
    private MusicAdapter adapter;
    private List<Music> musicList = new ArrayList<>();

    // 底部播放控制
    private View bottomPlayer;
    private ImageView ivAlbum;
    private TextView tvTitle;
    private TextView tvArtist;
    private ImageView ivPlayPause;
    private ImageView ivNext;
    private Button btnLoadMusic;

    private MusicService musicService;
    private boolean isBound = false;

    private ServiceConnection connection = new ServiceConnection() {
        @Override
        public void onServiceConnected(ComponentName name, IBinder service) {
            Log.d(TAG, "Service connected");
            MusicService.MusicBinder binder = (MusicService.MusicBinder) service;
            musicService = binder.getService();
            isBound = true;
            musicService.setMusicList(musicList);
        }

        @Override
        public void onServiceDisconnected(ComponentName name) {
            Log.d(TAG, "Service disconnected");
            isBound = false;
        }
    };

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        Log.d(TAG, "=== MainActivity onCreate ===");

        try {
            setContentView(R.layout.activity_main);
            Log.d(TAG, "布局加载成功");
        } catch (Exception e) {
            Log.e(TAG, "布局加载失败: " + e.getMessage());
            Toast.makeText(this, "布局加载失败", Toast.LENGTH_SHORT).show();
            return;
        }

        initViews();
        setupRecyclerView();
        setupBottomPlayer();
        setupLoadButton();

        // 启动并绑定服务
        Intent serviceIntent = new Intent(this, MusicService.class);
        startService(serviceIntent);
        bindService(serviceIntent, connection, BIND_AUTO_CREATE);

        // 请求权限
        requestPermissions();
    }

    private void initViews() {
        Log.d(TAG, "初始化视图");
        try {
            recyclerView = findViewById(R.id.recyclerView);
            bottomPlayer = findViewById(R.id.bottomPlayer);
            ivAlbum = findViewById(R.id.ivAlbum);
            tvTitle = findViewById(R.id.tvTitle);
            tvArtist = findViewById(R.id.tvArtist);
            ivPlayPause = findViewById(R.id.ivPlayPause);
            ivNext = findViewById(R.id.ivNext);
            btnLoadMusic = findViewById(R.id.btnLoadMusic);

            Log.d(TAG, "所有视图初始化完成");
        } catch (Exception e) {
            Log.e(TAG, "视图初始化失败: " + e.getMessage());
            Toast.makeText(this, "部分视图初始化失败: " + e.getMessage(), Toast.LENGTH_SHORT).show();
        }
    }

    private void requestPermissions() {
        Log.d(TAG, "检查权限");

        String[] permissions;
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            // Android 13+
            permissions = new String[]{
                    Manifest.permission.READ_MEDIA_AUDIO,
                    Manifest.permission.POST_NOTIFICATIONS
            };
            Log.d(TAG, "Android 13+, 使用READ_MEDIA_AUDIO权限");
        } else {
            // Android 12及以下
            permissions = new String[]{Manifest.permission.READ_EXTERNAL_STORAGE};
            Log.d(TAG, "Android 12及以下, 使用READ_EXTERNAL_STORAGE权限");
        }

        // 检查是否已有权限
        boolean allGranted = true;
        for (String permission : permissions) {
            if (ContextCompat.checkSelfPermission(this, permission)
                    != android.content.pm.PackageManager.PERMISSION_GRANTED) {
                allGranted = false;
                Log.d(TAG, "权限未授予: " + permission);
                break;
            }
        }

        if (allGranted) {
            Log.d(TAG, "所有权限已授予");
            Toast.makeText(this, "权限已授予，正在扫描音乐...", Toast.LENGTH_SHORT).show();
            // 延迟1秒后扫描音乐，确保UI加载完成
            new Handler().postDelayed(() -> {
                scanMusicFiles();
                loadLocalMusic();
            }, 1000);
        } else {
            Log.d(TAG, "请求权限: " + String.join(", ", permissions));
            ActivityCompat.requestPermissions(this, permissions, PERMISSION_REQUEST_CODE);
        }
    }

    @Override
    public void onRequestPermissionsResult(int requestCode, @NonNull String[] permissions,
                                           @NonNull int[] grantResults) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults);

        if (requestCode == PERMISSION_REQUEST_CODE) {
            Log.d(TAG, "权限请求结果:");
            boolean allGranted = true;
            for (int i = 0; i < permissions.length; i++) {
                boolean granted = grantResults[i] == android.content.pm.PackageManager.PERMISSION_GRANTED;
                Log.d(TAG, "权限: " + permissions[i] + " - 结果: " + (granted ? "授予" : "拒绝"));
                if (!granted) {
                    allGranted = false;
                }
            }

            if (allGranted) {
                Log.d(TAG, "所有权限已授予");
                Toast.makeText(this, "权限已授予，正在扫描音乐...", Toast.LENGTH_SHORT).show();
                scanMusicFiles();
                loadLocalMusic();
            } else {
                Log.d(TAG, "权限被拒绝");
                Toast.makeText(this,
                        "需要存储权限才能扫描本地音乐\n您可以在设置中手动授予权限",
                        Toast.LENGTH_LONG).show();
            }
        }
    }

    private void scanMusicFiles() {
        Log.d(TAG, "手动扫描音乐文件");

        // 定义要扫描的音乐目录
        String[] musicPaths = {
                "/storage/emulated/0/Music",
                "/sdcard/Music",
                //Environment.getExternalStorageDirectory().getPath() + "/Music"
        };

        for (String path : musicPaths) {
            File dir = new File(path);
            if (dir.exists() && dir.isDirectory()) {
                Log.d(TAG, "扫描目录: " + path);
                File[] files = dir.listFiles();
                if (files != null) {
                    for (File file : files) {
                        if (isMusicFile(file)) {
                            // 让MediaStore索引这个文件
                            MediaScannerConnection.scanFile(this,
                                    new String[]{file.getAbsolutePath()},
                                    null,
                                    new MediaScannerConnection.OnScanCompletedListener() {
                                        @Override
                                        public void onScanCompleted(String path, Uri uri) {
                                            Log.d(TAG, "文件已扫描: " + path);
                                        }
                                    });
                        }
                    }
                }
            }
        }
    }

    private void loadLocalMusic() {
        Log.d(TAG, "=== 开始加载本地音乐 ===");

        new Thread(() -> {
            // 方法1: 先尝试MediaStore查询
            List<Music> loadedMusic = MusicUtils.getLocalMusics(MainActivity.this);
            Log.d(TAG, "MediaStore查询结果: " + loadedMusic.size() + " 首音乐");

            // 方法2: 如果MediaStore返回空，直接扫描文件系统
            if (loadedMusic.isEmpty()) {
                Log.d(TAG, "MediaStore返回空，开始直接文件扫描");
                loadedMusic = scanDirectFileSystem();
                Log.d(TAG, "直接文件扫描结果: " + loadedMusic.size() + " 首音乐");
            }

            final List<Music> finalMusicList = loadedMusic;
            runOnUiThread(() -> {
                updateMusicList(finalMusicList);
            });
        }).start();
    }

    private List<Music> scanDirectFileSystem() {
        List<Music> musicList = new ArrayList<>();

        // 扫描常见音乐目录
        String[] musicDirs = {
                "/storage/emulated/0/Music",
                "/sdcard/Music",
                //Environment.getExternalStorageDirectory().getPath() + "/Music",
                "/storage/emulated/0/Download",
                "/sdcard/Download",
                //Environment.getExternalStorageDirectory().getPath() + "/Download"
        };

        for (String dirPath : musicDirs) {
            File musicDir = new File(dirPath);
            if (musicDir.exists() && musicDir.isDirectory()) {
                File[] files = musicDir.listFiles();
                if (files != null) {
                    Log.d(TAG, "扫描目录: " + dirPath + ", 文件数: " + files.length);
                    for (File file : files) {
                        if (isMusicFile(file)) {
                            // 获取文件名（不带扩展名）作为标题
                            String fileName = file.getName();
                            String title = getFileNameWithoutExtension(fileName);

                            Music music = new Music();
                            music.setId(System.currentTimeMillis()); // 使用时间戳作为ID
                            music.setTitle(title);
                            music.setArtist("未知歌手");
                            music.setAlbum("未知专辑");
                            music.setPath(file.getAbsolutePath());
                            music.setDuration(180000); // 默认3分钟
                            music.setSize(file.length());

                            musicList.add(music);
                            Log.d(TAG, "直接添加文件: " + fileName + " (" + file.getAbsolutePath() + ")");
                        }
                    }
                }
            }
        }

        return musicList;
    }

    private boolean isMusicFile(File file) {
        if (!file.isFile()) {
            return false;
        }
        String name = file.getName().toLowerCase();
        return name.endsWith(".mp3") ||
                name.endsWith(".m4a") ||
                name.endsWith(".wav") ||
                name.endsWith(".flac") ||
                name.endsWith(".ogg");
    }

    private String getFileNameWithoutExtension(String fileName) {
        int dotIndex = fileName.lastIndexOf('.');
        if (dotIndex > 0) {
            return fileName.substring(0, dotIndex);
        }
        return fileName;
    }

    private void updateMusicList(List<Music> loadedMusic) {
        if (loadedMusic.isEmpty()) {
            Log.d(TAG, "没有找到音乐文件");
            Toast.makeText(this,
                    "没有找到音乐文件\n请确认:\n1. 手机中有音乐文件\n2. 文件格式为MP3/M4A/WAV等\n3. 可以尝试将音乐文件放到Music或Download目录",
                    Toast.LENGTH_LONG).show();
            return;
        }

        // 更新音乐列表
        musicList.clear();
        musicList.addAll(loadedMusic);

        // 更新适配器
        if (adapter != null) {
            adapter.setMusicList(musicList);
            adapter.notifyDataSetChanged();
        }

        // 更新服务中的音乐列表
        if (isBound && musicService != null) {
            musicService.setMusicList(musicList);
        }

        Log.d(TAG, "成功加载 " + musicList.size() + " 首音乐");
        Toast.makeText(this,
                "成功加载 " + musicList.size() + " 首音乐",
                Toast.LENGTH_SHORT).show();
    }

    private void setupRecyclerView() {
        Log.d(TAG, "设置RecyclerView");
        if (recyclerView == null) {
            Log.e(TAG, "RecyclerView为空");
            Toast.makeText(this, "RecyclerView未找到", Toast.LENGTH_SHORT).show();
            return;
        }

        adapter = new MusicAdapter(musicList, this);
        adapter.setOnItemClickListener(position -> {
            Log.d(TAG, "点击第 " + position + " 首音乐: " + musicList.get(position).getTitle());

            if (isBound && musicService != null) {
                musicService.playMusic(position);
                if (bottomPlayer != null) {
                    bottomPlayer.setVisibility(View.VISIBLE);
                    updateBottomPlayer();
                }
                Toast.makeText(MainActivity.this,
                        "正在播放: " + musicList.get(position).getTitle(),
                        Toast.LENGTH_SHORT).show();
            } else {
                Toast.makeText(MainActivity.this, "服务未就绪", Toast.LENGTH_SHORT).show();
            }
        });

        recyclerView.setLayoutManager(new LinearLayoutManager(this));
        recyclerView.setAdapter(adapter);

        Log.d(TAG, "RecyclerView设置完成");
    }

    private void updateBottomPlayer() {
        if (isBound && musicService != null) {
            Music currentMusic = musicService.getCurrentMusic();
            if (currentMusic != null) {
                tvTitle.setText(currentMusic.getTitle());
                tvArtist.setText(currentMusic.getArtist());
                updatePlayButton();
            }
        }
    }

    private void updatePlayButton() {
        if (isBound && musicService != null) {
            int icon = musicService.isPlaying() ? R.drawable.ic_pause : R.drawable.ic_play;
            ivPlayPause.setImageResource(icon);
        }
    }

    private void setupBottomPlayer() {
        if (bottomPlayer == null) {
            Log.e(TAG, "bottomPlayer为空");
            return;
        }

        Log.d(TAG, "设置底部播放器");

        bottomPlayer.setOnClickListener(v -> {
            Log.d(TAG, "点击底部播放器，跳转到播放页面");
            if (isBound && musicService != null && musicService.getCurrentMusic() != null) {
                Intent intent = new Intent(MainActivity.this, PlayerActivity.class);
                startActivity(intent);
            } else {
                Toast.makeText(this, "没有正在播放的音乐", Toast.LENGTH_SHORT).show();
            }
        });

        if (ivPlayPause != null) {
            ivPlayPause.setOnClickListener(v -> {
                Log.d(TAG, "点击播放/暂停按钮");
                if (isBound && musicService != null) {
                    musicService.playPause();
                    updatePlayButton();
                }
            });
        }

        if (ivNext != null) {
            ivNext.setOnClickListener(v -> {
                Log.d(TAG, "点击下一首按钮");
                if (isBound && musicService != null) {
                    musicService.playNext();
                    updateBottomPlayer();
                }
            });
        }
    }

    private void setupLoadButton() {
        if (btnLoadMusic != null) {
            btnLoadMusic.setOnClickListener(v -> {
                Log.d(TAG, "点击加载音乐按钮");
                Toast.makeText(this, "正在扫描音乐...", Toast.LENGTH_SHORT).show();
                loadLocalMusic();
            });
        }
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        Log.d(TAG, "MainActivity onDestroy");
        if (isBound) {
            unbindService(connection);
            isBound = false;
        }
    }

    // 添加缺失的Environment导入
    static {
        try {
            Class<?> cls = Class.forName("android.os.Environment");
        } catch (ClassNotFoundException e) {
            e.printStackTrace();
        }
    }
}