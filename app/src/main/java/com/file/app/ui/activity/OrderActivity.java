package com.file.app.ui.activity;

import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.AppCompatImageView;

import android.content.Intent;
import android.os.Bundle;
import android.text.TextUtils;
import android.util.Log;
import android.view.View;
import android.widget.TextView;

import com.file.app.R;
import com.file.app.model.Order;
import com.file.app.ui.activity.paid.item.PayItem;
import com.file.app.ui.fragment.order.OrderItem;
import com.file.app.uibase.BaseActivity;

import java.io.Serializable;

/***
 * 订单详情
 */
public class OrderActivity extends BaseActivity {

    @Override
    public void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_order);
        onInit();
    }

    void onInit(){
        Intent intent = getIntent();
        OrderItem orderItem= (OrderItem)intent.getSerializableExtra("order");
        TextView txt_id = findViewById(R.id.txt_id);
        txt_id.setText(orderItem.getOrder_code());
        TextView member_name = findViewById(R.id.member_name);
        member_name.setText(orderItem.getMember_name());
        TextView member_time = findViewById(R.id.member_time);
        member_time.setText(orderItem.getMember_time());

        TextView txt_member = findViewById(R.id.txt_member);
        if(TextUtils.isEmpty(orderItem.getMember_time())){
            txt_member.setVisibility(View.GONE);
            member_time.setVisibility(View.GONE);
        }else {
            txt_member.setVisibility(View.VISIBLE);
            member_time.setVisibility(View.VISIBLE);
        }

        TextView member_desc = findViewById(R.id.member_desc);
        member_desc.setText(orderItem.getMember_desc());

        TextView pay_date = findViewById(R.id.pay_date);
        TextView txt_time = findViewById(R.id.txt_time);
        if(orderItem.getStatus()!=1){
            txt_time.setVisibility(View.GONE);
            pay_date.setVisibility(View.GONE);
        }else{
            pay_date.setText(orderItem.getPay_date());
            txt_time.setVisibility(View.VISIBLE);
            pay_date.setVisibility(View.VISIBLE);
        }

        AppCompatImageView but_left = findViewById(R.id.but_left);
        but_left.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                onKeyBack();
            }
        });


    }

    @Override
    protected void onKeyBack() {
        onFinishActivity();
    }
}