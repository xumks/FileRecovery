package com.file.app.ui.activity;

import androidx.annotation.NonNull;

import android.Manifest;
import android.app.AlertDialog;
import android.content.Context;
import android.content.DialogInterface;
import android.content.Intent;
import android.content.SharedPreferences;
import android.net.Uri;
import android.os.Bundle;
import android.util.Log;

import com.file.app.App;
import com.file.app.R;
import com.file.app.event.NetEvent;
import com.file.app.model.GetConfig;
import com.file.app.model.User;
import com.file.app.tools.Tools;
import com.file.app.uibase.BaseActivity;
import com.file.app.widget.ClickEvent;
import com.file.app.widget.PrivacyDialogs;
import com.jeremyliao.liveeventbus.LiveEventBus;
import com.umeng.umlink.MobclickLink;
import com.umeng.umlink.UMLinkListener;

import java.util.HashMap;

/***
 * 启动页
 */
public class LogoActivity extends BaseActivity {
    SharedPreferences shared = null;
    @Override
    public void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_logo);
        if(Tools.isNetworkAvailable(this)){
//            onInit();
            onGetConfig();
        }else{
            onToast("当前无可用网络，请联网后重试！");
        }
    }

    void onInit(){

    }

    void onGetConfig(){
        GetConfig.onGetConfig(LogoActivity.this, new NetEvent() {
            @Override
            public void onLoad(int state, String msg) {
                shared = getSharedPreferences("showDialog", Context.MODE_PRIVATE);
                boolean isshow = shared.getBoolean("isShow",true);
                if(isshow) {
                    new PrivacyDialogs(LogoActivity.this, new ClickEvent() {
                        @Override
                        public void onExitClick() {
                            finish();
                        }
                        @Override
                        public void onEnterClick() {
                            shared.edit().putBoolean("isShow",false).commit();
                            onStartInit();
                        }
                    });
                }else{
                    onStartInit();
                }
            }
        });
    }

    void onStartInit(){
        try {
            App.getInstance().onUmengInit();
            LiveEventBus.get("Register").observe(this, o-> {
                User.onAppRegister(LogoActivity.this, new NetEvent() {
                    @Override
                    public void onLoad(int state, String data) {
                        if (state == 0) {
                            MobclickLink.getInstallParams(LogoActivity.this, false, umlinkAdapter);
                            Intent intent = new Intent(LogoActivity.this, MainActivity.class);
                            startActivity(intent, true, 1000);
                        } else {
                            onToast(data);
                        }
                    }
                });
            });
        }catch (Exception ex){
            ex.printStackTrace();
        }

    }

    @Override
    protected void onKeyBack() {

    }

    protected void onNewIntent(Intent intent){
        super.onNewIntent(intent);
        Uri uri = intent.getData();
        // 此处要调用，否则App在后台运行时，会无法截获
        MobclickLink.handleUMLinkURI(this, uri, umlinkAdapter);
    }


    UMLinkListener umlinkAdapter =new UMLinkListener(){
        @Override
        public void onLink(String path, HashMap<String,String> query_params){
            if(!path.isEmpty()){
                //此处获得path即为后台配置的页面path
            }
            if(!query_params.isEmpty()){
                //此处获得query_params即为后台配置的页面启动唤起的参数kv键值对
            }
            //针对path和query_params做页面跳转等处理
        }

        @Override
        public void onInstall(HashMap<String,String> install_params,Uri uri){
            if(install_params.isEmpty()&& uri.toString().isEmpty()){
                //没有匹配到新装参数，示例弹框
                AlertDialog.Builder builder =new AlertDialog.Builder(LogoActivity.this);
                builder.setMessage("没有匹配到新装参数");
                builder.setNegativeButton("OK",new DialogInterface.OnClickListener(){
                    public void onClick(DialogInterface dialog,int whichButton){
                    }
                });
                builder.show();
            }
            else{
                if(!install_params.isEmpty()){
                    //此处获得install_params即为配置的新装参数kv键值对
                }
                if(!uri.toString().isEmpty()){
                    //可将uri交给handleUMLinkURI处理，回调至onLink
                    MobclickLink.handleUMLinkURI(LogoActivity.this, uri, umlinkAdapter);
                }
            }
        }

        @Override
        public void onError(String error){
            //发生网络错误或超时等异常，示例弹框
        }
    };
}