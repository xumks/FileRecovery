package com.file.app.widget;

import android.content.Context;
import android.graphics.Color;
import android.graphics.drawable.ColorDrawable;
import android.os.Bundle;
import android.view.View;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AlertDialog;

import com.file.app.R;


public class DialogPermission extends AlertDialog {
    Context context;
    onClickCallback callback;
    /**右侧按钮*/
    public static final int TYPE_BTN_RIGHT =0;

    public DialogPermission(@NonNull Context context, onClickCallback callback) {
        super(context);
        this.context = context;
        this.callback = callback;
    }

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        getWindow().setBackgroundDrawable(new ColorDrawable(Color.TRANSPARENT));//设置Dialog背景透明
        setContentView(R.layout.dialog_permission);
        this.setCancelable(false);
        this.setCanceledOnTouchOutside(false);

        TextView but_return = findViewById(R.id.but_return);
        but_return.setOnClickListener(view -> {
            dismiss();
        });
        TextView but_ok = findViewById(R.id.but_ok);
        but_ok.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                if(callback!=null){
                    dismiss();
                    callback.onCall(DialogPermission.this,TYPE_BTN_RIGHT);
                }
            }
        });
    }

    public void setOnClickCallBack(onClickCallback callback) {
        this.callback = callback;
    }

    public interface onClickCallback{

        public void onCall(DialogPermission dialog, int type);
    }
}