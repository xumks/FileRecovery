package com.file.app.ui.activity.office;

import android.content.Intent;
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
import com.file.app.ui.activity.office.adapter.OfficeAdapter;
import com.file.app.ui.activity.office.item.OfficeItem;
import com.file.app.ui.activity.picture.RecoverPictureActivity;
import com.file.app.ui.activity.picture.item.PictureItem;
import com.file.app.uibase.BaseActivity;
import com.file.app.widget.DialogLoad;
import com.file.app.widget.DialogTips;
import com.tencent.smtt.export.external.TbsCoreSettings;
import com.tencent.smtt.sdk.QbSdk;
import com.tencent.smtt.sdk.ValueCallback;

import org.xutils.ex.DbException;

import java.util.ArrayList;
import java.util.HashMap;

public class RecoverOfficeActivity extends BaseActivity {
    OfficeAdapter adapter =null;
    ImageView no_list =null;
    ListView listView =null;
    @Override
    public void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_recoveroffice);
        onInit();
    }

    void onInit(){
//        AppCompatTextView txt_title = findViewById(R.id.txt_title);
//        txt_title.setText("已恢复文件");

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
        adapter = new OfficeAdapter(this);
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
                OfficeItem item = (OfficeItem) adapterView.getItemAtPosition(i);
                // 在调用TBS初始化、创建WebView之前进行如下配置
                HashMap map = new HashMap();
                map.put(TbsCoreSettings.TBS_SETTINGS_USE_SPEEDY_CLASSLOADER, true);
                map.put(TbsCoreSettings.TBS_SETTINGS_USE_DEXLOADER_SERVICE, true);
                QbSdk.initTbsSettings(map);
                QbSdk.canOpenFile(RecoverOfficeActivity.this, item.getPath(), new ValueCallback<Boolean>() {
                    @Override
                    public void onReceiveValue(Boolean aBoolean) {

                    }
                });
                return false;
            }
        });

        TextView txt_undertitle = findViewById(R.id.txt_undertitle);
//        txt_undertitle.setText("导出路径：手机存储/手机数据修复精灵/文档");
        txt_undertitle.setText(String.format("导出路径：手机存储/%s/文档",Configs.APP_NAME));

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
                                OfficeItem item = adapter.getItem(i);
                                try {
                                    FileScanTask.copyFile(item.getPath(), Configs.OFFICE_PATH +item.getName());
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
                                                      Intent intent = new Intent(RecoverOfficeActivity.this, DeriveActivity.class);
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
            ArrayList<OfficeItem> list = (ArrayList<OfficeItem>) DbMain.db().findAll(OfficeItem.class);
            if(list!=null) {
                adapter.setList(list);
            }
            AppCompatTextView txt_title = findViewById(R.id.txt_title);
            int size = adapter.getCount();
            if(adapter.getCount()<=0){
                no_list.setVisibility(View.VISIBLE);
                listView.setVisibility(View.GONE);
                txt_title.setText("已恢复文本");
            }else{
                no_list.setVisibility(View.GONE);
                listView.setVisibility(View.VISIBLE);
                txt_title.setText("已恢复"+size+"个文本");
            }
        } catch (DbException e) {
            e.printStackTrace();
        }
    }



    private String parseFormat(String fileName) {
        return fileName.substring(fileName.lastIndexOf(".") + 1);
    }



}