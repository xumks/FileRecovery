package com.file.app.ui.activity;

import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.AppCompatImageView;
import androidx.appcompat.widget.AppCompatTextView;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;

import com.file.app.R;
import com.file.app.uibase.BaseActivity;

/***
 * 帮助详情
 */
public class HelpActivity extends BaseActivity {

    @Override
    public  void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_help);
        onInit();
    }

    @Override
    protected void onKeyBack() {
        onFinishActivity();
    }
    void onInit(){
        Intent intent = getIntent();
        String content = intent.getStringExtra("content");
        AppCompatTextView txt_title = findViewById(R.id.txt_title);
        txt_title.setText("详情信息");

        AppCompatImageView but_left = findViewById(R.id.but_left);
        but_left.setVisibility(View.VISIBLE);
        but_left.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                onKeyBack();
            }
        });
    }
}