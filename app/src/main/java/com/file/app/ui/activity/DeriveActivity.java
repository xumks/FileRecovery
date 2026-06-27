package com.file.app.ui.activity;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.TextView;

import androidx.appcompat.widget.AppCompatImageView;
import androidx.appcompat.widget.AppCompatTextView;

import com.file.app.R;
import com.file.app.uibase.BaseActivity;

/***
 * 文件导出成功页面
 */
public class DeriveActivity extends BaseActivity {

    @Override
    public void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_derive);
        onInit();
    }
    void onInit(){
        AppCompatTextView txt_title = findViewById(R.id.txt_title);
        txt_title.setText("文件导出");
        AppCompatImageView but_left = findViewById(R.id.but_left);
        but_left.setVisibility(View.VISIBLE);
        but_left.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                onKeyBack();
            }
        });
        Intent intent = getIntent();;
        String content = intent.getStringExtra("content");
        TextView txt_content = findViewById(R.id.txt_content);
        txt_content.setText("已保存至路径下,\n您可以在手机文件管理器目录中查找。\n"+content);
        TextView but_ok = findViewById(R.id.but_ok);
        but_ok.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                onKeyBack();
            }
        });
    }

    @Override
    protected void onKeyBack() {
        onFinishActivity();
    }
}