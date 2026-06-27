package com.file.app.ui.activity.video;

import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.AppCompatImageView;
import androidx.appcompat.widget.AppCompatTextView;

import android.content.Intent;
import android.graphics.drawable.Drawable;
import android.media.MediaMetadataRetriever;
import android.net.Uri;
import android.os.Bundle;
import android.text.TextUtils;
import android.util.Log;
import android.view.View;
import android.widget.TextView;
import android.widget.Toast;
import android.widget.VideoView;

import com.file.app.R;
import com.file.app.model.UmengModel;
import com.file.app.tools.FileScanTask;
import com.file.app.tools.Tools;
import com.file.app.ui.activity.picture.ImageActivity;
import com.file.app.uibase.BaseActivity;
import com.file.app.widget.FullscreenVideoView;

import java.io.File;

public class PlayVideoActivity extends BaseActivity {
    VideoView play_video =null;
    @Override
    public void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_play_video);
        onInit();
    }

    void onInit(){
        try {
            AppCompatTextView txt_title = findViewById(R.id.txt_title);
            txt_title.setText("视频预览");

            AppCompatImageView but_left = findViewById(R.id.but_left);
            but_left.setVisibility(View.VISIBLE);
            but_left.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View view) {
                    onKeyBack();
                }
            });

            Intent intent = getIntent();
            String path = intent.getStringExtra("path");
            File file = new File(path);

            TextView file_longtime = findViewById(R.id.file_longtime);

            play_video = findViewById(R.id.play_video);
            play_video.setVideoPath(path);
            play_video.setOnPreparedListener(mp -> mp.start());
            play_video.setOnCompletionListener(mp -> {
                mp.setLooping(true);
                mp.start();
            });
            MediaMetadataRetriever mmr = new MediaMetadataRetriever();
            mmr.setDataSource(path);
            String duration = mmr.extractMetadata(MediaMetadataRetriever.METADATA_KEY_DURATION);
            if (!TextUtils.isEmpty(duration)) {
                String musictime = FileScanTask.getMusicTime(Long.parseLong(duration));
                file_longtime.setText(String.format("%s：%s", "时长", musictime));
            }
            AppCompatTextView but_right = findViewById(R.id.but_right);
            but_right.setText("分享");
            Drawable icon = getResources().getDrawable(R.drawable.ic_fx);
            icon.setBounds(0, 0, 60, 60);
            but_right.setCompoundDrawables(icon, null, null, null);

            but_right.setVisibility(View.VISIBLE);
            but_right.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View view) {
                    Tools.onSend(file, "video/*", PlayVideoActivity.this);
                    UmengModel.sendUmEvent(PlayVideoActivity.this, "hf_fenxiang", "视频分享");
                }
            });

            play_video.setOnErrorListener((mp, what, extra) -> {
                Toast.makeText(PlayVideoActivity.this, "节目无法播放", Toast.LENGTH_LONG).show();
                return true;
            });


            String size = FileScanTask.getFileSize(PlayVideoActivity.this, file);
            String date = FileScanTask.getFileTime(file);
            TextView file_date = findViewById(R.id.file_date);
            file_date.setText(String.format("%s：%s", "日期", date));
            TextView file_size = findViewById(R.id.file_size);
            file_size.setText(String.format("%s：%s", "大小", size));

        }catch (Exception ex){
            ex.printStackTrace();
        }
    }
    @Override
    protected void onKeyBack() {
        onFinishActivity();
    }

    public void onDestroy(){
        super.onDestroy();
        if(play_video!=null&&play_video.isPlaying()){
            play_video.resume();
            play_video.stopPlayback();
            play_video =null;
        }
    }
}