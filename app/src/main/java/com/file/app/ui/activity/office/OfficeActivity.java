package com.file.app.ui.activity.office;

import android.content.Intent;
import android.os.Bundle;
import android.util.SparseBooleanArray;
import android.view.KeyEvent;
import android.view.View;
import android.view.inputmethod.EditorInfo;
import android.widget.AdapterView;
import android.widget.CheckBox;
import android.widget.CompoundButton;
import android.widget.EditText;
import android.widget.ListView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.widget.AppCompatImageView;
import androidx.appcompat.widget.AppCompatTextView;

import com.file.app.R;
import com.file.app.config.Configs;
import com.file.app.db.DbMain;
import com.file.app.event.NetEvent;
import com.file.app.event.PaidEvent;
import com.file.app.model.PayStatus;
import com.file.app.model.User;
import com.file.app.tools.FileScanListener;
import com.file.app.tools.FileScanTask;
import com.file.app.tools.Tools;
import com.file.app.ui.activity.LockActivity;
import com.file.app.ui.activity.music.MusicActivity;
import com.file.app.ui.activity.music.item.MusicItem;
import com.file.app.ui.activity.office.adapter.OfficeAdapter;
import com.file.app.ui.activity.office.item.OfficeItem;
import com.file.app.ui.activity.paid.PaidActivity;
import com.file.app.uibase.BaseActivity;
import com.file.app.widget.CustSpinner;
import com.file.app.widget.DialogLoad;
import com.file.app.widget.DialogTips;
import com.tencent.smtt.export.external.TbsCoreSettings;
import com.tencent.smtt.sdk.QbSdk;
import com.tencent.smtt.sdk.ValueCallback;

import org.angmarch.views.NiceSpinner;
import org.angmarch.views.OnSpinnerItemSelectedListener;
import org.xutils.ex.DbException;

import java.io.File;
import java.text.DecimalFormat;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.List;

/***
 * 文档文件列表预览
 */
public class OfficeActivity extends BaseActivity {
    OfficeAdapter adapter =null;
    DialogLoad dialogLoad =null;
    AppCompatTextView txt_title;

    ArrayList<OfficeItem> list = new ArrayList<OfficeItem>();

    @Override
    public void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_office);
        onInit();
    }

    void onRecovery(){
        try {
//            User user = DbMain.db().findFirst(User.class);
//            if(user.getVip_level()>0) {
            PayStatus payStatus = DbMain.db().findFirst(PayStatus.class);
            if(payStatus.status_rm||payStatus.status_hx) {
                Intent intent = new Intent(OfficeActivity.this, RecoverOfficeActivity.class);
                startActivity(intent,false);
            }else{
                Intent intent = new Intent(OfficeActivity.this, LockActivity.class);
                intent.putExtra("viewid",3);
                startActivity(intent,false);
            }
        } catch (DbException e) {
            e.printStackTrace();
        }
    }
    void onInit(){
        txt_title = findViewById(R.id.txt_title);
        txt_title.setText("文档预览");

        AppCompatImageView but_left = findViewById(R.id.but_left);
        but_left.setVisibility(View.VISIBLE);
        but_left.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                onKeyBack();
            }
        });
        AppCompatTextView but_right = findViewById(R.id.but_right);
        but_right.setVisibility(View.VISIBLE);
        but_right.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                onRecovery();
            }
        });


        ListView listView = findViewById(R.id.list_view);
        adapter = new OfficeAdapter(this);
        listView.setAdapter(adapter);

        listView.setOnItemClickListener(new AdapterView.OnItemClickListener() {
            @Override
            public void onItemClick(AdapterView<?> adapterView, View view, int i, long l) {

            }
        });
        listView.setOnItemLongClickListener(new AdapterView.OnItemLongClickListener() {
            @Override
            public boolean onItemLongClick(AdapterView<?> adapterView, View view, int i, long l) {
                try {
//                    User user = DbMain.db().findFirst(User.class);
//                    if(user.getVip_level()>0) {
                    PayStatus payStatus = DbMain.db().findFirst(PayStatus.class);
                    if(payStatus.status_rm||payStatus.status_hx) {
                        OfficeItem item = (OfficeItem) adapterView.getItemAtPosition(i);
                        // 在调用TBS初始化、创建WebView之前进行如下配置
                        HashMap map = new HashMap();
                        map.put(TbsCoreSettings.TBS_SETTINGS_USE_SPEEDY_CLASSLOADER, true);
                        map.put(TbsCoreSettings.TBS_SETTINGS_USE_DEXLOADER_SERVICE, true);
                        QbSdk.initTbsSettings(map);
                        QbSdk.canOpenFile(OfficeActivity.this, item.getPath(), new ValueCallback<Boolean>() {
                            @Override
                            public void onReceiveValue(Boolean aBoolean) {

                            }
                        });
                    }else{
                        Intent intent = new Intent(OfficeActivity.this, PaidActivity.class);
                        intent.putExtra("id","2,3,1");
                        startActivity(intent,false);
                    }
            } catch (Exception e) {
                e.printStackTrace();
            }

                return false;
            }
        });
        NiceSpinner file_from = findViewById(R.id.sp_t0);
        file_from.setVisibility(View.VISIBLE);
