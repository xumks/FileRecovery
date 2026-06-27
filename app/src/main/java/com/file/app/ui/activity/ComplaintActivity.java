package com.file.app.ui.activity;

import androidx.appcompat.widget.AppCompatImageView;
import androidx.appcompat.widget.AppCompatTextView;

import android.content.Intent;
import android.os.Bundle;
import android.text.TextUtils;
import android.view.View;
import android.widget.CheckBox;
import android.widget.CompoundButton;
import android.widget.EditText;
import android.widget.TextView;

import com.file.app.R;
import com.file.app.event.NetEvent;
import com.file.app.model.Order;
import com.file.app.uibase.BaseActivity;

import java.util.ArrayList;

/***
 * 意见反馈页面
 */
public class ComplaintActivity extends BaseActivity implements CompoundButton.OnCheckedChangeListener {
    int orderid = -1;
    EditText input_info =null;
    ArrayList<String> cblist=new ArrayList<String>();
    @Override
    public void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_complaint);
        onInit();
    }

    @Override
    protected void onKeyBack() {
        onFinishActivity();
    }

    void onInit(){

        CheckBox cb_0 = findViewById(R.id.cb_0);
        CheckBox cb_1 = findViewById(R.id.cb_1);
        CheckBox cb_2 = findViewById(R.id.cb_2);
        CheckBox cb_3 = findViewById(R.id.cb_3);
        CheckBox cb_4 = findViewById(R.id.cb_4);
        CheckBox cb_5 = findViewById(R.id.cb_5);
        CheckBox cb_6 = findViewById(R.id.cb_6);

        cb_0.setOnCheckedChangeListener(this);
        cb_1.setOnCheckedChangeListener(this);
        cb_2.setOnCheckedChangeListener(this);
        cb_3.setOnCheckedChangeListener(this);
        cb_4.setOnCheckedChangeListener(this);
        cb_5.setOnCheckedChangeListener(this);
        cb_6.setOnCheckedChangeListener(this);


        AppCompatTextView txt_title = findViewById(R.id.txt_title);
        txt_title.setText("投诉建议");
        Intent intent = getIntent();
        orderid = -1;
        if(intent.hasExtra("order_id")) {
             orderid = intent.getIntExtra("order_id", -1);
        }
        AppCompatImageView but_left = findViewById(R.id.but_left);
        but_left.setVisibility(View.VISIBLE);
        but_left.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                onKeyBack();
            }
        });
        input_info = findViewById(R.id.input_info);
        EditText input_number = findViewById(R.id.input_number);
        TextView but_send = findViewById(R.id.but_send);
        but_send.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                String info = input_info.getText().toString();
                String number = input_number.getText().toString();
                if(TextUtils.isEmpty(info)){
                    onToast("请描述您的问题或建议！");
                    return;
                }
                if(TextUtils.isEmpty(number)){
                    onToast("为方便联系请填写您的手机号！");
                    return;
                }

                Order.onFeedBack(orderid, info, number, new NetEvent() {
                    @Override
                    public void onLoad(int state,String msg) {
                        onToast(msg);
                        input_info.setText(null);
                        input_number.setText(null);
                    }
                });
            }
        });
    }

    @Override
    public void onCheckedChanged(CompoundButton compoundButton, boolean b) {
        if(b){
            cblist.add(compoundButton.getText().toString());
        }else{
            cblist.remove(compoundButton.getText().toString());
        }
        StringBuffer buf = new StringBuffer();
        for (String data:cblist) {
            buf.append(data);
            buf.append(";");
        }
        input_info.setText(buf.toString());
    }
}