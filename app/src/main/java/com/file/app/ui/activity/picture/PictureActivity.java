package com.file.app.ui.activity.picture;

import androidx.appcompat.widget.AppCompatImageView;
import androidx.appcompat.widget.AppCompatTextView;

import android.content.Intent;
import android.os.Bundle;
import android.util.SparseBooleanArray;
import android.view.View;
import android.widget.AdapterView;
import android.widget.CheckBox;
import android.widget.CompoundButton;
import android.widget.GridView;
import android.widget.PopupWindow;
import android.widget.TextView;
import android.widget.Toast;

import com.file.app.R;
import com.file.app.config.Configs;
import com.file.app.db.DbMain;
import com.file.app.event.NetEvent;
import com.file.app.event.PaidEvent;
import com.file.app.model.PayStatus;
import com.file.app.model.User;
import com.file.app.tools.FileScanListener;
import com.file.app.tools.FileScanTask;
import com.file.app.ui.activity.LockActivity;
import com.file.app.ui.activity.MainActivity;
import com.file.app.ui.activity.paid.PaidActivity;
import com.file.app.ui.activity.picture.adapter.PictureAdapter;
import com.file.app.ui.activity.picture.item.PictureItem;
import com.file.app.uibase.BaseActivity;

import com.file.app.widget.CustSpinner;
import com.file.app.widget.DialogLoad;
import com.file.app.widget.DialogTips;

import org.angmarch.views.NiceSpinner;
import org.angmarch.views.OnSpinnerItemSelectedListener;
import org.xutils.ex.DbException;

import java.io.File;
import java.text.DecimalFormat;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collection;
import java.util.Collections;
import java.util.Comparator;
import java.util.LinkedList;
import java.util.List;

/***
 * 图片列表预览
 */
