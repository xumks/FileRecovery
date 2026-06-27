package com.file.app.tools;

import android.content.ContentResolver;
import android.content.ContentValues;
import android.content.Context;
import android.content.Intent;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.net.Uri;
import android.os.Environment;
import android.provider.MediaStore;
import android.text.format.Formatter;
import android.util.Log;

import com.file.app.config.Configs;

import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.net.URLConnection;
import java.nio.file.Files;
import java.nio.file.Path;
import java.text.DecimalFormat;
import java.text.SimpleDateFormat;
import java.util.Arrays;
import java.util.Calendar;
import java.util.Collections;
import java.util.Comparator;
import java.util.HashMap;
import java.util.Hashtable;
import java.util.LinkedList;
import java.util.List;
import java.util.Set;
import java.util.UUID;
import java.util.concurrent.TimeUnit;

public class FileScanTask  {
    //遍历开始
    public  static  final int STATE_RUN = 0;
    // 遍历暂停
    public static final int STATE_PAUSED = 1;
    // 遍历取消
    public static final int STATE_CANCELED = 2;
    // 订购
    public static final int STATE_PAID = 3;
    //当前状态
    static int state;

    /**检索图片类型*/
    public static final int FILE_PICTURE=0;
    /**检索音乐类型*/
    public static final int FILE_MUSIC=1;
    /**检索视频类型*/
    public static final int FILE_VEDIO=2;
    /**检索文本文件*/
    public static final int FILE_OFFIECE=3;
    // 当前进度
    static float lastProgress=0;
    static int count;

//    static final String App_Name = "手机数据修复精灵";

    public static void setState(int _state){
        state = _state;
    }

    public static void onScanFile(int type,FileScanListener listener){

        new Thread(new Runnable(){
            @Override
            public void run() {
                state = STATE_RUN;
                count = 0;
                if(type==FILE_PICTURE){
                    onScanImageTask(type, listener);
                }else {
                    onScanTask(type, listener);
                }
            }
        }).start();
    }

    /***
     * 图片搜索
     * @param type
     * @param listener
     */
    static void onScanImageTask(int type,FileScanListener listener){
        File[] fileRoots =Environment.getExternalStorageDirectory().listFiles();
        if(fileRoots!=null){
            LinkedList<File> linkedList = new LinkedList<>();
            linkedList.addAll(Arrays.asList(fileRoots));
            float allcount = linkedList.size();
            float ccount = 1f;
            while (!linkedList.isEmpty()){
                if(state==STATE_CANCELED){
                    linkedList.clear();
                    break;
                }
                if(state==STATE_PAID){
                    continue;
                }
                if(state==STATE_PAUSED){
                    continue;
                }
                File file = linkedList.removeFirst();
                if(file.getName().contains(Configs.APP_NAME)) {
                    continue;
                }
                if(file.isDirectory()){//是文件夹
                    getImageDirectory(file,type,listener);
                }else{//是文件
                    // 非隐藏文件，则添加文件的url到集合中
                    if(isImage(file)) {
                        try {
                            Thread.sleep(1);
                        } catch (InterruptedException e) {
                            e.printStackTrace();
                        }
                        count++;
                        listener.onScanFile(file, count);
                    }
                }
                ccount++;
                listener.onProgress((ccount/allcount));
            }

            listener.onSuccess();
        }else{
            listener.onFailed();
        }
    }


    static void getImageDirectory(File file,int type,FileScanListener listener){
        File[] filelist = file.listFiles();
        if(filelist!=null){
            LinkedList<File> linkedList = new LinkedList<>();
            Collections.addAll(linkedList, filelist);
            while (!linkedList.isEmpty()) {
                if(state==STATE_CANCELED){
                    return;
                }
                if(state==STATE_PAID){
                    continue;
                }
                if(state==STATE_PAUSED){
                    continue;
                }
                File cfile = linkedList.removeFirst();
                if(cfile.isDirectory()){//是文件夹
                    getImageDirectory(cfile,type,listener);
                }else{//是文件
                    if(isImage(cfile)){
                        try {
                            Thread.sleep(1);
                        } catch (InterruptedException e) {
                            e.printStackTrace();
                        }
                        count++;
                        listener.onScanFile(cfile,count );
                    }
                }
            }
        }
    }

