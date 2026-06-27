package com.file.app.widget;

import android.app.Dialog;
import android.content.Context;
import android.media.Image;
import android.os.Bundle;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.view.Window;
import android.widget.AdapterView;
import android.widget.ImageView;
import android.widget.ListView;
import android.widget.TextView;

import androidx.annotation.NonNull;

import com.bumptech.glide.Glide;
import com.file.app.R;
import com.file.app.config.Configs;
import com.file.app.event.CancelEvent;
import com.file.app.ui.activity.paid.adapter.PayTypeAdapter;
import com.file.app.ui.activity.paid.item.PayTypeItem;

import java.util.ArrayList;

public class ScanPayDialog extends Dialog {
    CancelEvent event =null;
    String url;
    public ScanPayDialog(@NonNull Context context,String url) {
        super(context, R.style.bottom_dialog_bg_style);
        this.url = url;
    }

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.dialog_scanpay);
        setWindowTheme();
        setCancelable(false);
        setCanceledOnTouchOutside(false);
        ImageView img_scan = findViewById(R.id.img_scan);
        Glide.with(getContext()).asBitmap().load(url).into(img_scan);
        ImageView but_close = findViewById(R.id.but_close);
        but_close.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                setCancel();
                if(event!=null)
                event.setCancel();
            }
        });
    }

    public void setCancelEvent(CancelEvent event){
        this.event = event;
    }
    public void setCancel(){
        hide();
        cancel();
    }

    private void setWindowTheme() {
        Window window = this.getWindow();
        // 设置弹出位置
        window.setGravity(Gravity.CENTER);
        // 设置对话框大小
        window.setLayout(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
    }
}