public class PictureActivity extends BaseActivity {
    PictureAdapter adapter =null;
    DialogLoad dialogLoad =null;
    AppCompatTextView txt_title;
    ArrayList<PictureItem> list = new ArrayList<PictureItem>();
    @Override
    public void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_picture);
        onInit();
    }

    void onRecovery(){
        try {
//            User user = DbMain.db().findFirst(User.class);
//            if(user.getVip_level()>0) {
            PayStatus payStatus = DbMain.db().findFirst(PayStatus.class);
            if(payStatus.status_rm||payStatus.status_hx) {
                Intent intent = new Intent(PictureActivity.this, RecoverPictureActivity.class);
                startActivity(intent,false);
            }else{
                Intent intent = new Intent(PictureActivity.this, LockActivity.class);
                intent.putExtra("viewid",0);
                startActivity(intent,false);
            }
        } catch (DbException e) {
            e.printStackTrace();
        }
    }

    void onInit(){
        txt_title = findViewById(R.id.txt_title);
        txt_title.setText("图片预览");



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
        GridView listView = findViewById(R.id.list_view);
        adapter = new PictureAdapter(this);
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
                        PictureItem item = (PictureItem) adapterView.getItemAtPosition(i);
                        Intent intent = new Intent(PictureActivity.this,ImageActivity.class);
                        intent.putExtra("path",item.getPath());
                        startActivity(intent,false);
                    }else{
                        Intent intent = new Intent(PictureActivity.this, PaidActivity.class);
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
        List<CharSequence> filelist = Arrays.asList(getResources().getTextArray(R.array.file_from));
        file_from.attachDataSource(filelist);
        file_from.setOnSpinnerItemSelectedListener(new OnSpinnerItemSelectedListener() {
            @Override
            public void onItemSelected(NiceSpinner parent, View view, int position, long id) {
                if(adapter!=null) {
                    for(int i = adapter.getCount() - 1; i >= 0; i--) {
                        listView.setItemChecked(i,false);
                    }
                    adapter.clearList();
                    for (PictureItem item : list) {
                        if(position==0){
                            adapter.setItem(item);
                        }else {
                            if (position == item.getPathtype()) {
                                adapter.setItem(item);
                            }
                        }
                    }
                    adapter.notifyDataSetChanged();

                    if(adapter.getCount()<=0){
                        onToast("未找到对应资源");
                        adapter.clearList();
                        adapter.notifyDataSetChanged();
                        txt_title.setText("图片预览");
                    }else{
                        txt_title.setText(String.format("%s(%d张)",filelist.get(position),adapter.getCount()));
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
                    for (PictureItem item : list) {
                        if (position == item.getDatetype()) {
                            adapter.setItem(item);
                        }
                    }
                    adapter.notifyDataSetChanged();
                    if(adapter.getCount()<=0){
                        onToast("未找到对应资源");
                        adapter.clearList();
                        adapter.notifyDataSetChanged();
                        txt_title.setText("图片预览");
                    }else{
                        txt_title.setText(String.format("图片(%d张)",adapter.getCount()));
                    }
                }
            }
        });

        NiceSpinner file_size = findViewById(R.id.sp_t2);
        file_size.setVisibility(View.VISIBLE);
        file_size.attachDataSource(Arrays.asList(getResources().getTextArray(R.array.picture_size)));
        file_size.setOnSpinnerItemSelectedListener(new OnSpinnerItemSelectedListener() {
            @Override
            public void onItemSelected(NiceSpinner parent, View view, int position, long id) {
                if(adapter!=null) {
                    for(int i = adapter.getCount() - 1; i >= 0; i--) {
                        listView.setItemChecked(i,false);
                    }
                    adapter.clearList();
                    for (PictureItem item : list) {
                        if (position == item.getSizetype()) {
                            adapter.setItem(item);
                        }
                    }
                    adapter.notifyDataSetChanged();
                    if(adapter.getCount()<=0){
                        onToast("未找到对应资源");
                        adapter.clearList();
                        adapter.notifyDataSetChanged();
                        txt_title.setText("图片预览");
                    }else{
//                        txt_title.setText("图片总数:"+adapter.getCount());
                        txt_title.setText(String.format("图片(%d张)",adapter.getCount()));
                    }
                }
            }
        });


        TextView txt_undertitle = findViewById(R.id.txt_undertitle);
        txt_undertitle.setText("开通会员 长按可预览图片");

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
        TextView but_delete = findViewById(R.id.but_delete);
        but_delete.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                int count = listView.getCheckedItemCount();
                if(count<=0){
                    onToast("您未选择要删除的资源！");
                    return;
                }
                new DialogTips(PictureActivity.this, new DialogTips.onClickCallback() {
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
                                        PictureItem item = adapter.getItem(i);
                                        adapter.delete(item);
                                        FileScanTask.onFileDelete(item.getPath());
                                        listView.setItemChecked(i,false);
                                    }
                                }
                                checked.clear();
                                adapter.notifyDataSetChanged();
                                hideProgressDialog(1000, new NetEvent() {
                                    @Override
                                    public void onLoad(int state,String msg) {
                                        onToast("文件删除成功");
                                        int size = adapter.getCount();
                                        if(size>0) {
//                                            txt_title.setText("图片总数:" + size);
                                            txt_title.setText(String.format("图片(%d张)",size));
                                        }else{
                                            txt_title.setText("图片预览");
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
                            PictureItem item = adapter.getItem(i);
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
                        new DialogTips(PictureActivity.this, new DialogTips.onClickCallback() {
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

                new DialogTips(PictureActivity.this, new DialogTips.onClickCallback() {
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

    void ScanFileTask(){
        list.clear();
        FileScanTask.onScanFile(FileScanTask.FILE_PICTURE, new FileScanListener() {
            @Override
            public void onScanFile(File file,int count) {
                runOnUiThread(new Runnable() {
                    @Override
                    public void run() {
                        PictureItem  item = new PictureItem();
                        item.setPath(file.getPath());
                        item.setTime(FileScanTask.getFileTime(file));
                        item.setName(file.getName());
                        item.setSizetype(FileScanTask.getPictureSizeType(file));
                        item.setDatetype(FileScanTask.getTimeType(file));
                        item.setPathtype(FileScanTask.getPictureFromType(file.getPath()));
                        adapter.setItem(item);
                        dialogLoad.setTextLoad(count);
                        list.add(item);
                        txt_title.setText(String.format("图片(%d张)",count));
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
//                Collections.sort(list, new Comparator<PictureItem>() {
//                    @Override
//                    public int compare(PictureItem t1, PictureItem t2) {
//                        File f1 = new File(t1.getPath());
//                        File f2 = new File(t2.getPath());
//                        long tm1 = f1.lastModified();
//                        long tm2 = f2.lastModified();
//                        if(tm1-tm2>0){
//                            return 1;
//                        }
//                        if(tm1-tm2<0){
//                            return -1;
//                        }
//                        return 0;
//                    }
//                });

                runOnUiThread(new Runnable() {
                    @Override
                    public void run() {
//                        adapter.clearList();
//                        adapter.setList(list);
                        dialogLoad.dismiss();
                        try {
//                            User user = DbMain.db().findFirst(User.class);
//                            if (user.getVip_level() <=0) {
                            PayStatus payStatus = DbMain.db().findFirst(PayStatus.class);
                            if(!payStatus.status_rm&&!payStatus.status_hx) {
                                new DialogTips(PictureActivity.this, new DialogTips.onClickCallback() {
                                    @Override
                                    public void onCall(DialogTips dialogTips, int type) {
                                        switch (type) {
                                            case DialogTips.TYPE_BTN_LEFT:
                                                FileScanTask.setState(FileScanTask.STATE_CANCELED);
                                                dialogTips.dismiss();
//                                            onFinishActivity();
                                                break;
                                            case DialogTips.TYPE_BTN_RIGHT:
                                                Intent intent = new Intent(PictureActivity.this, PaidActivity.class);
                                                intent.putExtra("id","2,3,1");
                                                startActivity(intent, false);
                                                dialogTips.dismiss();
                                                break;
                                        }
                                    }
                                }, -1, "温馨提示", "当前为快速扫描仅显示部分文件开通会员解锁扫描全部", "取消扫描", "立即开通").show();
                            }
                        }catch (Exception ex){
                            ex.printStackTrace();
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

    @Override
    protected void onKeyBack() {
        if(adapter.getCount()>0) {
            new DialogTips(PictureActivity.this, new DialogTips.onClickCallback() {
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

}