   static boolean isImage(File file){
        if(file.length()<=1024){
            return false;
        }
        String path = file.getAbsolutePath().toLowerCase();
        if(path.endsWith(".png")||path.endsWith(".jpg")||path.endsWith(".jpeg")||path.endsWith(".gif")||path.endsWith(".webp")||path.endsWith(".bmp")||path.endsWith(".wbmp")|| path.contains(".cnt")||path.contains("svg")) {
            return true;
        }
        BitmapFactory.Options options = new BitmapFactory.Options();
        options.inJustDecodeBounds = true;
        Bitmap bitmap = BitmapFactory.decodeFile(path, options);
       if (options.outWidth>0 && options.outHeight>0) {
            return true;
        }
        return false;
    }

    static void onScanTask(int type,FileScanListener listener){
        File[] fileRoots = getFilter(Environment.getExternalStorageDirectory(),type);
        if(fileRoots!=null){
            LinkedList<File> linkedList = new LinkedList<>();
            linkedList.addAll(Arrays.asList(fileRoots));
            float allcount = linkedList.size();
            float ccount = 1f;
            while (!linkedList.isEmpty()){
                if(state==STATE_CANCELED){
                    linkedList.clear();
                    break;
                }
                if(state==STATE_PAID){
                    continue;
                }
                if(state==STATE_PAUSED){
                    continue;
                }
                File file = linkedList.removeFirst();
                if(file.getName().contains(Configs.APP_NAME)) {
                    continue;
                }
                if(file.isDirectory()){//是文件夹
                    getDirectory(file,type,listener);
                }else{//是文件
                    // 非隐藏文件，则添加文件的url到集合中
                    if(file.length()>0) {
                        try {
                            Thread.sleep(1);
                        } catch (InterruptedException e) {
                            e.printStackTrace();
                        }
                        count++;
                        listener.onScanFile(file, count);
                    }
                }
                ccount++;
                listener.onProgress((ccount/allcount));
            }

            listener.onSuccess();
        }else{
            listener.onFailed();
        }
    }


    static void getDirectory(File file,int type,FileScanListener listener){
        File[] filelist = getFilter(file,type);
        if(filelist!=null){
            LinkedList<File> linkedList = new LinkedList<>();
            Collections.addAll(linkedList, filelist);
            while (!linkedList.isEmpty()) {
                if(state==STATE_CANCELED){
                    return;
                }
                if(state==STATE_PAID){
                    continue;
                }
                if(state==STATE_PAUSED){
                    continue;
                }
                File cfile = linkedList.removeFirst();
                if(cfile.isDirectory()){//是文件夹
                    getDirectory(cfile,type,listener);
                }else{//是文件
                    if(cfile.length()>0) {
                        try {
                            Thread.sleep(1);
                        } catch (InterruptedException e) {
                            e.printStackTrace();
                        }
                        count++;
                        listener.onScanFile(cfile, count);
                    }
                }
            }
        }
    }

    static void onEnd(){
        lastProgress = 0;
        count = 0;
        state = STATE_RUN;
    }

