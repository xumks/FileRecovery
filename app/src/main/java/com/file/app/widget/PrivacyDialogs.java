package com.file.app.widget;

import android.graphics.Color;
import android.text.Html;
import android.text.SpannableStringBuilder;
import android.text.Spanned;
import android.text.TextPaint;
import android.text.method.LinkMovementMethod;
import android.text.style.ClickableSpan;
import android.text.style.URLSpan;
import android.view.LayoutInflater;
import android.view.View;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AlertDialog;

import com.file.app.R;
import com.file.app.ui.activity.WebActivity;
import com.file.app.uibase.BaseActivity;
import com.file.app.widget.span.PhoneClickSpan;
import com.file.app.widget.span.SpanText;

public class PrivacyDialogs {
    String htmlContent =
            "感谢您的信任与使用!" +
                    "<br>%s非常重视用户的个人信息和隐私保护。我们依据最新的法律法规要求，更新并制定了<a href=\"a.html\" >《用户协议》</a>和<a href=\"b.html\">《隐私政策》</a>，其中有对您权利义务的特别规定以及管辖约定等重要条款，在您使用%sAPP及服务前，请务必仔细阅读并透彻理解该协议与政策，同意并接受全部条款后可开始使用我们的服务。您可点击下述链接阅读完整《用户协议》和《隐私政策》了解具体内容。如您对协议与隐私内容有任何疑问意见或建议，可与我们联系。" +
                    "<br>当您点击“同意”即表示您已充分阅读理解并接受《用户协议》和《隐私政策》的全部内容。";

    public PrivacyDialogs(BaseActivity activity,ClickEvent event){
        AlertDialog.Builder alertDialog = new AlertDialog.Builder(activity);
        View inflate = LayoutInflater.from(activity).inflate(R.layout.dialog_privacy, null);
        TextView text = inflate.findViewById(R.id.text);
        String appname = activity.getString(R.string.app_name);
        String context = String.format(htmlContent,appname,appname);
        text.setText(SpanText.getClickableHtml(activity,context));
        text.setMovementMethod(LinkMovementMethod.getInstance());

        alertDialog.setView(inflate);
        alertDialog.create();
        alertDialog.setCancelable(false);
        AlertDialog dialog = alertDialog.show();
        dialog.getWindow().getDecorView().setBackground(null);
        inflate.findViewById(R.id.but_return).setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                dialog.dismiss();
                event.onExitClick();
            }
        });

        inflate.findViewById(R.id.but_ok).setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                dialog.dismiss();
                event.onEnterClick();
            }
        });
    }


}
