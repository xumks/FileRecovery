package com.file.app.ui.activity.music;

import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.AppCompatImageView;
import androidx.appcompat.widget.AppCompatTextView;

import android.content.Intent;
import android.graphics.drawable.Drawable;
import android.media.MediaPlayer;
import android.os.Bundle;
import android.view.View;
import android.widget.TextView;

import com.bumptech.glide.Glide;
import com.bumptech.glide.load.engine.DiskCacheStrategy;
import com.file.app.R;
import com.file.app.model.UmengModel;
import com.file.app.tools.FileScanTask;
import com.file.app.tools.Tools;
import com.file.app.ui.activity.picture.ImageActivity;
import com.file.app.uibase.BaseActivity;
import com.file.app.widget.ZoomImageView;

import java.io.File;

public class PlayMusicActivity extends BaseActivity {
    MediaPlayer mediaPlayer = null;
    @Override
    public void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_play_music);
        onInit();
    }

    void onInit(){
        AppCompatTextView txt_title = findViewById(R.id.txt_title);
        txt_title.setText("音乐试听");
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


            if(mediaPlayer!=null&&mediaPlayer.isPlaying()){
                mediaPlayer.stop();
                mediaPlayer.release();
                mediaPlayer = null;
            }
            mediaPlayer = new MediaPlayer();
            mediaPlayer.setDataSource(path);
            mediaPlayer.setLooping(true);
            mediaPlayer.prepare();

            mediaPlayer.setOnPreparedListener(new MediaPlayer.OnPreparedListener() {
                @Override
                public void onPrepared(MediaPlayer mediaPlayer) {
                    mediaPlayer.start();
                }
            });
            AppCompatTextView but_right = findViewById(R.id.but_right);
            but_right.setText("分享");
            Drawable icon = getResources().getDrawable(R.drawable.ic_fx);
            icon.setBounds(0,0,60,60);
            but_right.setCompoundDrawables(icon, null, null, null);
            but_right.setVisibility(View.VISIBLE);
            but_right.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View view) {
                    Tools.onSend(file,"audio/*", PlayMusicActivity.this);
                    UmengModel.sendUmEvent(PlayMusicActivity.this,"hf_fenxiang","音乐分享");
                }
            });
            String musictime = FileScanTask.getMusicTime(mediaPlayer.getDuration());
            String size = FileScanTask.getFileSize(PlayMusicActivity.this,file);
            String date = FileScanTask.getFileTime(file);
            TextView file_date = findViewById(R.id.file_date);
            file_date.setText(String.format("%s：%s","日期",date));
            TextView file_size = findViewById(R.id.file_size);
            file_size.setText(String.format("%s：%s","大小",size));
            TextView file_longtime = findViewById(R.id.file_longtime);
            file_longtime.setText(String.format("%s：%s","时长",musictime));
        }catch (Exception ex){
            ex.printStackTrace();
        }
    }
    @Override
    protected void onKeyBack() {
        onFinishActivity();
    }

    public void onDestroy() {
        super.onDestroy();
        if(mediaPlayer!=null&&mediaPlayer.isPlaying()){
            mediaPlayer.stop();
            mediaPlayer.release();
            mediaPlayer =null;
        }
    }
}