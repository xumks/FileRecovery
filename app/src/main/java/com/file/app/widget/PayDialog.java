package com.file.app.widget;

import android.app.Dialog;
import android.content.Context;
import android.os.Bundle;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.view.Window;
import android.widget.AdapterView;
import android.widget.ListView;
import android.widget.TextView;

import androidx.annotation.NonNull;

import com.file.app.R;
import com.file.app.config.Configs;
import com.file.app.event.PayWayEvent;
import com.file.app.ui.activity.paid.adapter.PayTypeAdapter;
import com.file.app.ui.activity.paid.item.PayTypeItem;

import java.util.ArrayList;

public class PayDialog extends Dialog {
    PayWayEvent event;
    PayTypeItem payTypeItem = null;
    public PayDialog(@NonNull Context context) {
        super(context, R.style.bottom_dialog_bg_style);
    }

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.bottom_dialog_layout);
        setWindowTheme();
        setCancelable(true);
        setCanceledOnTouchOutside(true);
        ListView payListView = findViewById(R.id.pay_list);

        payListView.setOnItemClickListener(new AdapterView.OnItemClickListener() {
            @Override
            public void onItemClick(AdapterView<?> adapterView, View view, int i, long l) {
                payTypeItem = (PayTypeItem) adapterView.getItemAtPosition(i);
            }
        });
        TextView but_pay = findViewById(R.id.but_pay);
        but_pay.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                event.onEvent(payTypeItem);
                hide();
                cancel();
            }
        });

        PayTypeAdapter payAdapter = new PayTypeAdapter(getContext());
        payListView.setAdapter(payAdapter);
        payListView.setItemChecked(0,true);
        ArrayList<PayTypeItem> list = new ArrayList<>();
        int len = Configs.payicon.length;
        for(int i=0;i<len;i++){
            PayTypeItem item = new PayTypeItem();
            item.payway = Configs.payway[i];
            item.payicon = Configs.payicon[i];
            item.payname = Configs.paytitle[i];
            list.add(item);
        }
        payAdapter.setList(list);
        payTypeItem = payAdapter.getItem(0);
    }

    public void setPayWayEvent(PayWayEvent event){
        this.event= event;
    }

    private void setWindowTheme() {
        Window window = this.getWindow();
        // 设置弹出位置
        window.setGravity(Gravity.BOTTOM);
        // 设置弹出动画
        window.setWindowAnimations(R.style.show_dialog_animStyle);
        // 设置对话框大小
        window.setLayout(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
    }
}

