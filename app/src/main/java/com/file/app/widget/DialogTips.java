package com.file.app.widget;

import android.content.Context;
import android.graphics.Color;
import android.graphics.drawable.ColorDrawable;
import android.graphics.drawable.Drawable;
import android.os.Bundle;
import android.text.TextUtils;
import android.view.View;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AlertDialog;

import com.file.app.R;

public class DialogTips extends AlertDialog {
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
    /**描述信息内顶部图片*/
    int icon =-1;
    /**左按钮*/
    String leftbtn=null;
    /**右侧按钮*/
    String rightbtn=null;

    public DialogTips(@NonNull Context context, onClickCallback callback, int icon, String...obj) {
        super(context);
        this.context = context;
        this.callback = callback;
        if(obj!=null&&obj.length>1){
            title = obj[0];
            info = obj[1];
            leftbtn = obj[2];
            rightbtn = obj[3];
        }
        this.icon = icon;
    }

    protected DialogTips(@NonNull Context context, int themeResId) {
        super(context, themeResId);
    }

    protected DialogTips(@NonNull Context context, boolean cancelable, @Nullable OnCancelListener cancelListener) {
        super(context, cancelable, cancelListener);
    }

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        getWindow().setBackgroundDrawable(new ColorDrawable(Color.TRANSPARENT));//设置Dialog背景透明
//        getWindow().setDimAmount(0f);//设置Dialog窗口后面的透明度

        setContentView(R.layout.dialog_resume);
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
        if(icon!=-1) {
            Drawable drawable = getContext().getResources().getDrawable(icon);
            drawable.setBounds(0,0,302,208);
            txt_info.setCompoundDrawables(null, drawable, null, null);
        }
        TextView btn_left = findViewById(R.id.btn_left);
        if(!TextUtils.isEmpty(leftbtn)) {
            btn_left.setText(leftbtn);
            btn_left.setVisibility(View.VISIBLE);
        }
        btn_left.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                if(callback!=null){
                    callback.onCall(DialogTips.this,TYPE_BTN_LEFT);
                }
            }
        });
        TextView btn_right = findViewById(R.id.btn_right);
        if(!TextUtils.isEmpty(rightbtn)) {
            btn_right.setText(rightbtn);
            btn_right.setVisibility(View.VISIBLE);
        }
        btn_right.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                if(callback!=null){
                    callback.onCall(DialogTips.this,TYPE_BTN_RIGHT);
                }
            }
        });
    }

    public void setOnClickCallBack(onClickCallback callback) {
        this.callback = callback;
    }

    public interface onClickCallback{

        public void onCall(DialogTips dialog,int type);
    }
}