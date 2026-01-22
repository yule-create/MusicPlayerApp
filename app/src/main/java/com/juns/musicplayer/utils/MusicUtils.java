//
//package com.juns.musicplayer.utils;
//
//import android.content.ContentResolver;
//import android.content.Context;
//import android.database.Cursor;
//import android.net.Uri;
//import android.os.Environment;
//import android.provider.MediaStore;
//import android.util.Log;
//
//import com.juns.musicplayer.model.Music;
//
//import java.io.File;
//import java.util.ArrayList;
//import java.util.List;
//
//public class MusicUtils {
//
//    public static List<Music> getLocalMusics(Context context) {
//        List<Music> musicList = new ArrayList<>();
//        ContentResolver resolver = context.getContentResolver();
//
//        // 先检查权限（调试用）
//        Log.d("MusicUtils", "=== 开始扫描本地音乐 ===");
//        Log.d("MusicUtils", "ContentResolver: " + resolver);
//        Log.d("MusicUtils", "查询URI: " + MediaStore.Audio.Media.EXTERNAL_CONTENT_URI);
//
//        String[] projection = {
//                MediaStore.Audio.Media._ID,
//                MediaStore.Audio.Media.TITLE,
//                MediaStore.Audio.Media.ARTIST,
//                MediaStore.Audio.Media.ALBUM,
//                MediaStore.Audio.Media.DATA,
//                MediaStore.Audio.Media.DURATION,
//                MediaStore.Audio.Media.ALBUM_ID,
//                MediaStore.Audio.Media.SIZE,
//                MediaStore.Audio.Media.MIME_TYPE  // 添加MIME类型
//        };
//
//        String selection = MediaStore.Audio.Media.IS_MUSIC + " != 0";
//        String sortOrder = MediaStore.Audio.Media.TITLE + " ASC";
//
//        Cursor cursor = null;
//        try {
//            cursor = resolver.query(
//                    MediaStore.Audio.Media.EXTERNAL_CONTENT_URI,
//                    projection,
//                    selection,
//                    null,
//                    sortOrder
//            );
//
//            // 重要的日志：检查cursor是否为空
//            if (cursor == null) {
//                Log.e("MusicUtils", "Cursor is NULL! 可能原因:");
//                Log.e("MusicUtils", "1. 没有READ_EXTERNAL_STORAGE权限");
//                Log.e("MusicUtils", "2. Android版本高于10需要特殊权限");
//                Log.e("MusicUtils", "3. URI访问失败");
//                return musicList;
//            }
//
//            Log.d("MusicUtils", "Cursor count: " + cursor.getCount());
//
//            if (cursor.getCount() == 0) {
//                Log.d("MusicUtils", "没有找到音乐文件！");
//                // 检查常见目录是否有文件
//                checkCommonMusicDirectories();
//            }
//
//            if (cursor.moveToFirst()) {
//                int count = 0;
//                do {
//                    count++;
//                    long id = cursor.getLong(cursor.getColumnIndexOrThrow(MediaStore.Audio.Media._ID));
//                    String title = cursor.getString(cursor.getColumnIndexOrThrow(MediaStore.Audio.Media.TITLE));
//                    String artist = cursor.getString(cursor.getColumnIndexOrThrow(MediaStore.Audio.Media.ARTIST));
//                    String album = cursor.getString(cursor.getColumnIndexOrThrow(MediaStore.Audio.Media.ALBUM));
//                    String path = cursor.getString(cursor.getColumnIndexOrThrow(MediaStore.Audio.Media.DATA));
//                    long duration = cursor.getLong(cursor.getColumnIndexOrThrow(MediaStore.Audio.Media.DURATION));
//                    long albumId = cursor.getLong(cursor.getColumnIndexOrThrow(MediaStore.Audio.Media.ALBUM_ID));
//                    long size = cursor.getLong(cursor.getColumnIndexOrThrow(MediaStore.Audio.Media.SIZE));
//                    String mimeType = cursor.getString(cursor.getColumnIndexOrThrow(MediaStore.Audio.Media.MIME_TYPE));
//
//                    // 输出每首歌的信息
//                    Log.d("MusicUtils", "歌曲 #" + count + ":");
//                    Log.d("MusicUtils", "  Title: " + title);
//                    Log.d("MusicUtils", "  Artist: " + artist);
//                    Log.d("MusicUtils", "  Path: " + path);
//                    Log.d("MusicUtils", "  MIME Type: " + mimeType);
//                    Log.d("MusicUtils", "  Duration: " + duration + "ms");
//
//                    // 检查文件是否存在
//                    File musicFile = new File(path);
//                    if (musicFile.exists()) {
//                        Log.d("MusicUtils", "  File exists: YES, Size: " + musicFile.length() + " bytes");
//                    } else {
//                        Log.d("MusicUtils", "  File exists: NO");
//                    }
//
//                    String albumArt = "content://media/external/audio/albumart/" + albumId;
//
//                    Music music = new Music(id, title, artist, album, path, duration, albumArt, size);
//                    musicList.add(music);
//
//                } while (cursor.moveToNext());
//
//                Log.d("MusicUtils", "总共找到 " + count + " 首音乐");
//            }
//        } catch (Exception e) {
//            Log.e("MusicUtils", "Error loading music: " + e.getMessage());
//            e.printStackTrace();
//        } finally {
//            if (cursor != null) {
//                cursor.close();
//            }
//        }
//
//        Log.d("MusicUtils", "=== 扫描完成，找到 " + musicList.size() + " 首音乐 ===");
//        return musicList;
//    }
//
//    private static void checkCommonMusicDirectories() {
//        Log.d("MusicUtils", "=== 检查常见音乐目录 ===");
//
//        String[] commonPaths = {
//                Environment.getExternalStorageDirectory().getPath() + "/Music",
//                Environment.getExternalStorageDirectory().getPath() + "/Download",
//                Environment.getExternalStorageDirectory().getPath() + "/music",
//                "/storage/emulated/0/Music",
//                "/storage/emulated/0/Download",
//                "/sdcard/Music",
//                "/sdcard/Download"
//        };
//
//        for (String path : commonPaths) {
//            File dir = new File(path);
//            if (dir.exists() && dir.isDirectory()) {
//                Log.d("MusicUtils", "目录存在: " + path);
//                File[] files = dir.listFiles();
//                if (files != null) {
//                    int musicCount = 0;
//                    for (File file : files) {
//                        if (isMusicFile(file)) {
//                            musicCount++;
//                            Log.d("MusicUtils", "找到音乐文件: " + file.getName());
//                        }
//                    }
//                    Log.d("MusicUtils", "在 " + path + " 中找到 " + musicCount + " 个音乐文件");
//                }
//            } else {
//                Log.d("MusicUtils", "目录不存在: " + path);
//            }
//        }
//    }
//
//    private static boolean isMusicFile(File file) {
//        if (file.isFile()) {
//            String name = file.getName().toLowerCase();
//            return name.endsWith(".mp3") ||
//                    name.endsWith(".m4a") ||
//                    name.endsWith(".wav") ||
//                    name.endsWith(".flac") ||
//                    name.endsWith(".ogg");
//        }
//        return false;
//    }
//
//    public static String formatDuration(long duration) {
//        if (duration <= 0) return "00:00";
//        long minutes = (duration / 1000) / 60;
//        long seconds = (duration / 1000) % 60;
//        return String.format("%02d:%02d", minutes, seconds);
//    }
//}
package com.juns.musicplayer.utils;

