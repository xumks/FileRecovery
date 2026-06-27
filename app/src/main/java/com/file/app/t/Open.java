//package com.file.app.tools;
//
//import android.annotation.SuppressLint;
//import android.app.Activity;
//import android.content.Context;
//import android.content.Intent;
//import android.content.SharedPreferences;
//import android.content.pm.ApplicationInfo;
//import android.content.pm.PackageManager;
//import android.graphics.Bitmap;
//import android.media.MediaMetadataRetriever;
//import android.media.ThumbnailUtils;
//import android.net.ConnectivityManager;
//import android.net.NetworkInfo;
//import android.net.Uri;
//import android.os.Build;
//import android.os.Environment;
//import android.provider.MediaStore;
//import android.telephony.TelephonyManager;
//import android.text.TextUtils;
//import android.util.Log;
//import android.view.View;
//import android.view.inputmethod.InputMethodManager;
//import android.webkit.WebSettings;
//import android.webkit.WebView;
//import android.widget.ImageView;
//
//import androidx.annotation.NonNull;
//
//import com.bumptech.glide.Glide;
//import com.bumptech.glide.request.RequestOptions;
//
//import java.io.BufferedReader;
//import java.io.File;
//import java.io.FileInputStream;
//import java.io.FileOutputStream;
//import java.io.IOException;
//import java.io.InputStream;
//import java.io.InputStreamReader;
//import java.io.OutputStream;
//import java.io.RandomAccessFile;
//import java.text.SimpleDateFormat;
//import java.util.Date;
//import java.util.Locale;
//
//public class Tools {
//
//    public static boolean isFirstStart(Context context) {
//        SharedPreferences preferences = context.getSharedPreferences("NB_FIRST_START", 0);
//        boolean isFirst = preferences.getBoolean("FIRST_START", true);
//        if (isFirst) {
//            preferences.edit().putBoolean("FIRST_START", false).apply();
//            return true;
//        }
//        return false;
//    }
//
//    public static boolean isTodayFirstStartApp(Context context) {
//        try {
//            SharedPreferences preferences = context.getSharedPreferences("NB_TODAY_FIRST_START_APP", Context.MODE_PRIVATE);
//            String savedTime = preferences.getString("startAppTime", "2022-01-01");
//            String currentTime = new SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).format(new Date());
//            if (!TextUtils.equals(savedTime, currentTime)) {
//                preferences.edit().putString("startAppTime", currentTime).apply();
//                return true;
//            }
//        } catch (Exception e) {
//            return true;
//        }
//        return false;
//    }
//
//    public static String getCurDate() {
//        SimpleDateFormat formatter = new SimpleDateFormat("yyyy-MM-dd HH:mm", Locale.getDefault());
//        Date curDate = new Date(System.currentTimeMillis());
//        return formatter.format(curDate);
//    }
//
//    public static boolean isWIFIConnection(Context context) {
//        try {
//            ConnectivityManager manager = (ConnectivityManager) context.getSystemService(Context.CONNECTIVITY_SERVICE);
//            NetworkInfo networkInfo = manager.getNetworkInfo(ConnectivityManager.TYPE_WIFI);
//            return networkInfo != null && networkInfo.isConnected();
//        } catch (Exception ex) {
//            ex.printStackTrace();
//        }
//        return false;
//    }
//
//    public static void writeTxtToFile(String filePath, String fileName, String content) {
//        makeFilePath(filePath, fileName);
//        String fullFilePath = filePath + fileName;
//        String finalContent = content + "\r\n";
//        try {
//            File file = new File(fullFilePath);
//            if (!file.exists()) {
//                file.getParentFile().mkdirs();
//                file.createNewFile();
//            }
//            RandomAccessFile raf = new RandomAccessFile(file, "rwd");
//            raf.seek(file.length());
//            raf.write(finalContent.getBytes());
//            raf.close();
//        } catch (Exception e) {
//            e.printStackTrace();
//        }
//    }
//
//    static File makeFilePath(String filePath, String fileName) {
//        makeRootDirectory(filePath);
//        File file = new File(filePath + fileName);
//        try {
//            if (!file.exists()) {
//                file.createNewFile();
//            }
//        } catch (Exception e) {
//            e.printStackTrace();
//        }
//        return file;
//    }
//
//    static void makeRootDirectory(String filePath) {
//        File dir = new File(filePath);
//        if (!dir.exists()) {
//            dir.mkdirs();
//        }
//    }
//
//    public static String getFileContent(String path) {
//        StringBuilder content = new StringBuilder();
//        File file = new File(path);
//        if (file.exists()) {
//            try (FileInputStream fis = new FileInputStream(file);
//                 InputStreamReader isr = new InputStreamReader(fis, "UTF-8");
//                 BufferedReader reader = new BufferedReader(isr)) {
//                String line;
//                while ((line = reader.readLine()) != null) {
//                    content.append(line);
//                }
//            } catch (IOException e) {
//                e.printStackTrace();
//            }
//        }
//        return content.toString();
//    }
//
//    public static String getUserPath() {
//        return Environment.getExternalStorageDirectory().getPath() + "/FileRecovery/";
//    }
//
//    public static Bitmap getVideoThumb(String path) {
//        MediaMetadataRetriever retriever = new MediaMetadataRetriever();
//        try {
//            retriever.setDataSource(path);
//            return retriever.getFrameAtTime();
//        } catch (Exception e) {
//            e.printStackTrace();
//            return null;
//        } finally {
//            try {
//                retriever.release();
//            } catch (Exception ignored) {}
//        }
//    }
//
//    public static Bitmap getVideoThumbnail(String videoPath, int width, int height, int kind) {
//        Bitmap bitmap = ThumbnailUtils.createVideoThumbnail(videoPath, kind);
//        if (bitmap != null) {
//            bitmap = ThumbnailUtils.extractThumbnail(bitmap, width, height, ThumbnailUtils.OPTIONS_RECYCLE_INPUT);
//        }
//        return bitmap;
//    }
//
//    public static void getVideoThumb(Context context, String path, ImageView view) {
//        Glide.with(context)
//            .load(path)
//            .apply(new RequestOptions().frame(0).centerCrop())
//            .into(view);
//    }
//
//    public static boolean isNetWorkConnected(Context context) {
//        ConnectivityManager manager = (ConnectivityManager) context.getSystemService(Context.CONNECTIVITY_SERVICE);
//        if (manager == null) return false;
//        NetworkInfo activeNetwork = manager.getActiveNetworkInfo();
//        return activeNetwork != null && activeNetwork.isConnected();
//    }
//
//    public static boolean isNetworkAvailable(Activity activity) {
//        ConnectivityManager cm = (ConnectivityManager) activity.getApplicationContext()
//                .getSystemService(Context.CONNECTIVITY_SERVICE);
//        if (cm == null) return false;
//        NetworkInfo[] infos = cm.getAllNetworkInfo();
//        if (infos != null) {
//            for (NetworkInfo info : infos) {
//                if (info.getState() == NetworkInfo.State.CONNECTED) {
//                    return true;
//                }
//            }
//        }
//        return false;
//    }
//
//    public static String getSystemLanguage() {
//        return Locale.getDefault().getLanguage();
//    }
//
//    public static Locale[] getSystemLanguageList() {
//        return Locale.getAvailableLocales();
//    }
//
//    public static String getSystemVersion() {
//        return Build.VERSION.RELEASE;
//    }
//
//    public static String getSystemModel() {
//        return Build.MODEL;
//    }
//
//    public static String getDeviceBrand() {
//        return Build.BRAND;
//    }
//
//    public static String getChannelId(Context context) {
//        try {
//            ApplicationInfo info = context.getPackageManager()
//                    .getApplicationInfo(context.getPackageName(), PackageManager.GET_META_DATA);
//            return info.metaData.getString("CHANNEL_ID");
//        } catch (PackageManager.NameNotFoundException e) {
//            e.printStackTrace();
//        }
//        return "";
//    }
//
//    public static void onSendText(Context context, String msg) {
//        try {
//            Intent sendIntent = new Intent();
//            sendIntent.setAction(Intent.ACTION_SEND);
//            sendIntent.putExtra(Intent.EXTRA_TEXT, msg);
//            sendIntent.setType("text/plain");
//            context.startActivity(Intent.createChooser(sendIntent, "Share"));
//        } catch (Exception ex) {
//            ex.printStackTrace();
//        }
//    }
//
//    public static void onSend(File file, String type, Context context) {
//        try {
//            Intent shareIntent = new Intent();
//            shareIntent.addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION | Intent.FLAG_GRANT_WRITE_URI_PERMISSION);
//            shareIntent.setAction(Intent.ACTION_SEND);
//            Uri uri = Uri.fromFile(file);
//            shareIntent.putExtra(Intent.EXTRA_STREAM, uri);
//            shareIntent.setType(type);
//            context.startActivity(Intent.createChooser(shareIntent, "Share"));
//        } catch (Exception ex) {
//            ex.printStackTrace();
//        }
//    }
//
//    public static void hideKeyboard(View view) {
//        InputMethodManager imm = (InputMethodManager) view.getContext()
//                .getSystemService(Context.INPUT_METHOD_SERVICE);
//        if (imm != null) {
//            imm.hideSoftInputFromWindow(view.getWindowToken(), 0);
//        }
//    }
//
//    public static String getAndroidId(Context context) {
//        try {
//            return android.provider.Settings.Secure.getString(
//                    context.getContentResolver(),
//                    android.provider.Settings.Secure.ANDROID_ID);
//        } catch (Exception ex) {
//            ex.printStackTrace();
//        }
//        return "";
//    }
//
//    public static boolean isExternalStorageWritable() {
//        String state = Environment.getExternalStorageState();
//        return Environment.MEDIA_MOUNTED.equals(state);
//    }
//
//    public static boolean isExternalStorageReadable() {
//        String state = Environment.getExternalStorageState();
//        return Environment.MEDIA_MOUNTED.equals(state) ||
//               Environment.MEDIA_MOUNTED_READ_ONLY.equals(state);
//    }
//
//    public static void copyFile(File src, File dst) throws IOException {
//        try (InputStream in = new FileInputStream(src);
//             OutputStream out = new FileOutputStream(dst)) {
//            byte[] buf = new byte[1024];
//            int len;
//            while ((len = in.read(buf)) > 0) {
//                out.write(buf, 0, len);
//            }
//        }
//    }
//
//    public static boolean deleteFile(String path) {
//        File file = new File(path);
//        return file.delete();
//    }
//
//    public static boolean fileExists(String path) {
//        return new File(path).exists();
//    }
//
//    public static long getFileSize(String path) {
//        File file = new File(path);
//        return file.exists() ? file.length() : 0;
//    }
//
//    public static String getFileNameFromPath(String path) {
//        if (path == null) return "";
//        return new File(path).getName();
//    }
//
//    public static String getFileExtension(String path) {
//        if (path == null) return "";
//        int dotIndex = path.lastIndexOf('.');
//        return (dotIndex == -1) ? "" : path.substring(dotIndex + 1).toLowerCase(Locale.getDefault());
//    }
//
//    public static boolean isImageFile(String path) {
//        String ext = getFileExtension(path);
//        return "jpg".equals(ext) || "jpeg".equals(ext) || "png".equals(ext) || "gif".equals(ext) || "webp".equals(ext);
//    }
//
//    public static boolean isVideoFile(String path) {
//        String ext = getFileExtension(path);
//        return "mp4".equals(ext) || "3gp".equals(ext) || "avi".equals(ext) || "mov".equals(ext) || "mkv".equals(ext);
//    }
//
//    public static boolean isAudioFile(String path) {
//        String ext = getFileExtension(path);
//        return "mp3".equals(ext) || "wav".equals(ext) || "aac".equals(ext) || "ogg".equals(ext) || "m4a".equals(ext);
//    }
//
//    public static boolean isDocumentFile(String path) {
//        String ext = getFileExtension(path);
//        return "txt".equals(ext) || "pdf".equals(ext) || "doc".equals(ext) || "docx".equals(ext) ||
//               "xls".equals(ext) || "xlsx".equals(ext) || "ppt".equals(ext) || "pptx".equals(ext);
//    }
//
//    public static void logDebug(String tag, String msg) {
//        if (BuildConfig.DEBUG) {
//            Log.d(tag, msg);
//        }
//    }
//
//    public static void logError(String tag, String msg) {
//        Log.e(tag, msg);
//    }
//
//    public static boolean isValidEmail(String email) {
//        return !TextUtils.isEmpty(email) && android.util.Patterns.EMAIL_ADDRESS.matcher(email).matches();
//    }
//
//    public static boolean isValidUrl(String url) {
//        return !TextUtils.isEmpty(url) && android.util.Patterns.WEB_URL.matcher(url).matches();
//    }
//
//    public static String getDeviceId(Context context) {
//        TelephonyManager tm = (TelephonyManager) context.getSystemService(Context.TELEPHONY_SERVICE);
//        if (tm != null) {
//            try {
//                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
//                    return tm.getImei();
//                } else {
//                    return tm.getDeviceId();
//                }
//            } catch (SecurityException | UnsupportedOperationException e) {
//                e.printStackTrace();
//            }
//        }
//        return getAndroidId(context);
//    }
//
//    public static void openBrowser(Context context, String url) {
//        Intent intent = new Intent(Intent.ACTION_VIEW, Uri.parse(url));
//        if (intent.resolveActivity(context.getPackageManager()) != null) {
//            context.startActivity(intent);
//        }
//    }
//
//    public static void vibrate(Context context, long milliseconds) {
//        android.os.Vibrator vibrator = (android.os.Vibrator) context.getSystemService(Context.VIBRATOR_SERVICE);
//        if (vibrator != null && vibrator.hasVibrator()) {
//            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
//                vibrator.vibrate(milliseconds);
//            } else {
//                vibrator.vibrate(new long[]{0, milliseconds}, -1);
//            }
//        }
//    }
//
//    public static boolean isTablet(Context context) {
//        return (context.getResources().getConfiguration().screenLayout
//                & Configuration.SCREENLAYOUT_SIZE_MASK)
//                >= Configuration.SCREENLAYOUT_SIZE_LARGE;
//    }
//
//    public static int dpToPx(Context context, float dp) {
//        return (int) (dp * context.getResources().getDisplayMetrics().density + 0.5f);
//    }
//
//    public static float pxToDp(Context context, float px) {
//        return px / context.getResources().getDisplayMetrics().density;
//    }
//
//    public static void setWebViewDefaultSettings(WebView webView) {
//        WebSettings settings = webView.getSettings();
//        settings.setJavaScriptEnabled(true);
//        settings.setDomStorageEnabled(true);
//        settings.setDatabaseEnabled(true);
//        settings.setAppCacheEnabled(true);
//        settings.setUseWideViewPort(true);
//        settings.setLoadWithOverviewMode(true);
//        settings.setBuiltInZoomControls(false);
//        settings.setDisplayZoomControls(false);
//        settings.setSupportZoom(false);
//    }
//}