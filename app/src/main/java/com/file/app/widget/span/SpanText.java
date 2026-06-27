package com.file.app.widget.span;

import android.content.Context;
import android.text.Html;
import android.text.SpannableStringBuilder;
import android.text.Spanned;
import android.text.style.URLSpan;
import android.view.View;

import com.file.app.model.GetConfig;
import com.file.app.ui.activity.WebActivity;
import com.file.app.uibase.BaseActivity;

public class SpanText {

   public static  CharSequence getClickableHtml(Context context, String html) {
        Spanned spannedHtml = Html.fromHtml(html);
        SpannableStringBuilder clickableHtmlBuilder =new  SpannableStringBuilder(spannedHtml);
        // 获取所有超链接
        URLSpan[] urls = clickableHtmlBuilder.getSpans(
                0, spannedHtml.length(), URLSpan.class);
        int index = 0;
        for (URLSpan span : urls) {
            setLinkClickable(context,
                    clickableHtmlBuilder,
                    span,
                    index++
            ); // 为每个超链接样式设置
        }
        return clickableHtmlBuilder;
    }

    static void setLinkClickable(Context context, SpannableStringBuilder clickableHtmlBuilder,  URLSpan urlSpan, int index) {
        int start = clickableHtmlBuilder.getSpanStart(urlSpan);
        int end = clickableHtmlBuilder.getSpanEnd(urlSpan);
        int flags = clickableHtmlBuilder.getSpanFlags(urlSpan);

        PhoneClickSpan phoneClickSpan = new PhoneClickSpan(new PhoneClickSpan.OnLinkClickListener() {
            @Override
            public void onLinkClick(View view) {
                if (index == 0) {
                    WebActivity.openWebView((BaseActivity) context,null, GetConfig.user_agreement, "用户协议");
                } else if (index == 1) {
                    WebActivity.openWebView((BaseActivity) context, null,GetConfig.privacy_policy, "隐私政策");
                }
            }
        });
        clickableHtmlBuilder.removeSpan(urlSpan);
        clickableHtmlBuilder.setSpan(phoneClickSpan, start, end, flags);
    }

}
