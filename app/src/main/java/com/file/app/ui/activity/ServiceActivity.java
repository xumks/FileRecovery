package com.file.app.ui.activity;

import android.content.Intent;
import android.os.Bundle;
import android.util.Log;
import android.view.View;

import androidx.appcompat.widget.AppCompatImageView;
import androidx.appcompat.widget.AppCompatTextView;

import com.file.app.R;
import com.file.app.uibase.BaseActivity;

public class ServiceActivity extends BaseActivity {

    @Override
    public void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_service);
        onInit();
    }

    void onInit(){
        Intent intent = getIntent();
        String content = intent.getStringExtra("content");
        String title = intent.getStringExtra("title");
        AppCompatTextView txt_title = findViewById(R.id.txt_title);
        txt_title.setText(title);

        AppCompatImageView but_left = findViewById(R.id.but_left);
        but_left.setVisibility(View.VISIBLE);
        but_left.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                onKeyBack();
            }
        });

        AppCompatTextView txt_content = findViewById(R.id.txt_content);
        txt_content.setText(content);

    }
    @Override
    protected void onKeyBack() {
        onFinishActivity();
    }
}