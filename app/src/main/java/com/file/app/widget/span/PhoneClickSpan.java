package com.file.app.widget.span;

import android.graphics.Color;
import android.text.TextPaint;
import android.text.style.ClickableSpan;
import android.view.View;

import androidx.annotation.NonNull;

public class PhoneClickSpan extends ClickableSpan {
    String linkColor = "#05a5d1"; //超链接颜色，只需修改这里就行
    OnLinkClickListener listener;

   public static interface OnLinkClickListener{
        void onLinkClick(View view);
    }

    public  PhoneClickSpan(OnLinkClickListener listener){
        this.listener = listener;
    }
    @Override
    public void onClick(@NonNull View view) {
        listener.onLinkClick(view);
    }
    @Override
    public void updateDrawState(TextPaint ds){
        super.updateDrawState(ds);
        ds.setColor(Color.parseColor(linkColor) );// 设置字体颜色
        ds.setUnderlineText(false); //去掉下划线
    }
}