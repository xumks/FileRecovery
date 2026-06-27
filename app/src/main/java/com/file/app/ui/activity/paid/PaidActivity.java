package com.file.app.ui.activity.paid;

import android.annotation.SuppressLint;
import android.content.Intent;
import android.os.Bundle;
import android.os.Handler;
import android.os.Message;
import android.text.TextUtils;
import android.text.method.LinkMovementMethod;
import android.util.Log;
import android.view.View;
import android.view.animation.Animation;
import android.view.animation.AnimationUtils;
import android.view.animation.LayoutAnimationController;
import android.widget.AdapterView;
import android.widget.CheckBox;
import android.widget.LinearLayout;
import android.widget.ListView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.appcompat.widget.AppCompatImageView;
import androidx.appcompat.widget.AppCompatTextView;

import com.alipay.sdk.app.PayTask;
import com.file.app.R;
import com.file.app.config.Configs;
import com.file.app.event.CancelEvent;
import com.file.app.event.NetEvent;
import com.file.app.event.PaidEvent;
import com.file.app.event.PayWayEvent;
import com.file.app.model.GetConfig;
import com.file.app.model.Order;
import com.file.app.model.User;
import com.file.app.ui.activity.OrderActivity;
import com.file.app.ui.activity.paid.adapter.HpAdapter;
import com.file.app.ui.activity.paid.adapter.PayAdapter;
import com.file.app.ui.activity.paid.item.HpItem;
import com.file.app.ui.activity.paid.item.PayItem;
import com.file.app.ui.activity.paid.adapter.PayTypeAdapter;
import com.file.app.ui.activity.paid.item.PayTypeItem;
import com.file.app.uibase.BaseActivity;
import com.file.app.widget.CListView;
import com.file.app.widget.DialogTips;
import com.file.app.widget.PayDialog;
import com.file.app.widget.ScanPayDialog;
import com.file.app.widget.span.SpanText;
import com.jeremyliao.liveeventbus.LiveEventBus;


import java.util.ArrayList;
import java.util.Map;
import java.util.Random;

/***
 * 会员购买
 */
public class PaidActivity extends BaseActivity {
    final  String htmlContent =
            "<a href=\"a.html\" >《用户协议》</a>和<a href=\"b.html\">《隐私政策》</a>";

    ListView payListView;
    PayAdapter payAdapter;
    PayItem item = null;
    String id = null;
    ScanPayDialog scanPayDialog =null;

    Handler handler = new Handler();

    Runnable runnable=new Runnable(){
        @Override
        public void run() {
            // TODO Auto-generated method stub
            //要做的事情，这里再次调用此Runnable对象，以实现每两秒实现一次的定时器操作
            Order.onCheckPayStatus(PaidActivity.this,Order.order_id, new NetEvent() {
                @Override
                public void onLoad(int state, String message) {
                    if (state == 0) {
                        handler.removeCallbacks(runnable);
                        User.onGetUserInfo(PaidActivity.this,new NetEvent() {
                            @Override
                            public void onLoad(int state, String message) {
                                if(scanPayDialog!=null){
                                    scanPayDialog.setCancel();
                                    scanPayDialog =null;
                                }
                                onFinishActivity();
//                                EventBus.getDefault().post(new PaidEvent());
                                LiveEventBus.get("Paid").post(new PaidEvent());
                            }
                        });
                    }else{
                        handler.postDelayed(runnable, 2000);
                    }
                }
            });
        }};

