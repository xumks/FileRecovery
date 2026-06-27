//package com.file.app.tools;
//
//import static org.junit.Assert.*;
//
//import android.content.Context;
//import android.graphics.Bitmap;
//import android.graphics.BitmapFactory;
//import android.net.Uri;
//import android.os.Environment;
//import android.util.Log;
//
//import androidx.test.ext.junit.runners.AndroidJUnit4;
//import androidx.test.platform.app.InstrumentationRegistry;
//
//import org.junit.After;
//import org.junit.Before;
//import org.junit.Test;
//import org.junit.runner.RunWith;
//
//import java.io.File;
//import java.io.FileOutputStream;
//import java.io.IOException;
//import java.nio.charset.StandardCharsets;
//import java.util.ArrayList;
//import java.util.List;
//import java.util.concurrent.CountDownLatch;
//import java.util.concurrent.TimeUnit;
//
//@RunWith(AndroidJUnit4.class)
//public class FileScanTaskTest {
//
//    private Context context;
//    private File testRootDir;
//    private List<File> createdFiles = new ArrayList<>();
//
//    @Before
//    public void setUp() {
//        context = InstrumentationRegistry.getInstrumentation().getTargetContext();
//        testRootDir = new File(context.getExternalFilesDir(null), "FileScanTest");
//        if (!testRootDir.exists()) {
//            testRootDir.mkdirs();
//        }
//        FileScanTask.onEnd();
//    }
//
//    @After
//    public void tearDown() {
//        for (File f : createdFiles) {
//            if (f.exists()) f.delete();
//        }
//        deleteRecursively(testRootDir);
//        FileScanTask.onEnd();
//    }
//
//    private void deleteRecursively(File file) {
//        if (file.isDirectory()) {
//            for (File child : file.listFiles()) {
//                deleteRecursively(child);
//            }
//        }
//        file.delete();
//    }
//
//    private File createFile(String name, byte[] content) throws IOException {
//        File file = new File(testRootDir, name);
//        try (FileOutputStream fos = new FileOutputStream(file)) {
//            fos.write(content);
//        }
//        createdFiles.add(file);
//        return file;
//    }
//
//    private File createImageFile(String name) throws IOException {
//        Bitmap bitmap = Bitmap.createBitmap(100, 100, Bitmap.Config.ARGB_8888);
//        File file = new File(testRootDir, name);
//        try (FileOutputStream fos = new FileOutputStream(file)) {
//            bitmap.compress(Bitmap.CompressFormat.JPEG, 90, fos);
//        }
//        bitmap.recycle();
//        createdFiles.add(file);
//        return file;
//    }
//
//
//
//    @Test
//    public void testIsImage_validJpg_returnsTrue() throws IOException {
//        File jpg = createImageFile("test.jpg");
//        assertTrue(FileScanTask.isImage(jpg));
//    }
//
//    @Test
//    public void testIsImage_smallFile_returnsFalse() throws IOException {
//        File tiny = createFile("tiny.png", new byte[512]); // <1024 bytes
//        assertFalse(FileScanTask.isImage(tiny));
//    }