package com.file.app.ui.fragment.order;

import android.content.Intent;
import android.os.Bundle;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.AdapterView;
import android.widget.ImageView;
import android.widget.ListView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;

import com.file.app.R;
import com.file.app.event.NetEvent;
import com.file.app.event.PayEvent;
import com.file.app.model.Order;
import com.file.app.ui.activity.OrderActivity;
import com.file.app.uibase.BaseFragement;
import com.google.android.material.tabs.TabLayout;
import com.jeremyliao.liveeventbus.LiveEventBus;


/***
 * 订单页面
 */
public class OrderFragment extends BaseFragement {
    OrderAdapter orderAdapter = null;
    ListView orderlist =null;
    ImageView order_no =null;
    int[] type = {-1,0,1};
    @Override
    protected void initView() {
        orderlist = mView.findViewById(R.id.order_list);
        orderAdapter = new OrderAdapter(this);
        orderlist.setAdapter(orderAdapter);

        orderlist.setOnItemClickListener(new AdapterView.OnItemClickListener() {
            @Override
            public void onItemClick(AdapterView<?> adapterView, View view, int i, long l) {
                OrderItem item = (OrderItem) adapterView.getItemAtPosition(i);

                Intent intent  = new Intent(mContext, OrderActivity.class);
                intent.putExtra("order",item);
                onStartActivity(intent,false,0);
            }
        });
        order_no = mView.findViewById(R.id.order_no);

        TabLayout tab_history= mView.findViewById(R.id.tab_order);
        tab_history.addOnTabSelectedListener(new TabLayout.OnTabSelectedListener() {
            @Override
            public void onTabSelected(TabLayout.Tab tab) {
                setListData(type[tab.getPosition()]);
            }

            @Override
            public void onTabUnselected(TabLayout.Tab tab) {}

            @Override
            public void onTabReselected(TabLayout.Tab tab) {}
        });
        LiveEventBus.get("PayOrder").observe(this, o->{
            PayEvent payEvent =(PayEvent) o;
            onPayEvent(payEvent);
        });
//        EventBus.getDefault().register(this);
    }

    @Override
    public int getLayoutId() {
        return R.layout.fragment_order;
    }

    @Override
    protected void getDataFromServer() {
        setListData(-1);
    }

//    @Subscribe(threadMode = ThreadMode.MAIN)
    public void onPayEvent(PayEvent e) {
        setListData(e.status);
    }

    void setListData(int type){

        Order.onGetOrderList(mContext,type, orderAdapter, new NetEvent() {
            @Override
            public void onLoad(int state, String message) {
                if(orderAdapter.getCount()<=0){
                    order_no.setVisibility(View.VISIBLE);
                    orderlist.setVisibility(View.GONE);
                }else{
                    orderlist.setVisibility(View.VISIBLE);
                }
            }
        });


    }
}