    static  File[] getFilter(File dir, int type){
        return dir.listFiles((pathname) -> {
            String path = pathname.getName().toLowerCase();
            switch(type){
                case FILE_PICTURE: {
                    return path.contains("jpg")|| path.endsWith("suf")|| path.contains("preloaduni")|| path.contains("snsb")|| path.contains("snst")|| path.contains("snsu")||path.contains("logo")||path.contains("png")||path.contains("bmp")||path.contains("jpeg")||path.contains("gif")||path.contains("webp")||path.contains("svg")||path.contains("ico") || path.endsWith(".tif") || path.endsWith(".heif") || path.endsWith(".heic") || path.endsWith(".tga") || path.endsWith(".dds") || path.endsWith(".ico") || path.endsWith(".wbmp") || path.endsWith("cover")|| path.endsWith("_panel")|| path.endsWith("_enable")|| path.contains("pic") || path.contains("image")|| path.contains("card")|| path.contains("tmp")|| path.contains("wallet")|| path.contains("cache_")|| path.contains("cache")|| path.contains("images")|| path.contains("imagev2")|| path.contains(".cnt")|| path.contains("b_")|| path.contains("msgth_")|| path.contains("emoji")|| path.contains("tmp_")|| path.contains(".msf")|| path.contains("_hd")|| path.contains("suf")|| path.endsWith(".0")|| path.contains("picture")|| pathname.isDirectory();
//                    return path.endsWith(".jpg") || path.endsWith(".png") || path.endsWith(".jpg_") || path.endsWith(".gif") || path.endsWith(".jpeg") || path.endsWith(".bmp") || path.endsWith(".tif") || path.endsWith(".heif") || path.endsWith(".heic") || path.endsWith(".tga") || path.endsWith(".dds") || path.endsWith(".ico") || path.endsWith(".wbmp") || path.endsWith(".apng4") || path.endsWith(".npg") || path.endsWith(".svg") || path.endsWith(".webp") || pathname.isDirectory();
                }
                case FILE_MUSIC: {
                    return path.endsWith(".midi") || path.endsWith(".wav") || path.endsWith(".ogg") || path.endsWith(".cda") || path.endsWith(".mp3") || path.endsWith(".wma") || path.endsWith(".amr") || path.endsWith(".awb") || pathname.isDirectory();
                }
                case FILE_VEDIO: {
                    return path.endsWith(".avi") || path.contains("sight")|| path.endsWith(".rmvb") || path.endsWith(".rw") || path.endsWith(".asf") || path.endsWith(".divx") || path.endsWith(".mpg") || path.endsWith(".mpeg") || path.endsWith(".mp4") || path.endsWith(".wmv") || path.endsWith(".3gp") || path.endsWith(".m4v") || path.endsWith(".3gpp") || path.endsWith(".3g2") || path.endsWith(".3gpp2") || pathname.isDirectory();
                }
                default: {
                    return path.endsWith(".txt") || path.endsWith(".pdf") || path.endsWith(".doc") || path.endsWith(".xls") || path.endsWith(".ppt") || path.endsWith(".docx") || path.endsWith(".xlsx") || path.endsWith(".pptx") || path.endsWith(".zip") || path.endsWith(".rar") || pathname.isDirectory();
                }
            }
        });
    }

    /**
     * 在界面上更新当前的扫描进度
     *
     * @param values
     */
    static void onProgressUpdate(float  values,FileScanListener listener) {
        if (values > lastProgress) {
            lastProgress = values;
            listener.onProgress(lastProgress);
        }
    }


    /***
     * 按名字排序
     * @param filePath
     */
    public static void orderByName(String filePath) {
        File file = new File(filePath);
        File[] files = file.listFiles();
        List fileList = Arrays.asList(files);
        Collections.sort(fileList, new Comparator<File>() {
            @Override
            public int compare(File o1, File o2) {
                if (o1.isDirectory() && o2.isFile())
                    return -1;
                if (o1.isFile() && o2.isDirectory())
                    return 1;
                return o1.getName().compareTo(o2.getName());
            }
        });
        for (File file1 : files) {
            System.out.println(file1.getName());
        }
    }

    /***
     * 获取文件创建时间
     * @param path 文件路径
     * @return
     */
    public static String getFileTime(String path) {
        File file = new File(path);
        Calendar cal = Calendar.getInstance();
        long time = file.lastModified();
        SimpleDateFormat formatter = new SimpleDateFormat( "yyyy/MM/dd HH:mm:ss");
        cal.setTimeInMillis(time);
        return formatter.format(cal.getTime());
    }
    /***
     * 获取文件创建时间
     * @param file
     * @return
     */
    public static String getFileTime(File file) {
        Calendar cal = Calendar.getInstance();
        long time = file.lastModified();
        cal.setTimeInMillis(time);
        SimpleDateFormat formatter = new SimpleDateFormat( "yyyy/MM/dd HH:mm:ss");
        return formatter.format(cal.getTime());
    }

