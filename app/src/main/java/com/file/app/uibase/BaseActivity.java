package com.file.app.uibase;

import android.annotation.SuppressLint;
import android.app.ProgressDialog;
import android.content.Intent;
import android.graphics.Color;
import android.net.Uri;
import android.os.Build;
import android.os.Bundle;
import android.os.Handler;
import android.os.StrictMode;
import android.util.Log;
import android.view.KeyEvent;
import android.view.View;
import android.view.Window;
import android.view.WindowManager;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.core.app.ActivityCompat;
import androidx.core.app.ActivityOptionsCompat;
import androidx.fragment.app.Fragment;
import androidx.fragment.app.FragmentManager;
import androidx.fragment.app.FragmentTransaction;

import com.file.app.R;
import com.file.app.event.NetEvent;
import com.umeng.analytics.MobclickAgent;
import com.umeng.commonsdk.UMConfigure;


public abstract class BaseActivity extends AppCompatActivity  {
    private ProgressDialog mProgressDialog;   // 加载进度对话框
    @SuppressLint("ResourceAsColor")
    @Override
    public void onCreate(Bundle save) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.LOLLIPOP) {
            Window window = getWindow();
            window.clearFlags(WindowManager.LayoutParams.FLAG_TRANSLUCENT_STATUS);
            window.getDecorView().setSystemUiVisibility(View.SYSTEM_UI_FLAG_LAYOUT_FULLSCREEN
                    | View.SYSTEM_UI_FLAG_LAYOUT_STABLE | View.SYSTEM_UI_FLAG_LIGHT_STATUS_BAR);
            window.addFlags(WindowManager.LayoutParams.FLAG_DRAWS_SYSTEM_BAR_BACKGROUNDS);
            window.setStatusBarColor(Color.TRANSPARENT);
        } else if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.KITKAT) {
            getWindow().addFlags(WindowManager.LayoutParams.FLAG_TRANSLUCENT_STATUS);
        }
        super.onCreate(save);
        StrictMode.VmPolicy.Builder builder = new StrictMode.VmPolicy.Builder();
        StrictMode.setVmPolicy(builder.build());
        builder.detectFileUriExposure();
    }


    protected abstract  void  onKeyBack();

    protected void onToast(String message){
        Toast.makeText(this, message, Toast.LENGTH_LONG).show();
    }

    protected void startActivity(Intent intent,boolean isfinish){
//        ActivityOptionsCompat optionsCompat = ActivityOptionsCompat.makeCustomAnimation(getApplicationContext(), android.R.anim.fade_in, android.R.anim.fade_out);
//        ActivityCompat.startActivity(this,intent,optionsCompat.toBundle());
        ActivityCompat.startActivity(this,intent,null);
        if(isfinish){
            finish();
        }
    }

    protected  void onFinishActivity(){
        MobclickAgent.onKillProcess(this);
        finish();
//        overridePendingTransition(android.R.anim.fade_in, android.R.anim.fade_out);
    }

    /***
     * 延迟切换
     * @param intent
     * @param isfinish
     * @param time
     */
    public void startActivity(Intent intent, boolean isfinish, long time){
        new Handler().postDelayed(new Runnable() {
            @Override
            public void run() {
                startActivity(intent,isfinish);
            }
        },time);
    }

    protected void replaceFragment(int containerId, Fragment fragment){
        FragmentManager manager =  getSupportFragmentManager();
        FragmentTransaction transaction= manager.beginTransaction();
        transaction.setCustomAnimations(R.anim.fadein,R.anim.fadeout);
        transaction.replace(containerId, fragment);
        transaction.commit();
    }



   public void openShareActivity(String path){
        Intent shareIntent = new Intent();
        shareIntent.setAction(Intent.ACTION_SEND);
        shareIntent.addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION | Intent.FLAG_GRANT_WRITE_URI_PERMISSION);
        shareIntent.putExtra(Intent.EXTRA_STREAM, Uri.parse(path));
        shareIntent.setType("image/*");
        startActivity(shareIntent);
    }


    @Override
    public boolean onKeyDown(int keycode, KeyEvent event){
        if(keycode==KeyEvent.KEYCODE_BACK){
            onKeyBack();
        }
        return false;
    }
    @Override
    public void onBackPressed(){
        super.onBackPressed();
        onKeyBack();
    }

    /**显示加载*/
    protected void showProgressDialog(String title) {
        if (mProgressDialog == null) {
            mProgressDialog = new ProgressDialog(this, R.style.Theme_ProgressDialogStyle);
            mProgressDialog.setCanceledOnTouchOutside(false);
            mProgressDialog.setCancelable(true);
        }
        if (mProgressDialog.isShowing()) {
            mProgressDialog.dismiss();
        }
        mProgressDialog.setMessage(title);
        mProgressDialog.show();
    }

    protected void hideProgressDialog(int time, NetEvent netEvent) {
        new Handler().postDelayed(new Runnable() {
            @Override
            public void run() {
                if (mProgressDialog != null) {
                    mProgressDialog.dismiss();
                    if(netEvent!=null) {
                        netEvent.onLoad(0, null);
                    }
                }
            }
        },time);

    }

//    @Override
//    public boolean isBaseOnWidth() {
//        return true;
//    }
//
//    @Override
//    public float getSizeInDp() {
//        return 360;
//    }
}
