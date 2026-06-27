package com.file.app.ui.activity.picture;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.AppCompatImageView;
import androidx.appcompat.widget.AppCompatTextView;

import android.content.Intent;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.graphics.drawable.Drawable;
import android.os.Bundle;
import android.os.StrictMode;
import android.util.Log;
import android.view.View;
import android.widget.TextView;

import com.bumptech.glide.Glide;
import com.bumptech.glide.load.DataSource;
import com.bumptech.glide.load.engine.DiskCacheStrategy;
import com.bumptech.glide.load.engine.GlideException;
import com.bumptech.glide.request.RequestListener;
import com.bumptech.glide.request.target.CustomTarget;
import com.bumptech.glide.request.target.SimpleTarget;
import com.bumptech.glide.request.target.Target;
import com.bumptech.glide.request.transition.Transition;
import com.file.app.R;
import com.file.app.model.UmengModel;
import com.file.app.tools.FileScanTask;
import com.file.app.tools.Tools;
import com.file.app.ui.activity.music.PlayMusicActivity;
import com.file.app.uibase.BaseActivity;
import com.file.app.widget.ZoomImageView;

import java.io.File;

public class ImageActivity extends BaseActivity {

    @Override
    public void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_image);

        onInit();
    }

    @Override
    protected void onKeyBack() {
        onFinishActivity();
    }

    void onInit(){
        AppCompatTextView txt_title = findViewById(R.id.txt_title);
        txt_title.setText("图片预览");

        AppCompatImageView but_left = findViewById(R.id.but_left);
        but_left.setVisibility(View.VISIBLE);
        but_left.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                onKeyBack();
            }
        });

        try {
            Intent intent = getIntent();
            String path = intent.getStringExtra("path");
            File file = new File(path);
            String size = FileScanTask.getFileSize(ImageActivity.this,file);
            String date = FileScanTask.getFileTime(file);
            TextView file_date = findViewById(R.id.file_date);
            file_date.setText(String.format("%s：%s","日期",date));
            TextView file_size = findViewById(R.id.file_size);
            file_size.setText(String.format("%s：%s","大小",size));
            TextView file_longtime = findViewById(R.id.file_longtime);

            ZoomImageView img_main = findViewById(R.id.img_main);
            Glide.with(this).asDrawable().diskCacheStrategy(DiskCacheStrategy.ALL).load(path).into(img_main);
            //获取图片真正的宽高
            Glide.with(this)
                    .asBitmap()
                    .load(path)
                    .into(new CustomTarget<Bitmap>() {
                        @Override
                        public void onResourceReady(@NonNull Bitmap bitmap, @Nullable Transition<? super Bitmap> transition) {
                          int  width = bitmap.getWidth();
                          int  height = bitmap.getHeight();
                          file_longtime.setText(String.format("%s：%d x %d","尺寸",width,height));
                        }
                        @Override
                        public void onLoadCleared(@Nullable Drawable drawable) {

                        }
                    });

//            Glide.with(this).asBitmap().listener(new RequestListener<Bitmap>() {
//                @Override
//                public boolean onLoadFailed(@Nullable GlideException e, Object model, Target<Bitmap> target, boolean isFirstResource) {
//                    return false;
//                }
//
//                @Override
//                public boolean onResourceReady(Bitmap bitmap, Object model, Target<Bitmap> target, DataSource dataSource, boolean isFirstResource) {
//                    int width = bitmap.getWidth();
//                    int height = bitmap.getHeight();
//                    file_longtime.setText(String.format("%s：%d x %d","尺寸",width,height));
//                    return false;
//                }
//            }).diskCacheStrategy(DiskCacheStrategy.ALL).load(path).into(img_main);
            AppCompatTextView but_right = findViewById(R.id.but_right);
            but_right.setText("分享");
            Drawable icon = getResources().getDrawable(R.drawable.ic_fx);
            icon.setBounds(0,0,60,60);
            but_right.setCompoundDrawables(icon, null, null, null);
            but_right.setVisibility(View.VISIBLE);
            but_right.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View view) {
                    Tools.onSend(file,"image/*",ImageActivity.this);
                    UmengModel.sendUmEvent(ImageActivity.this,"hf_fenxiang","图片分享");
                }
            });

        }catch (Exception ex){
            ex.printStackTrace();
        }



    }
}