    /***
     * 时间
     * @param file
     * @return
     */
    public static int getTimeType(File file){
        long time = file.lastModified();
        long curtime = System.currentTimeMillis();
        long getday= (curtime-time)/(86400000);
        if(getday<7){
            return 0;
        }else if(getday>6&&getday<=30){
            return 1;
        }else {
            return 2;
        }
    }

    public static int getPictureFromType(String path){
        path = path.toLowerCase();
        if(path.contains("cache")||path.contains("acct")||path.contains("pictures")){//缓存
            return 2;
        }else if(path.contains("dcim")){//相册
            return 1;
        }else if(path.contains("mobileqq")||path.contains("qq")){//QQ
            return 4;
        }else if(path.contains("tencent")||path.contains("weixin")||path.contains("micromsg")||path.contains("picture/weixin")){//微信
            return 3;
        }else if(path.contains("gifshow")||path.contains("kuaishou")||path.contains("tiktok")||path.contains("ugc.aweme")){//视频软件
            return 5;
        }
        return 6;
    }


    /***
     * 根据后缀获取资源
     * @param name
     * @return
     */
    public static int getFileFromType(String name){
//        countMap.put(0,filetype[0]++);
        name = name.toLowerCase();
        if(name.endsWith(".xls")||name.endsWith(".xlsx")){
//            countMap.put(1,filetype[1]++);
            return 1;
        }else if(name.endsWith(".doc")||name.endsWith(".docx")){
//            countMap.put(2,filetype[2]++);
            return 2;
        }else if(name.endsWith(".pdf")){
//            countMap.put(3,filetype[3]++);
            return 3;
        }else if(name.endsWith(".ppt")||name.endsWith(".pptx")){
//            countMap.put(4,filetype[4]++);
            return 4;
        }else if(name.endsWith(".zip")||name.endsWith(".rar")||name.endsWith(".gzip")){
//            countMap.put(5,filetype[5]++);
            return 5;
        }
//        countMap.put(6,filetype[6]++);
        return 6;
    }

    /***
     * 根据文件获取文件大小确定类型
     * @param file
     * @return
     */
    public static int getPictureSizeType(File file){
        long size = getSize(file);
        long tsize = 0;
        if (size >= 1048576) {
            tsize= (size / 1048576);
            if (tsize<=3){
                return 1;
            }else {
                return 2;
            }
        } else if (size >= 1024) {
            tsize= (size / 1024);
            if(tsize>=10){
                return 1;
            }else {
                return 0;
            }
        } else if (size < 1024) {
            return 0;
        }
        return 2;
    }



    /***
     * 获取文件大小
     * @param file
     * @return
     */
    public static int getSizeType(File file){
        long size = getSize(file);
        long tsize = 0;
        if (size >= 1048576) {//>1MB
            tsize= (size / 1048576);
            if(tsize<=30){
                return 1;
            }else{
                return 2;
            }
        }else{//<1MB
            return 0;
        }
    }

    public static String getMusicTime(long duration){
        //显示分秒，格式为00:00
        long minutes = TimeUnit.MILLISECONDS.toMinutes(duration);
        long seconds = TimeUnit.MILLISECONDS.toSeconds(duration) - TimeUnit.MINUTES.toSeconds(minutes);
        return String.format("%02d:%02d", minutes, seconds);
    }
    /***
     * 获取文件大小
     * @param file
     * @return
     */
    public static String getFileSize(Context context,File file){
        return  Formatter.formatFileSize(context,getSize(file));
    }

    static long getSize(File file){
        long size = 0;
        if (file.exists()){
            FileInputStream fis = null;
            try {
                fis = new FileInputStream(file);
                size = fis.available();
                fis.close();
            } catch (IOException e) {
                e.printStackTrace();
            }
        }
        return size;
    }

