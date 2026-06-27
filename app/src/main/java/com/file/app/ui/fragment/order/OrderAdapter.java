package com.file.app.ui.fragment.order;

import android.annotation.SuppressLint;
import android.app.Activity;
import android.content.Intent;
import android.os.Handler;
import android.os.Message;
import android.text.TextUtils;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.BaseAdapter;
import android.widget.TextView;

import androidx.annotation.NonNull;

import com.alipay.sdk.app.PayTask;
import com.file.app.R;
import com.file.app.db.DbMain;
import com.file.app.event.CancelEvent;
import com.file.app.event.NetEvent;
import com.file.app.event.PayEvent;
import com.file.app.event.PayWayEvent;
import com.file.app.model.GetConfig;
import com.file.app.model.Order;
import com.file.app.model.PayStatus;
import com.file.app.model.User;
import com.file.app.ui.activity.ComplaintActivity;
import com.file.app.ui.activity.WebActivity;
import com.file.app.ui.activity.paid.PayResult;
import com.file.app.ui.activity.paid.item.PayTypeItem;
import com.file.app.uibase.BaseActivity;
import com.file.app.widget.DialogTips;
import com.file.app.widget.PayDialog;
import com.file.app.widget.ScanPayDialog;
import com.jeremyliao.liveeventbus.LiveEventBus;

import java.util.ArrayList;
import java.util.Map;

public class OrderAdapter extends BaseAdapter {
    OrderFragment context;
    LayoutInflater mInflater;
    ArrayList<OrderItem> list = new ArrayList<>();
    int order_id;
    ScanPayDialog scanPayDialog =null;
    Handler handler = new Handler();
    Runnable runnable=new Runnable(){
        @Override
        public void run() {
            // TODO Auto-generated method stub
            //要做的事情，这里再次调用此Runnable对象，以实现每两秒实现一次的定时器操作
            Order.onCheckPayStatus(context.getContext(),order_id, new NetEvent() {
                @Override
                public void onLoad(int state, String message) {
                    if (state == 0) {
                        handler.removeCallbacks(runnable);
                        User.onGetUserInfo(context.getContext(),new NetEvent() {
                            @Override
                            public void onLoad(int state, String message) {
                                if(scanPayDialog!=null){
                                    scanPayDialog.setCancel();
                                    scanPayDialog =null;
                                }
                                context.hideProgressDialog(100);
//                                EventBus.getDefault().post(new PayEvent(Order.pstatus));
                                LiveEventBus.get("PayOrder").post(new PayEvent(Order.pstatus));
                            }
                        });
                    }else{
                        handler.postDelayed(runnable, 2000);
                    }
                }
            });
        }};


    public void onCancel(){
        handler.removeCallbacks(runnable);
    }

    public OrderAdapter(OrderFragment context){
        this.context = context;
        mInflater=LayoutInflater.from(context.getContext());
    }
    public void setList( ArrayList<OrderItem> list){
        this.list = list;
        notifyDataSetChanged();
    }
    public void setItem(OrderItem item){
        list.add(item);
    }
    @Override
    public int getCount() {
        if(list!=null) {
            return list.size();
        }else{
            return 0;
        }
    }

    @Override
    public OrderItem getItem(int i) {
        return list.get(i);
    }

    @Override
    public long getItemId(int i) {
        return i;
    }

