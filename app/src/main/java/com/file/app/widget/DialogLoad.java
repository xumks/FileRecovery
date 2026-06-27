package com.file.app.widget;

import android.content.Context;
import android.graphics.Color;
import android.graphics.drawable.ColorDrawable;
import android.os.Build;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.annotation.RequiresApi;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.widget.AppCompatTextView;
import androidx.core.widget.ContentLoadingProgressBar;

import com.file.app.R;

/***
 * 加载页面
 */
public class DialogLoad extends AlertDialog {
    Context context;
    onClickCallback callback;
    TextView txt_load = null ;
    TextView txt_progress =null;
    ContentLoadingProgressBar progressBar;
    public DialogLoad(@NonNull Context context, onClickCallback callback) {
        super(context);
        this.context = context;
        this.callback = callback;
    }

    protected DialogLoad(@NonNull Context context, int themeResId) {
        super(context, themeResId);
    }

    protected DialogLoad(@NonNull Context context, boolean cancelable, @Nullable OnCancelListener cancelListener) {
        super(context, cancelable, cancelListener);
    }
    View view =null;
    @RequiresApi(api = Build.VERSION_CODES.N)
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        getWindow().setBackgroundDrawable(new ColorDrawable(Color.TRANSPARENT));//设置Dialog背景透明
        view = LayoutInflater.from(context).inflate(R.layout.dialog_load,null);
        setContentView(view);

        progressBar = view.findViewById(R.id.prb_load);
        txt_load = view.findViewById(R.id.txt_load);
        txt_progress= view.findViewById(R.id.txt_progress);

        this.setCancelable(false);
        this.setCanceledOnTouchOutside(false);
        TextView btn_enter = findViewById(R.id.btn_enter);
        btn_enter.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                if(callback!=null){
                    callback.onCall();
                }
                dismiss();
            }
        });
    }

    public void setTextLoad(int count){
        StringBuffer buf = new StringBuffer();
        buf.append("已经扫描");
        buf.append(count);
        buf.append("个文件");
        if(txt_load!=null){
            String msg = buf.toString();
            txt_load.setText(msg);
            buf =null;
        }
    }

    public void setProgressBar(String progress){
        StringBuffer buf = new StringBuffer();
        buf.append(progress);
        buf.append("%");
        String strprogress = buf.toString();
        buf =null;
        txt_progress.setText(strprogress);
    }

    public void setOnClickCallBack(onClickCallback callback) {
        this.callback = callback;
    }

    public interface onClickCallback{
        public void onCall();
    }
}