    /***
     * 文件拷贝
     * @param oldPathName
     * @param newPathName
     * @return
     * @throws Exception
     */
    public static boolean copyFile(String oldPathName,String newPathName)throws Exception {
        FileInputStream fin = null;
        FileOutputStream fout =null;
        try {
            File oldFile = new File(oldPathName);
            if (!oldFile.exists()||!oldFile.isFile()||!oldFile.canRead()) {
                return false;
            }
//            StringBuffer sbuf = new StringBuffer();
//            sbuf.append(newPathName);
//            sbuf.append(newFileName);
//            String path = sbuf.toString();
//            sbuf =null;
            File newfile = new File(newPathName);
            if(newfile.exists()){
                return true;
//                UUID uuid = UUID.randomUUID();
//                sbuf = new StringBuffer();
//                sbuf.append(newPathName);
//                sbuf.append(uuid.toString().substring(2));
//                sbuf.append(newFileName);
//                newPathName = sbuf.toString();
//                sbuf = null;
            }
            fin = new FileInputStream(oldPathName);
            fout = new FileOutputStream(newPathName);
            byte[] buffer = new byte[4096];
            int byteRead;
            while (-1 != (byteRead = fin.read(buffer))) {
                fout.write(buffer, 0, byteRead);
            }

            return true;
        } catch (Exception e) {
            e.printStackTrace();
            return false;
        }finally{
            fin.close();
            fout.flush();
            fout.close();
        }
    }


    public static void onFileDelete(String path){
        File file = new File(path);
        if(file.exists()){
            file.delete();
        }
        file = null;
    }


    /**
     * 保存图片
     * @param context
     * @param file
     */
    public static void saveImage(Context context, File file) {
        ContentResolver localContentResolver = context.getContentResolver();
        ContentValues localContentValues = getImageContentValues(context, file, System.currentTimeMillis());
        localContentResolver.insert(MediaStore.Images.Media.EXTERNAL_CONTENT_URI, localContentValues);
        Intent localIntent = new Intent("android.intent.action.MEDIA_SCANNER_SCAN_FILE");
        final Uri localUri = Uri.fromFile(file);
        localIntent.setData(localUri);
        context.sendBroadcast(localIntent);
    }

     static ContentValues getImageContentValues(Context paramContext, File paramFile, long paramLong) {
        ContentValues localContentValues = new ContentValues();
        localContentValues.put("title", paramFile.getName());
        localContentValues.put("_display_name", paramFile.getName());
        localContentValues.put("mime_type", "image/*");
        localContentValues.put("datetaken", Long.valueOf(paramLong));
        localContentValues.put("date_modified", Long.valueOf(paramLong));
        localContentValues.put("date_added", Long.valueOf(paramLong));
        localContentValues.put("orientation", Integer.valueOf(0));
        localContentValues.put("_data", paramFile.getAbsolutePath());
        localContentValues.put("_size", Long.valueOf(paramFile.length()));
        return localContentValues;
    }

    /**
     * 保存视频
     * @param context
     * @param file
     */
    public static void saveVideo(Context context, File file) {
        //是否添加到相册
        ContentResolver localContentResolver = context.getContentResolver();
        ContentValues localContentValues = getVideoContentValues(context, file, System.currentTimeMillis());
        Uri localUri = localContentResolver.insert(MediaStore.Video.Media.EXTERNAL_CONTENT_URI, localContentValues);
        context.sendBroadcast(new Intent(Intent.ACTION_MEDIA_SCANNER_SCAN_FILE, localUri));
    }

     static ContentValues getVideoContentValues(Context paramContext, File paramFile, long paramLong) {
        ContentValues localContentValues = new ContentValues();
        localContentValues.put("title", paramFile.getName());
        localContentValues.put("_display_name", paramFile.getName());
        localContentValues.put("mime_type", "video/*");
        localContentValues.put("datetaken", Long.valueOf(paramLong));
        localContentValues.put("date_modified", Long.valueOf(paramLong));
        localContentValues.put("date_added", Long.valueOf(paramLong));
        localContentValues.put("_data", paramFile.getAbsolutePath());
        localContentValues.put("_size", Long.valueOf(paramFile.length()));
        return localContentValues;
    }

}
