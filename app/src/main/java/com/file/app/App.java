package com.file.app;

import android.annotation.SuppressLint;
import android.app.Application;
import android.content.Context;
import android.os.StrictMode;
import android.util.Log;

import androidx.multidex.MultiDex;

import com.file.app.config.Configs;
import com.file.app.model.UmengModel;
import com.file.app.tools.Tools;
import com.tencent.smtt.sdk.QbSdk;
import com.tencent.smtt.sdk.TbsDownloader;
import com.tencent.smtt.sdk.TbsListener;
import com.umeng.commonsdk.UMConfigure;
import com.umeng.commonsdk.listener.OnGetOaidListener;

import org.xutils.x;

import java.lang.reflect.Constructor;
import java.lang.reflect.Field;
import java.lang.reflect.Method;

public class App extends Application {
    private static final String TAG = "APP";

    static App instance;

    public void onCreate() {
        super.onCreate();
        instance = this;
//        Configs.APP_NAME = getString(R.string.app_name);
        StrictMode.VmPolicy.Builder builder = new StrictMode.VmPolicy.Builder();
        StrictMode.setVmPolicy(builder.build());
        builder.detectFileUriExposure();
        Configs.APP_NAME= getString(R.string.app_name);
//        ExceptionHandler.getInstance().initConfig(this);//自己写的一个方法，不加的画容易闪退
        x.Ext.init(this);
//        UmengModel.onInit(this);
//        LiveEventBus.get("APPInit").observe();
//        App.getInstance().onUmengInit();
//        LiveEventBus.config().autoClear(false).lifecycleObserverAlwaysActive(true);
        closeAndroid10Dialog();
    }

    public static App getInstance(){
        return instance;
    }

    public static void onUmengInit(){
        UmengModel.onInit(instance);
    }

    static boolean isInit =false;
    public static void onAppInit(){
        try{
            if(isInit){
                return;
            }
            isInit = true;
//        if(BuildConfig.DEBUG){
//            x.Ext.setDebug(true);
//            EnvUtils.setEnv(EnvUtils.EnvEnum.SANDBOX);
//        }
            //音乐路径
            Configs.MUSIC_PATH = Configs.getFileRoot("音乐");
            //图片路径
            Configs.PICTURE_PATH = Configs.getFileRoot("图片");
            //文档路径
            Configs.OFFICE_PATH = Configs.getFileRoot("文档");
            //视频路径
            Configs. VIDEO_PATH = Configs.getFileRoot("视频");
            QbSdk.setTbsListener(new TbsListener() {
                @Override
                public void onDownloadFinish(int i) {
                }
                @Override
                public void onInstallFinish(int i) {
                    Log.e(TAG, "onInstallFinish: 内核下载成功" );
                }
                @Override
                public void onDownloadProgress(int i) {
                }
            });
            boolean needDownload = TbsDownloader.needDownload(instance, TbsDownloader.DOWNLOAD_OVERSEA_TBS);
            if (needDownload) {
                TbsDownloader.startDownload(instance);
            }

            QbSdk.initX5Environment(instance, new QbSdk.PreInitCallback() {
                @Override
                public void onCoreInitFinished() {

                }

                @Override
                public void onViewInitFinished(boolean b) {
                    QbSdk.clearAllWebViewCache(instance,true);
                }
            });
        }catch (Exception ex){
            ex.printStackTrace();
        }
    }


    @Override
    protected void attachBaseContext(Context base) {
        super.attachBaseContext(base); MultiDex.install(this) ;
    }


    public void closeAndroid10Dialog(){
        try {
            Class aClass = Class.forName("android.content.pm.PackageParser$Package");
            Constructor declaredConstructor = aClass.getDeclaredConstructor(String.class);
            declaredConstructor.setAccessible(true);
            Class cls = Class.forName("android.app.ActivityThread");
            Method declaredMethod = cls.getDeclaredMethod("currentActivityThread");
            declaredMethod.setAccessible(true);
            Object activityThread = declaredMethod.invoke(null);
            @SuppressLint("SoonBlockedPrivateApi") Field mHiddenApiWarningShown = cls.getDeclaredField("mHiddenApiWarningShown");
            mHiddenApiWarningShown.setAccessible(true);
            mHiddenApiWarningShown.setBoolean(activityThread, true);
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

}