//        file_from.attachDataSource(Arrays.asList(getResources().getTextArray(R.array.office_from)));
        List<CharSequence> filelist = Arrays.asList(getResources().getTextArray(R.array.office_from));
        file_from.attachDataSource(filelist);
        file_from.setOnSpinnerItemSelectedListener(new OnSpinnerItemSelectedListener() {
            @Override
            public void onItemSelected(NiceSpinner parent, View view, int position, long id) {
                if(adapter!=null) {
                    for(int i = adapter.getCount() - 1; i >= 0; i--) {
                        listView.setItemChecked(i,false);
                    }
                    adapter.clearList();
                    for (OfficeItem item : list) {
                        if(position==0){
                            adapter.setItem(item);
                        }else {
                            if (position ==item.getPathtype()) {
                                adapter.setItem(item);
                            }
                        }
                    }
                    listView.smoothScrollToPosition(0);
                    adapter.notifyDataSetChanged();
                    if(adapter.getCount()<=0){
                        onToast("未找到对应资源");
                        adapter.clearList();
                        txt_title.setText("文件预览");
                    }else{
//                        txt_title.setText("文件总数:"+adapter.getCount());

                        txt_title.setText(String.format("%s(%d个)",filelist.get(position),adapter.getCount()));
                    }
                }
            }
        });

        NiceSpinner picture_size = findViewById(R.id.sp_t1);
        picture_size.setVisibility(View.VISIBLE);
        picture_size.attachDataSource(Arrays.asList(getResources().getTextArray(R.array.file_day)));
        picture_size.setOnSpinnerItemSelectedListener(new OnSpinnerItemSelectedListener() {
            @Override
            public void onItemSelected(NiceSpinner parent, View view, int position, long id) {
                if(adapter!=null) {
                    for(int i = adapter.getCount() - 1; i >= 0; i--) {
                        listView.setItemChecked(i,false);
                    }
                    adapter.clearList();
                    for (OfficeItem item : list) {
                        if (position == item.getDatetype()) {
                            adapter.setItem(item);
                        }
                    }
                    listView.smoothScrollToPosition(0);
                    adapter.notifyDataSetChanged();
                    if(adapter.getCount()<=0){
                        onToast("未找到对应资源");
                        adapter.clearList();
                        txt_title.setText("文件预览");
                    }else{
//                        txt_title.setText("文件总数:"+adapter.getCount());
                        txt_title.setText(String.format("文件(%d个)",adapter.getCount()));
                    }
                }
            }
        });

        EditText file_search = findViewById(R.id.sp_e0);
        file_search.setVisibility(View.VISIBLE);
        file_search.setOnEditorActionListener(new TextView.OnEditorActionListener() {
            @Override
            public boolean onEditorAction(TextView v, int actionId, KeyEvent event) {
                if (actionId == EditorInfo.IME_ACTION_SEARCH) {
                    Tools.hideKeyboard(v);
                    String msg = v.getText().toString();
                    v.setText("");
                    if(adapter!=null) {
                        for(int i = adapter.getCount() - 1; i >= 0; i--) {
                            listView.setItemChecked(i,false);
                        }
                        adapter.clearList();
                        for (OfficeItem item : list) {
                            if ( item.getName().contains(msg)) {
                                adapter.setItem(item);
                            }
                        }
                        if(adapter.getCount()<=0){
                            onToast("未找到对应资源");
                            adapter.clearList();
                            txt_title.setText("文件预览");
                        }else{
//                            txt_title.setText("文件总数:"+adapter.getCount());
                            txt_title.setText(String.format("文件(%d个)",adapter.getCount()));
                        }
                    }
                    return true;
                }
                return false;
            }
        });


        TextView txt_undertitle = findViewById(R.id.txt_undertitle);
        txt_undertitle.setText("开通会员 长按可查看文档");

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
        TextView but_delete = findViewById(R.id.but_delete);
        but_delete.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                int count = listView.getCheckedItemCount();
                if(count<=0){
                    onToast("您未选择要删除的资源！");
                    return;
                }
                new DialogTips(OfficeActivity.this, new DialogTips.onClickCallback() {
                    @Override
                    public void onCall(DialogTips dialogTips,int type) {
                        switch (type) {
                            case DialogTips.TYPE_BTN_LEFT:
                                dialogTips.dismiss();
                                onToast("取消");
                                break;
                            case DialogTips.TYPE_BTN_RIGHT:
                                dialogTips.dismiss();
                                showProgressDialog("正在删除...");
                                SparseBooleanArray checked = listView.getCheckedItemPositions();
                                for(int i = listView.getCount() - 1; i >= 0; i--) {
                                    if(checked.get(i)) {
                                        OfficeItem item = adapter.getItem(i);
                                        FileScanTask.onFileDelete(item.getPath());
                                        adapter.delete(item);
                                        listView.setItemChecked(i,false);
                                    }
                                }
                                checked.clear();
                                adapter.notifyDataSetChanged();
                                hideProgressDialog(1000, new NetEvent() {
                                    @Override
                                    public void onLoad(int state,String msg) {
                                        onToast("文档删除成功");
                                        int size = adapter.getCount();
                                        if(size>0) {
//                                            txt_title.setText("文件总数:" + size);
                                            txt_title.setText(String.format("文件(%d个)",size));
                                        }else{
                                            txt_title.setText("文件预览");
                                        }
                                    }
                                });
                                break;
                        }
                    }
                },-1, "温馨提示", "确定要彻底删除吗？", "取消", "删除").show();
            }
        });
        TextView but_reback = findViewById(R.id.but_reback);
        but_reback.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                int count = listView.getCheckedItemCount();
                if(count<=0){
                    onToast("您未选择要恢复的资源！");
                    return;
                }
                showProgressDialog("正在恢复...");
                SparseBooleanArray checked = listView.getCheckedItemPositions();
                for(int i = listView.getCount() - 1; i >= 0; i--) {
                    if(checked.get(i)) {
                        try {
                            OfficeItem item = adapter.getItem(i);
                            DbMain.db().saveOrUpdate(item);
                            listView.setItemChecked(i,false);
                        } catch (DbException e) {
                            e.printStackTrace();
                        }
                    }
                }
                checked.clear();
                hideProgressDialog(1000, new NetEvent() {
                    @Override
                    public void onLoad(int state,String msg) {
                        new DialogTips(OfficeActivity.this, new DialogTips.onClickCallback() {
                            @Override
                            public void onCall(DialogTips dialogTips,int type) {
                                switch (type) {
                                    case DialogTips.TYPE_BTN_LEFT:
                                        dialogTips.dismiss();
                                        break;
                                    case DialogTips.TYPE_BTN_RIGHT:
                                        dialogTips.dismiss();
                                        onRecovery();
                                        break;
                                }
                            }
                        },R.drawable.ic_b13,"温馨提示","所选文件恢复成功","取消","去看看").show();
                    }
                });

            }
        });

        dialogLoad = new DialogLoad(this, new DialogLoad.onClickCallback() {
            @Override
            public void onCall() {
                FileScanTask.setState(FileScanTask.STATE_PAUSED);

                new DialogTips(OfficeActivity.this, new DialogTips.onClickCallback() {
                    @Override
                    public void onCall(DialogTips dialogTips,int type) {
                        switch (type) {
                            case DialogTips.TYPE_BTN_LEFT:
                                dialogTips.dismiss();
                                FileScanTask.setState(FileScanTask.STATE_CANCELED);
                                break;
                            case DialogTips.TYPE_BTN_RIGHT:
                                FileScanTask.setState(FileScanTask.STATE_RUN);
                                dialogTips.dismiss();
                                dialogLoad.show();
                                break;
                        }
                    }
                },-1, "温馨提示", "正在扫描中，确认要停止扫描？", "立即停止", "继续扫描").show();
            }
        });

        ScanFileTask();
    }
    @Override
    protected void onKeyBack() {
        if(adapter.getCount()>0) {
            new DialogTips(OfficeActivity.this, new DialogTips.onClickCallback() {
                @Override
                public void onCall(DialogTips dialogTips,int type) {
                    switch (type) {
                        case DialogTips.TYPE_BTN_LEFT:
                            dialogTips.dismiss();
                            onFinishActivity();
                            break;
                        case DialogTips.TYPE_BTN_RIGHT:
                            dialogTips.dismiss();
                            break;
                    }
                }
            }, -1, "温馨提示", "再次进入需要重新扫描，确认要离开恢复区吗？", "放弃数据", "继续恢复").show();
        }else{
            onFinishActivity();
        }
    }

    void ScanFileTask(){
        list.clear();
        FileScanTask.onScanFile(FileScanTask.FILE_OFFIECE, new FileScanListener() {
            @Override
            public void onScanFile(File file,int count) {
                runOnUiThread(new Runnable() {
                    @Override
                    public void run() {
                        OfficeItem  item = new OfficeItem();
                        item.setPath(file.getPath());
                        item.setName(file.getName());
                        item.setTime(FileScanTask.getFileTime(file));
                        item.setSizetype(FileScanTask.getSizeType(file));
                        item.setDatetype(FileScanTask.getTimeType(file));
                        item.setPathtype(FileScanTask.getFileFromType(file.getName()));
                        adapter.setItem(item);
                        list.add(item);
                        dialogLoad.setTextLoad(count);
//                        txt_title.setText("文件总数:"+count);
                        txt_title.setText(String.format("文件(%d个)",count));
                    }
                });
            }

            @Override
            public void onProgress(float progress) {
                runOnUiThread(new Runnable() {
                    @Override
                    public void run() {
                        float curt = progress*100f;
                        DecimalFormat fnum = new DecimalFormat("##0.00");
                        String sprogress = fnum.format(curt);
                        dialogLoad.setProgressBar(sprogress);
                    }
                });
            }

            @Override
            public void onSuccess() {
                runOnUiThread(new Runnable() {
                    @Override
                    public void run() {
                        dialogLoad.dismiss();
                        try {
//                            User user = DbMain.db().findFirst(User.class);
//                            if(user.getVip_level()<=0){
                            PayStatus payStatus = DbMain.db().findFirst(PayStatus.class);
                            if(!payStatus.status_rm&&!payStatus.status_hx) {
                                new DialogTips(OfficeActivity.this, new DialogTips.onClickCallback() {
                                    @Override
                                    public void onCall(DialogTips dialogTips, int type) {
                                        switch (type) {
                                            case DialogTips.TYPE_BTN_LEFT:
                                                FileScanTask.setState(FileScanTask.STATE_CANCELED);
                                                dialogTips.dismiss();
//                                            onFinishActivity();
                                                break;
                                            case DialogTips.TYPE_BTN_RIGHT:
                                                dialogTips.dismiss();
                                                Intent intent = new Intent(OfficeActivity.this, PaidActivity.class);
                                                intent.putExtra("id","2,3,1");
                                                startActivity(intent, false);
                                                break;
                                        }
                                    }
                                }, -1, "温馨提示", "当前为快速扫描仅显示部分文件开通会员解锁扫描全部", "取消扫描", "立即开通").show();
                            }
                        } catch (DbException e) {
                            e.printStackTrace();
                        }


                    }
                });

            }

            @Override
            public void onFailed() {

            }

            @Override
            public void onPaid() {

            }

            @Override
            public void onPaused() {

            }

            @Override
            public void onCanceled() {

            }
        });
        dialogLoad.show();
    }


    private String getMIMEType(File file) {

        String type = "*/*";
        String fName = file.getName();
        // 获取后缀名前的分隔符"."在fName中的位置。
        int dotIndex = fName.lastIndexOf(".");
        if (dotIndex < 0) {
            return type;
        }
        /* 获取文件的后缀名 */
        String end = fName.substring(dotIndex, fName.length()).toLowerCase();
        if (end == "")
            return type;
        // 在MIME和文件类型的匹配表中找到对应的MIME类型。
        for (int i = 0; i < MIME_MapTable.length; i++) {
            if (end.equals(MIME_MapTable[i][0]))
                type = MIME_MapTable[i][1];
        }
        return type;
    }

    private final String[][] MIME_MapTable = {
            // {后缀名，MIME类型}
            {".3gp", "video/3gpp"},
            {".apk", "application/vnd.android.package-archive"},
            {".asf", "video/x-ms-asf"},
            {".avi", "video/x-msvideo"},
            {".bin", "application/octet-stream"},
            {".bmp", "image/bmp"},
            {".c", "text/plain"},
            {".class", "application/octet-stream"},
            {".conf", "text/plain"},
            {".cpp", "text/plain"},
            {".doc", "application/msword"},
            {".docx",
                    "application/vnd.openxmlformats-officedocument.wordprocessingml.document"},
            {".xls", "application/vnd.ms-excel"},
            {".xlsx",
                    "application/vnd.openxmlformats-officedocument.spreadsheetml.sheet"},
            {".exe", "application/octet-stream"},
            {".gif", "image/gif"},
            {".gtar", "application/x-gtar"},
            {".gz", "application/x-gzip"},
            {".h", "text/plain"},
            {".htm", "text/html"},
            {".html", "text/html"},
            {".jar", "application/java-archive"},
            {".java", "text/plain"},
            {".jpeg", "image/jpeg"},
            {".jpg", "image/jpeg"},
            {".js", "application/x-javascript"},
            {".log", "text/plain"},
            {".m3u", "audio/x-mpegurl"},
            {".m4a", "audio/mp4a-latm"},
            {".m4b", "audio/mp4a-latm"},
            {".m4p", "audio/mp4a-latm"},
            {".m4u", "video/vnd.mpegurl"},
            {".m4v", "video/x-m4v"},
            {".mov", "video/quicktime"},
            {".mp2", "audio/x-mpeg"},
            {".mp3", "audio/x-mpeg"},
            {".mp4", "video/mp4"},
            {".mpc", "application/vnd.mpohun.certificate"},
            {".mpe", "video/mpeg"},
            {".mpeg", "video/mpeg"},
            {".mpg", "video/mpeg"},
            {".mpg4", "video/mp4"},
            {".mpga", "audio/mpeg"},
            {".msg", "application/vnd.ms-outlook"},
            {".ogg", "audio/ogg"},
            {".pdf", "application/pdf"},
            {".png", "image/png"},
            {".pps", "application/vnd.ms-powerpoint"},
            {".ppt", "application/vnd.ms-powerpoint"},
            {".pptx",
                    "application/vnd.openxmlformats-officedocument.presentationml.presentation"},
            {".prop", "text/plain"}, {".rc", "text/plain"},
            {".rmvb", "audio/x-pn-realaudio"}, {".rtf", "application/rtf"},
            {".sh", "text/plain"}, {".tar", "application/x-tar"},
            {".tgz", "application/x-compressed"}, {".txt", "text/plain"},
            {".wav", "audio/x-wav"}, {".wma", "audio/x-ms-wma"},
            {".wmv", "audio/x-ms-wmv"},
            {".wps", "application/vnd.ms-works"}, {".xml", "text/plain"},
            {".z", "application/x-compress"},
            {".zip", "application/x-zip-compressed"}, {"", "*/*"}};

    private String parseFormat(String fileName) {
        return fileName.substring(fileName.lastIndexOf(".") + 1);
    }



}