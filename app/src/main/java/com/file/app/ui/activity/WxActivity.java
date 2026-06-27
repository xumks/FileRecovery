package com.file.app.ui.activity;

import androidx.appcompat.widget.AppCompatImageView;
import androidx.appcompat.widget.AppCompatTextView;

import android.annotation.SuppressLint;
import android.content.Intent;
import android.graphics.Bitmap;
import android.os.Bundle;
import android.view.MotionEvent;
import android.view.View;
import android.webkit.WebSettings;
import android.webkit.WebView;
import android.webkit.WebViewClient;
import android.widget.ImageView;
import android.widget.ProgressBar;
import android.widget.TextView;

import com.bumptech.glide.Glide;
import com.file.app.R;
import com.file.app.model.GetConfig;
import com.file.app.uibase.BaseActivity;
import com.file.app.widget.ScrollWebView;

/***
 * 微信客服二维码
 */
public class WxActivity extends BaseActivity {
    ProgressBar main_progress;
    @Override
    public void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_wx);
        onInit();
    }

    @Override
    protected void onKeyBack() {
        onFinishActivity();
    }

    void onInit(){
        Intent intent = getIntent();
        String title = intent.getStringExtra("title");
        String content = intent.getStringExtra("content");

        AppCompatTextView txt_title = findViewById(R.id.txt_title);
        txt_title.setText(title);
        main_progress = findViewById(R.id.main_progress);
        AppCompatImageView but_left = findViewById(R.id.but_left);
        but_left.setVisibility(View.VISIBLE);
        but_left.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                onKeyBack();
            }
        });
        TextView but_return = findViewById(R.id.but_return);
        but_return.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                onKeyBack();
            }
        });
        WebView webview = findViewById(R.id.web_main);
        setWebView(webview);
        webview.loadData(content, "text/html", "utf-8");
        webview.setWebViewClient(new WebViewClient(){
            //开始加载网页
            @Override
            public void onPageStarted(WebView view, String url, Bitmap favicon) {
                super.onPageStarted(view, url, favicon);
                main_progress.setVisibility(View.VISIBLE);
            }

            //网页加载结束
            @Override
            public void onPageFinished(WebView view, String url) {
                super.onPageFinished(view, url);
                main_progress.setVisibility(View.INVISIBLE);
            }

        });
    }

    void setWebView(WebView webView){
        WebSettings webSetting = webView.getSettings();

        webSetting.setJavaScriptEnabled(true);
        webSetting.setJavaScriptCanOpenWindowsAutomatically(true);
        webSetting.setAllowFileAccess(true);
        webSetting.setLayoutAlgorithm( WebSettings.LayoutAlgorithm.NORMAL);
        webSetting.setUseWideViewPort(true);
        webSetting.setLoadWithOverviewMode(true);
        webSetting.setSupportMultipleWindows(true);
        webSetting.setAppCacheEnabled(true);
        webSetting.setDomStorageEnabled(true);
        webSetting.setGeolocationEnabled(true);
        webSetting.setDatabaseEnabled(true);
        webSetting.setSupportZoom(true);
        webSetting.setTextZoom(100);
//        webSetting.setBuiltInZoomControls(true);
//        webSetting.setDisplayZoomControls(false);
        webSetting.setAllowFileAccessFromFileURLs(true);

        webSetting.setUseWideViewPort(true);
        webSetting.setLayoutAlgorithm(WebSettings.LayoutAlgorithm.TEXT_AUTOSIZING);
        webSetting.setLoadWithOverviewMode(true);

    }
}