    @Override
    public View getView(int i, View view, ViewGroup viewGroup) {
        ViewHolder holder=null;
        OrderItem orderItem = getItem(i);
        if(holder==null){
            holder=new ViewHolder();
            view=mInflater.inflate(R.layout.item_order, null);
            holder.txt_type=view.findViewById(R.id.txt_type);
            holder.txt_time=view.findViewById(R.id.txt_time);
            holder.txt_state = view.findViewById(R.id.txt_state);
            holder.txt_id=view.findViewById(R.id.txt_id);
            holder.txt_price=view.findViewById(R.id.txt_price);
            holder.but_send = view.findViewById(R.id.but_send);
            holder.but_complaint = view.findViewById(R.id.but_complaint);
            holder.but_complaint.setOnClickListener(view1 -> {
                GetConfig.onGetConfig(context.getContext(), new NetEvent() {
                    @Override
                    public void onLoad(int state, String msg) {
                        try {
                            if(GetConfig.customer_service_type==1){
                                PayStatus payStatus = DbMain.db().findFirst(PayStatus.class);
                                if(payStatus.status_rm||payStatus.status_hx||payStatus.status_wx||payStatus.status_pg) {
                                    WebActivity.openWebView((BaseActivity) context.getActivity(), GetConfig.kefu_link, null, "联系客服");
                                }else{
                                    new DialogTips(context.getContext(), new DialogTips.onClickCallback() {
                                        @Override
                                        public void onCall(DialogTips dialogTips,int type) {
                                            switch (type) {
                                                case DialogTips.TYPE_BTN_LEFT:
                                                    dialogTips.dismiss();
                                                    break;
                                                case DialogTips.TYPE_BTN_RIGHT:
                                                    dialogTips.dismiss();
                                                    break;
                                            }
                                        }
                                    },-1,"温馨提示","您还是不会员，请开通会员!",null,"去看看").show();
                                }
                            }else if(GetConfig.customer_service_type==2) {
                                WebActivity.openWebView((BaseActivity) context.getActivity(), GetConfig.kefu_link, null, "联系客服");
                            }
                        }catch (Exception ex){
                            ex.printStackTrace();
                        }
                    }
                });
            });
            holder.but_send.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View view) {
                    if(orderItem.getStatus()==1){//已支付,意见反馈
                        Intent intent  = new Intent(context.getContext(), ComplaintActivity.class);
                        intent.putExtra("order_id",orderItem.getId());
                        context.onStartActivity(intent,false,0);
                    }else if(orderItem.getStatus()==0) {//未支付,支付
                        order_id = orderItem.getId();
                        PayDialog payDialog = new PayDialog(context.getContext());
                        payDialog.setPayWayEvent(new PayWayEvent() {
                            @Override
                            public void onEvent(PayTypeItem payTypeItem) {
                                context.showProgressDialog();
                                Order.onPayOrder(context.getContext(),orderItem.getId(),payTypeItem.payway, new NetEvent() {
                                    @Override
                                    public void onLoad(int state, String message) {
                                        if(state==0){//获取成功
                                            if(payTypeItem.payway==1){
                                                new Thread(new Runnable() {
                                                    @Override
                                                    public void run() {
                                                        PayTask alipay = new PayTask(context.getActivity());
                                                        Map<String, String> result = alipay.payV2(message, true);
                                                        Message msg = new Message();
                                                        msg.what = 1;
                                                        msg.obj = result;
                                                        mHandler.sendMessage(msg);
                                                    }
                                                }).start();
                                            }else if(payTypeItem.payway==2){
                                                scanPayDialog = new ScanPayDialog(context.getActivity(),message);
                                                scanPayDialog.setCancelEvent(new CancelEvent() {
                                                    @Override
                                                    public void setCancel() {
                                                        handler.removeCallbacks(runnable);
                                                    }
                                                });
                                                scanPayDialog.show();
                                                context.hideProgressDialog(100);
                                                handler.postDelayed(runnable,2000);
                                            }
                                        }else{
                                            context.hideProgressDialog(100);
                                        }
                                    }
                                });
                            }
                        });
                        payDialog.show();
                    }
                }
            });
            view.setTag(holder);
        }else{
            holder=(ViewHolder)view.getTag();
        }

        holder.txt_type.setText(orderItem.getMember_name());
        holder.txt_time.setText(getTime(orderItem.getMember_time()));
        holder.txt_state.setText(orderItem.getStatus()==1?"已支付":"未支付");
        holder.txt_id.setText(orderItem.getOrder_code());
        holder.txt_price.setText(orderItem.getOrder_money());
        holder.but_send.setText(orderItem.getStatus()==1?"投诉建议":"立即支付");
        holder.but_complaint.setVisibility(orderItem.getStatus()==1?View.VISIBLE:View.GONE);
        return view;
    }

    String getTime(String time){
        StringBuffer buf = new StringBuffer();
        buf.append("（");
        buf.append(time);
        buf.append("）");
        String str = buf.toString();
        return str;
    }

    @SuppressLint("HandlerLeak")
    private Handler mHandler = new Handler(new Handler.Callback() {
        @Override
        public boolean handleMessage(@NonNull Message message) {
            if(message.what==1){
                @SuppressWarnings("unchecked")
                PayResult payResult = new PayResult((Map<String, String>) message.obj);
                /**
                 * 对于支付结果，请商户依赖服务端的异步通知结果。同步通知结果，仅作为支付结束的通知。
                 */
                String resultInfo = payResult.getResult();// 同步返回需要验证的信息
                String resultStatus = payResult.getResultStatus();
                String memo = payResult.getMemo();
                // 判断resultStatus 为9000则代表支付成功
                if (TextUtils.equals(resultStatus, "9000")) {
                    // 该笔订单是否真实支付成功，需要依赖服务端的异步通知。
                    Order.onCheckPayStatus(context.getContext(),order_id, new NetEvent() {
                        @Override
                        public void onLoad(int state, String message) {
                            if(state==0) {
                                User.onGetUserInfo(context.getContext(),new NetEvent() {
                                    @Override
                                    public void onLoad(int state, String message) {
                                        if(scanPayDialog!=null){
                                            scanPayDialog.setCancel();
                                            scanPayDialog=null;
                                        }
//                                        EventBus.getDefault().post(new PayEvent(Order.pstatus));
                                        LiveEventBus.get("PayOrder").post(new PayEvent(Order.pstatus));
                                        context.hideProgressDialog(100);
                                    }
                                });
                            }else{
                                context.hideProgressDialog(100);
                            }
                        }
                    });
                } else {
                    // 该笔订单真实的支付结果，需要依赖服务端的异步通知。
                    context.hideProgressDialog(100);
                    if(!TextUtils.isEmpty(memo)) {
                        context.onToast(memo);
                    }else{
                        context.onToast(resultInfo);
                    }
                }
            }
            return false;
        }
    });
    class ViewHolder{
        TextView txt_type;
        TextView txt_time;
        TextView txt_state;
        TextView txt_id;
        TextView txt_price;
        TextView but_send;

        TextView but_complaint;
    }
}
