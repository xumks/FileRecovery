package com.file.app.widget;

import android.content.Context;
import android.graphics.Color;
import android.graphics.drawable.ColorDrawable;
import android.os.Bundle;
import android.text.TextUtils;
import android.view.View;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AlertDialog;

import com.file.app.R;

public class DialogPrivate extends AlertDialog {
    Context context;
    onClickCallback callback;
    /**右侧按钮*/
    public static final int TYPE_BTN_RIGHT =0;
    /**左侧按钮*/
    public static final int TYPE_BTN_LEFT =1;
    /**标题栏*/
    String title=null;
    /**描述信息*/
    String info=null;
    /**左按钮*/
    String leftbtn=null;
    /**右侧按钮*/
    String rightbtn=null;

    public DialogPrivate(@NonNull Context context, onClickCallback callback, String...obj) {
        super(context);
        this.context = context;
        this.callback = callback;
        if(obj!=null&&obj.length>1){
            title = obj[0];
            info = obj[1];
            rightbtn = obj[2];
        }
    }


    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        getWindow().setBackgroundDrawable(new ColorDrawable(Color.TRANSPARENT));//设置Dialog背景透明
        setContentView(R.layout.dialog_private);
        this.setCancelable(false);
        this.setCanceledOnTouchOutside(false);
        TextView txt_title = findViewById(R.id.txt_title);
        if(!TextUtils.isEmpty(title)) {
            txt_title.setText(title);
        }

        TextView txt_info = findViewById(R.id.txt_info);
        if(!TextUtils.isEmpty(info)) {
            txt_info.setText(info);
        }

        TextView btn_right = findViewById(R.id.btn_right);
        if(!TextUtils.isEmpty(rightbtn)) {
            btn_right.setText(rightbtn);
            btn_right.setVisibility(View.VISIBLE);
        }
        btn_right.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                dismiss();
                if(callback!=null){
                    callback.onCall(DialogPrivate.this,TYPE_BTN_RIGHT);
                }
            }
        });
    }

    public void setOnClickCallBack(onClickCallback callback) {
        this.callback = callback;
    }

    public interface onClickCallback{

        public void onCall(DialogPrivate dialog, int type);
    }
}