import android.content.ContentResolver;
import android.content.Context;
import android.database.Cursor;
import android.provider.MediaStore;
import android.util.Log;

import com.juns.musicplayer.model.Music;

import java.util.ArrayList;
import java.util.List;

public class MusicUtils {

    private static final String TAG = "MusicUtils";

    public static List<Music> getLocalMusics(Context context) {
        List<Music> musicList = new ArrayList<>();
        ContentResolver resolver = context.getContentResolver();

        Log.d(TAG, "=== 开始MediaStore查询 ===");

        String[] projection = {
                MediaStore.Audio.Media._ID,
                MediaStore.Audio.Media.TITLE,
                MediaStore.Audio.Media.ARTIST,
                MediaStore.Audio.Media.ALBUM,
                MediaStore.Audio.Media.DATA,
                MediaStore.Audio.Media.DURATION,
                MediaStore.Audio.Media.ALBUM_ID,
                MediaStore.Audio.Media.SIZE,
                MediaStore.Audio.Media.MIME_TYPE
        };

        String selection = MediaStore.Audio.Media.IS_MUSIC + " != 0";
        String sortOrder = MediaStore.Audio.Media.TITLE + " ASC";

        Cursor cursor = null;
        try {
            cursor = resolver.query(
                    MediaStore.Audio.Media.EXTERNAL_CONTENT_URI,
                    projection,
                    selection,
                    null,
                    sortOrder
            );

            if (cursor == null) {
                Log.e(TAG, "Cursor is NULL! 可能原因:");
                Log.e(TAG, "1. 没有READ_EXTERNAL_STORAGE权限");
                Log.e(TAG, "2. Android版本高于10需要特殊权限");
                Log.e(TAG, "3. URI访问失败");
                return musicList;
            }

            Log.d(TAG, "Cursor count: " + cursor.getCount());

            if (cursor.moveToFirst()) {
                int count = 0;
                do {
                    count++;
                    long id = cursor.getLong(cursor.getColumnIndexOrThrow(MediaStore.Audio.Media._ID));
                    String title = cursor.getString(cursor.getColumnIndexOrThrow(MediaStore.Audio.Media.TITLE));
                    String artist = cursor.getString(cursor.getColumnIndexOrThrow(MediaStore.Audio.Media.ARTIST));
                    String album = cursor.getString(cursor.getColumnIndexOrThrow(MediaStore.Audio.Media.ALBUM));
                    String path = cursor.getString(cursor.getColumnIndexOrThrow(MediaStore.Audio.Media.DATA));
                    long duration = cursor.getLong(cursor.getColumnIndexOrThrow(MediaStore.Audio.Media.DURATION));
                    long albumId = cursor.getLong(cursor.getColumnIndexOrThrow(MediaStore.Audio.Media.ALBUM_ID));
                    long size = cursor.getLong(cursor.getColumnIndexOrThrow(MediaStore.Audio.Media.SIZE));

                    // 输出详细信息用于调试
                    Log.d(TAG, "MediaStore歌曲 #" + count + ": " + title + " - " + artist + " [" + path + "]");

                    String albumArt = "content://media/external/audio/albumart/" + albumId;

                    Music music = new Music(id, title, artist, album, path, duration, albumArt, size);
                    musicList.add(music);

                } while (cursor.moveToNext());

                Log.d(TAG, "MediaStore总共找到 " + count + " 首音乐");
            }
        } catch (Exception e) {
            Log.e(TAG, "Error loading music: " + e.getMessage());
            e.printStackTrace();
        } finally {
            if (cursor != null) {
                cursor.close();
            }
        }

        Log.d(TAG, "=== MediaStore查询完成，找到 " + musicList.size() + " 首音乐 ===");
        return musicList;
    }

    public static String formatDuration(long duration) {
        if (duration <= 0) return "00:00";
        long minutes = (duration / 1000) / 60;
        long seconds = (duration / 1000) % 60;
        return String.format("%02d:%02d", minutes, seconds);
    }
}