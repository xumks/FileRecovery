package com.file.app.ui.activity.video;

import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.util.SparseBooleanArray;
import android.view.View;
import android.widget.AdapterView;
import android.widget.CheckBox;
import android.widget.CompoundButton;
import android.widget.GridView;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.appcompat.widget.AppCompatImageView;
import androidx.appcompat.widget.AppCompatTextView;

import com.file.app.R;
import com.file.app.config.Configs;
import com.file.app.db.DbMain;
import com.file.app.event.NetEvent;
import com.file.app.tools.FileScanTask;
import com.file.app.tools.FileUtils;
import com.file.app.ui.activity.DeriveActivity;
import com.file.app.ui.activity.LockActivity;
import com.file.app.ui.activity.video.adapter.VideoAdapter;
import com.file.app.ui.activity.video.item.VideoItem;
import com.file.app.uibase.BaseActivity;
import com.file.app.widget.DialogTips;

import org.xutils.ex.DbException;

import java.io.File;
import java.util.ArrayList;

/***
 * 恢复视频列表预览
 */
public class RecoverVideoActivity extends BaseActivity {
    VideoAdapter adapter =null;
    GridView listView =null;
    ImageView no_list =null;
    @Override
    public void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_recovervideo);
        onInit();
    }

    void onInit(){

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
        adapter = new VideoAdapter(this);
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
                VideoItem item = (VideoItem) adapterView.getItemAtPosition(i);
                Intent intent = new Intent(RecoverVideoActivity.this,PlayVideoActivity.class);
                intent.putExtra("path",item.getPath());
                startActivity(intent,false);
                return false;
            }
        });
        TextView txt_undertitle = findViewById(R.id.txt_undertitle);
//        txt_undertitle.setText("导出路径：手机存储/手机数据修复精灵/视频");
        txt_undertitle.setText(String.format("导出路径：手机存储/%s/视频",Configs.APP_NAME));

        CheckBox check_all = findViewById(R.id.check_all);
        check_all.setOnCheckedChangeListener(new CompoundButton.OnCheckedChangeListener() {
            @Override
            public void onCheckedChanged(CompoundButton compoundButton, boolean b) {
                if(b){
                    for(int i=0;i<adapter.getCount();i++) {
                        listView.setItemChecked(i,true);
                    }
                }else{
                    for(int i=0;i<adapter.getCount();i++) {
                        listView.setItemChecked(i,false);
                    }
                }
            }
        });

        TextView but_reback = findViewById(R.id.but_reback);
        but_reback.setText("导出相册");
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
                                VideoItem item = adapter.getItem(i);
                                try {
                                    FileScanTask.copyFile(item.getPath(), Configs.VIDEO_PATH+item.getName());
                                    FileUtils.saveVideo(RecoverVideoActivity.this,new File(Configs.VIDEO_PATH+item.getName()));
                                } catch (Exception e) {
                                    e.printStackTrace();
                                }
                            }
                        }
                        Intent intent = new Intent(Intent.ACTION_MEDIA_SCANNER_SCAN_FILE);
                        Uri uri = Uri.fromFile(new File(Configs.VIDEO_PATH));
                        intent.setData(uri);
                        sendBroadcast(intent);

                        runOnUiThread(new Runnable() {
                                          @Override
                                          public void run() {
                                              checked.clear();
                                              adapter.notifyDataSetChanged();
                                              hideProgressDialog(500, new NetEvent() {
                                                  @Override
                                                  public void onLoad(int state,String msg) {
                                                      Intent intent = new Intent(RecoverVideoActivity.this, DeriveActivity.class);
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
    @Override
    protected void onKeyBack() {
        onFinishActivity();
    }

    void ScanFileTask(){
        try {
            ArrayList<VideoItem> list = (ArrayList<VideoItem>) DbMain.db().findAll(VideoItem.class);

            if(list!=null) {
                adapter.setList(list);
            }
            int size = adapter.getCount();
            AppCompatTextView txt_title = findViewById(R.id.txt_title);
            if(adapter.getCount()<=0){
                no_list.setVisibility(View.VISIBLE);
                listView.setVisibility(View.GONE);
                txt_title.setText("已恢复视频");
            }else{
                no_list.setVisibility(View.GONE);
                listView.setVisibility(View.VISIBLE);
                txt_title.setText("已恢复"+size+"个视频");
            }
        } catch (DbException e) {
            e.printStackTrace();
        }
    }

}