    @Override
    public void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_paid);
        onInit();
    }

    @Override
    protected void onKeyBack() {
        onFinishActivity();
    }

    public void onDestroy() {
        super.onDestroy();
        handler.removeCallbacks(runnable);
        handlerAnim.removeCallbacks(runnableAnim);
    }
    Handler handlerAnim = new Handler();
    Runnable runnableAnim = new Runnable() {
        @Override
        public void run() {
            LinearLayout tip_main = findViewById(R.id.tip_main);
            String[] data = Configs.getConfig();
            TextView tip_user = findViewById(R.id.tip_user);
            tip_user.setText(data[0]);
            TextView tip_content = findViewById(R.id.tip_content);
            tip_content.setText(data[1]);
            TextView tip_time = findViewById(R.id.tip_time);
            tip_time.setText(data[2]);
            Animation animation= AnimationUtils.loadAnimation(PaidActivity.this,R.anim.anim_slide_in_bottom);   //得到一个LayoutAnimationController对象；
            LayoutAnimationController controller = new LayoutAnimationController(animation);   //设置控件显示的顺序；
            controller.setOrder(LayoutAnimationController.ORDER_NORMAL);   //设置控件显示间隔时间；
            controller.setDelay(1f);
            tip_main.setLayoutAnimation(controller);
            handler.postDelayed(this,2000);
        }
    };

    void onInit(){
        AppCompatTextView txt_title = findViewById(R.id.txt_title);
        txt_title.setText("会员充值");

        id = getIntent().getStringExtra("id");

        AppCompatImageView but_left = findViewById(R.id.but_left);
        but_left.setVisibility(View.VISIBLE);
        but_left.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                onKeyBack();
            }
        });


        handlerAnim.postDelayed(runnableAnim,0);

        payListView = findViewById(R.id.pay_list);
        payAdapter = new PayAdapter(this);
        payListView.setAdapter(payAdapter);
        View head = View.inflate(this,R.layout.view_paid_head,null);
        payListView.addHeaderView(head,null,false);

        View foot = View.inflate(this,R.layout.view_paid_foot_hp,null);
        payListView.addFooterView(foot,null,false);

        View info = View.inflate(this,R.layout.view_info_foot,null);
        TextView pay_info = info.findViewById(R.id.pay_info);
        pay_info.setText(GetConfig.pay_server_shuoming);

        CListView list_hp = foot.findViewById(R.id.list_hp);
        HpAdapter hpAdapter = new HpAdapter(this);
        list_hp.addFooterView(pay_info,null,false);

        list_hp.setAdapter(hpAdapter);
        ArrayList<HpItem> list = new ArrayList<>();
        for (int i=0;i<4;i++){
            HpItem  item = new HpItem();
            item.icon = Configs.icon[i];
            item.name = Configs.name[i];
            item.content = Configs.content[i];
            item.image = Configs.image[i];
            list.add(item);
        }
        hpAdapter.setList(list);

        payListView.setItemChecked(1,true);

        CheckBox pay_rb = findViewById(R.id.rb_pay);
        pay_rb.setChecked(false);

        TextView pay_txt = findViewById(R.id.txt_pay);
        pay_txt.setText(SpanText.getClickableHtml(this,htmlContent));
        pay_txt.setMovementMethod(LinkMovementMethod.getInstance());



        TextView but_pay = findViewById(R.id.but_pay);
        but_pay.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                if(!pay_rb.isChecked()){
//                    onToast("请阅读并勾选协议!");
                   new  DialogTips(PaidActivity.this, new DialogTips.onClickCallback() {
                       @Override
                       public void onCall(DialogTips dialog, int type) {
                           if(type==0){
                               dialog.cancel();
                           }
                       }
                   },-1,"温馨提示","请阅读并勾选协议",null,"去阅读").show();
                    return;
                }
                PayDialog payDialog = new PayDialog(PaidActivity.this);
                payDialog.setPayWayEvent(new PayWayEvent() {
                    @Override
                    public void onEvent(PayTypeItem payTypeItem) {
                        showProgressDialog("正在获取数据...");
                        item= payAdapter.getItem(  payListView.getCheckedItemPosition()-1);
                        Order.onCreateOrder(PaidActivity.this,item.getMember_id(),null, new NetEvent() {
                            @Override
                            public void onLoad(int state, String message) {
                                if(state==0){
                                    Order.onPayOrder(PaidActivity.this,Order.order_id, payTypeItem.payway, new NetEvent() {
                                        @Override
                                        public void onLoad(int state, String message) {
                                            if(state==0){//获取成功
                                                if(payTypeItem.payway==1){//支付宝支付
                                                    new Thread(new Runnable() {
                                                        @Override
                                                        public void run() {
                                                            PayTask alipay = new PayTask(PaidActivity.this);
                                                            Map<String, String> result = alipay.payV2(message, true);
                                                            Message msg = new Message();
                                                            msg.what = 1;
                                                            msg.obj = result;
                                                            mHandler.sendMessage(msg);
                                                        }
                                                    }).start();
                                                }else if(payTypeItem.payway==2){//扫描支付
                                                    scanPayDialog = new ScanPayDialog(PaidActivity.this,message);
                                                    scanPayDialog.setCancelEvent(new CancelEvent() {
                                                        @Override
                                                        public void setCancel() {
                                                            handler.removeCallbacks(runnable);
                                                        }
                                                    });
                                                    scanPayDialog.show();
                                                    hideProgressDialog(100, null);
                                                    handler.postDelayed(runnable,2000);
                                                }
                                            }else {
                                                hideProgressDialog(100, null);
                                            }
                                        }
                                    });
                                }else{
                                    onToast("获取订单失败，请稍后重试！");
                                    hideProgressDialog(100, null);
                                }
                            }
                        });
                    }
                });
                payDialog.show();
            }
        });
        onGetNet(id);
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
                    Order.onCheckPayStatus(PaidActivity.this,Order.order_id, new NetEvent() {
                        @Override
                        public void onLoad(int state, String message) {
                            if(state==0) {
                                User.onGetUserInfo(PaidActivity.this,new NetEvent() {
                                    @Override
                                    public void onLoad(int state, String message) {
                                        hideProgressDialog(100, new NetEvent() {
                                            @Override
                                            public void onLoad(int state, String message) {
                                                if(scanPayDialog!=null){
                                                    scanPayDialog.setCancel();
                                                    scanPayDialog =null;
                                                }
                                                onFinishActivity();
//                                                EventBus.getDefault().post(new PaidEvent());
                                                LiveEventBus.get("Paid").post(new PaidEvent());
                                            }
                                        });
                                    }
                                });
                            }else{
                                hideProgressDialog(100,null);
                                onToast(message.toString());
                            }
                        }
                    });
                } else {
                    // 该笔订单真实的支付结果，需要依赖服务端的异步通知。
                    hideProgressDialog(100, null);
                    if(!TextUtils.isEmpty(memo)) {
                        onToast(memo);
                    }else{
                        onToast(resultInfo);
                    }
                }

            }
            return false;
        }
    });


    void onGetNet(String id){
        Order.onMemberList(PaidActivity.this,id,payAdapter, new NetEvent() {
            @Override
            public void onLoad(int state,String msg) {
                payAdapter.notifyDataSetChanged();
            }
        });
    }



}