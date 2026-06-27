package com.file.app.ui.activity.music;

import android.content.Intent;
import android.media.MediaPlayer;
import android.os.Bundle;
import android.util.SparseBooleanArray;
import android.view.View;
import android.widget.AdapterView;
import android.widget.CheckBox;
import android.widget.CompoundButton;
import android.widget.ImageView;
import android.widget.ListView;
import android.widget.TextView;

import androidx.appcompat.widget.AppCompatImageView;
import androidx.appcompat.widget.AppCompatTextView;

import com.file.app.R;
import com.file.app.config.Configs;
import com.file.app.db.DbMain;
import com.file.app.event.NetEvent;
import com.file.app.tools.FileScanTask;
import com.file.app.ui.activity.DeriveActivity;
import com.file.app.ui.activity.LockActivity;
import com.file.app.ui.activity.music.adapter.MusicAdapter;
import com.file.app.ui.activity.music.item.MusicItem;
import com.file.app.ui.activity.office.item.OfficeItem;
import com.file.app.ui.activity.picture.RecoverPictureActivity;
import com.file.app.ui.activity.picture.item.PictureItem;
import com.file.app.uibase.BaseActivity;
import com.file.app.widget.DialogLoad;
import com.file.app.widget.DialogTips;

import org.xutils.ex.DbException;

import java.io.IOException;
import java.util.ArrayList;

/***
 * 音乐恢复列表预览
 */
public class RecoverMusicActivity extends BaseActivity {
    MusicAdapter adapter = null;
    MediaPlayer  mediaPlayer = null;
    int position =-1;
    ImageView no_list =null;
    ListView listView =null;
    @Override
    public void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_recovermusic);
        onInit();
    }

    void onInit() {
//        AppCompatTextView txt_title = findViewById(R.id.txt_title);
//        txt_title.setText("已恢复音乐");
        AppCompatImageView but_left = findViewById(R.id.but_left);
        but_left.setVisibility(View.VISIBLE);
        but_left.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                onKeyBack();
            }
        });
        no_list = findViewById(R.id.no_list);
        listView = findViewById(R.id.list_view);
        adapter = new MusicAdapter(this);
        listView.setAdapter(adapter);
        ScanFileTask();
        listView.setOnItemClickListener(new AdapterView.OnItemClickListener() {
            @Override
            public void onItemClick(AdapterView<?> adapterView, View view, int i, long l) {
            }
        });
        listView.setOnItemLongClickListener(new AdapterView.OnItemLongClickListener() {
            @Override
            public boolean onItemLongClick(AdapterView<?> adapterView, View view, int i, long l) {
                MusicItem item = (MusicItem) adapterView.getItemAtPosition(i);
                try {
                    if(position==i){
                        if (mediaPlayer!=null&&mediaPlayer.isPlaying()) {
                            mediaPlayer.pause();
                        }else{
                            mediaPlayer.start();
                        }
                    }else {
                        if(mediaPlayer!=null&&mediaPlayer.isPlaying()){
                            mediaPlayer.stop();
                            mediaPlayer.release();
                            mediaPlayer = null;
                        }
                        position = i;
                        mediaPlayer = new MediaPlayer();
                        mediaPlayer.setDataSource(item.getPath());
                        mediaPlayer.prepare();
                        mediaPlayer.setOnPreparedListener(new MediaPlayer.OnPreparedListener() {
                            @Override
                            public void onPrepared(MediaPlayer mediaPlayer) {
                                mediaPlayer.start();
                            }
                        });
                    }
                } catch (IOException e) {
                    e.printStackTrace();
                }
                return false;
            }
        });
        TextView txt_undertitle = findViewById(R.id.txt_undertitle);
//        txt_undertitle.setText("导出路径：手机存储/手机数据修复精灵/音乐");
        txt_undertitle.setText(String.format("导出路径：手机存储/%s/音乐",Configs.APP_NAME));

        CheckBox check_all = findViewById(R.id.check_all);
        check_all.setOnCheckedChangeListener(new CompoundButton.OnCheckedChangeListener() {
            @Override
            public void onCheckedChanged(CompoundButton compoundButton, boolean b) {
                if (b) {
                    for (int i = 0; i < adapter.getCount(); i++) {
                        listView.setItemChecked(i, true);
                    }
                } else {
                    for (int i = 0; i < adapter.getCount(); i++) {
                        listView.setItemChecked(i, false);
                    }
                }
            }
        });

        TextView but_reback = findViewById(R.id.but_reback);
        but_reback.setText("立即导出");
        but_reback.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                int count = listView.getCheckedItemCount();
                if(count<=0){
                    onToast("您未选择要导出的资源！");
                    return;
                }
                showProgressDialog("正在导出...");
                SparseBooleanArray checked = listView.getCheckedItemPositions();

                new Thread(new Runnable() {
                    public void run(){
                        for(int i = listView.getCount() - 1; i >= 0; i--) {
                            if(checked.get(i)) {
                                MusicItem item = adapter.getItem(i);
                                try {
                                    FileScanTask.copyFile(item.getPath(), Configs.MUSIC_PATH+item.getName());
                                } catch (Exception e) {
                                    e.printStackTrace();
                                }
                            }
                        }

                        runOnUiThread(new Runnable() {
                                          @Override
                                          public void run() {
                                              checked.clear();
                                              adapter.notifyDataSetChanged();
                                              hideProgressDialog(500, new NetEvent() {
                                                  @Override
                                                  public void onLoad(int state,String msg) {
                                                      Intent intent = new Intent(RecoverMusicActivity.this, DeriveActivity.class);
                                                      intent.putExtra("content",txt_undertitle.getText().toString());
                                                      startActivity(intent,false);
                                                  }
                                              });

                                          }
                                      }
                        );
                    }
                }).start();
            }
        });


    }

    void ScanFileTask(){
        try {
            ArrayList<MusicItem> list = (ArrayList<MusicItem>) DbMain.db().findAll(MusicItem.class);
            if(list!=null) {
                adapter.setList(list);
            }
            AppCompatTextView txt_title = findViewById(R.id.txt_title);
            int size = adapter.getCount();
            if(adapter.getCount()<=0){
                no_list.setVisibility(View.VISIBLE);
                listView.setVisibility(View.GONE);
                txt_title.setText("已恢复音乐");
            }else{
                no_list.setVisibility(View.GONE);
                listView.setVisibility(View.VISIBLE);
                txt_title.setText("已恢复"+size+"个音乐");
            }

        } catch (DbException e) {
            e.printStackTrace();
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