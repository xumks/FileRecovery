package com.file.app.ui.activity.paid;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.AppCompatImageView;
import androidx.appcompat.widget.AppCompatTextView;

import android.annotation.SuppressLint;
import android.content.Intent;
import android.os.Bundle;
import android.os.Handler;
import android.os.Message;
import android.text.TextUtils;
import android.text.method.LinkMovementMethod;
import android.view.View;
import android.view.animation.Animation;
import android.view.animation.AnimationUtils;
import android.view.animation.LayoutAnimationController;
import android.widget.AdapterView;
import android.widget.CheckBox;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.ListView;
import android.widget.TextView;
import android.widget.Toast;

import com.alipay.sdk.app.PayTask;
import com.file.app.R;
import com.file.app.config.Configs;
import com.file.app.db.DbMain;
import com.file.app.event.CancelEvent;
import com.file.app.event.NetEvent;
import com.file.app.event.NetResult;
import com.file.app.event.PaidEvent;
import com.file.app.model.GetConfig;
import com.file.app.model.NetModel;
import com.file.app.model.Order;
import com.file.app.model.PayStatus;
import com.file.app.model.User;
import com.file.app.ui.activity.WxActivity;
import com.file.app.ui.activity.paid.adapter.HpAdapter;
import com.file.app.ui.activity.paid.adapter.PayAdapter;
import com.file.app.ui.activity.paid.adapter.PayTypeAdapter;
import com.file.app.ui.activity.paid.item.HpItem;
import com.file.app.ui.activity.paid.item.PayItem;
import com.file.app.ui.activity.paid.item.PayTypeItem;
import com.file.app.uibase.BaseActivity;
import com.file.app.widget.CListView;
import com.file.app.widget.PayDialog;
import com.file.app.widget.ScanPayDialog;
import com.file.app.widget.span.SpanText;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;
import org.xutils.ex.DbException;
import org.xutils.http.RequestParams;

import java.util.ArrayList;
import java.util.Map;

public class WXFriendActivity extends BaseActivity {
    final  String htmlContent =
            "<a href=\"a.html\" >《用户协议》</a>和<a href=\"b.html\">《隐私政策》</a>";

    ListView payListView;
    PayTypeAdapter payAdapter;
    TextView present_price;
    TextView member_name;
    TextView member_desc;
    TextView recommended_desc;
    EditText wxid;
    int id;
    PayTypeItem payTypeItem;
    ScanPayDialog payDialog =null;
    @Override
    public void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_wxfriend);
        onInit();
    }

    Handler handler = new Handler();

    Runnable runnable=new Runnable(){
        @Override
        public void run() {
            // TODO Auto-generated method stub
            //要做的事情，这里再次调用此Runnable对象，以实现每两秒实现一次的定时器操作
            Order.onCheckPayStatus(WXFriendActivity.this,Order.order_id, new NetEvent() {
                @Override
                public void onLoad(int state, String message) {
                    if (state == 0) {
                        handler.removeCallbacks(runnable);
                        User.onGetUserInfo(WXFriendActivity.this,new NetEvent() {
                            @Override
                            public void onLoad(int state, String message) {
                                try {
                                    if(payDialog!=null){
                                        payDialog.setCancel();
                                        payDialog =null;
                                    }
                                    onFinishActivity();
                                    Intent intent = new Intent(WXFriendActivity.this, WxActivity.class);
                                    intent.putExtra("title",getString(R.string.txt_wx));
                                    intent.putExtra("content",GetConfig.wxjiahaoyou_neirong);
                                    startActivity(intent,false);
                                } catch (Exception e) {
                                    e.printStackTrace();
                                }
                            }
                        });
                    }else{
                        handler.postDelayed(runnable, 2000);
                    }
                }
            });
        }};
    @Override
    protected void onKeyBack() {
        handler.removeCallbacks(runnable);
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
            Animation animation= AnimationUtils.loadAnimation(WXFriendActivity.this,R.anim.anim_slide_in_bottom);   //得到一个LayoutAnimationController对象；
            LayoutAnimationController controller = new LayoutAnimationController(animation);   //设置控件显示的顺序；
            controller.setOrder(LayoutAnimationController.ORDER_NORMAL);   //设置控件显示间隔时间；
            controller.setDelay(1f);
            tip_main.setLayoutAnimation(controller);
            handler.postDelayed(this,2000);
        }
    };
    void onInit(){
        AppCompatTextView txt_title = findViewById(R.id.txt_title);
        txt_title.setText("ID加好友");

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
        payAdapter = new PayTypeAdapter(this);
        View head = View.inflate(this,R.layout.view_wx_head,null);
        payListView.addHeaderView(head,null,false);
        present_price = head.findViewById(R.id.txt_money);
        member_name = head.findViewById(R.id.txt_type);
        member_desc =  head.findViewById(R.id.txt_info);
        recommended_desc = head.findViewById(R.id.txt_user);
        wxid = head.findViewById(R.id.wx_id);

        payListView.setAdapter(payAdapter);
        payListView.setItemChecked(1,true);
        payListView.setOnItemClickListener(new AdapterView.OnItemClickListener() {
            @Override
            public void onItemClick(AdapterView<?> adapterView, View view, int i, long l) {
                payTypeItem = (PayTypeItem) adapterView.getItemAtPosition(i);
            }
        });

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

        CheckBox pay_rb = findViewById(R.id.rb_pay);
        pay_rb.setChecked(true);

        TextView pay_txt = findViewById(R.id.txt_pay);
        pay_txt.setText(SpanText.getClickableHtml(this,htmlContent));
        pay_txt.setMovementMethod(LinkMovementMethod.getInstance());

        TextView but_pay = findViewById(R.id.but_pay);
        but_pay.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                if(!pay_rb.isChecked()){
                    onToast("请确认同意!");
                    return;
                }
                String strwxid = wxid.getText().toString();
                if(TextUtils.isEmpty(strwxid)){
                    onToast("请填写正确的手机号");
                    return;
                }
                showProgressDialog("正在获取数据...");
                Order.onCreateOrder(WXFriendActivity.this,id,strwxid, new NetEvent() {
                    @Override
                    public void onLoad(int state, String message) {
                        if(state==0){
                            Order.onPayOrder(WXFriendActivity.this,Order.order_id,payTypeItem.payway, new NetEvent() {
                                @Override
                                public void onLoad(int state, String message) {
                                    if(state==0){//获取成功
                                        if(payTypeItem.payway==1){//支付宝
                                            new Thread(new Runnable() {
                                                @Override
                                                public void run() {
                                                    PayTask alipay = new PayTask(WXFriendActivity.this);
                                                    Map<String, String> result = alipay.payV2(message, true);
                                                    Message msg = new Message();
                                                    msg.what = 1;
                                                    msg.obj = result;
                                                    mHandler.sendMessage(msg);
                                                }
                                            }).start();
                                        }else if(payTypeItem.payway==2){//支付宝扫码支付
                                            payDialog = new ScanPayDialog(WXFriendActivity.this,message);
                                            payDialog.setCancelEvent(new CancelEvent() {
                                                @Override
                                                public void setCancel() {
                                                    handler.removeCallbacks(runnable);
                                                }
                                            });
                                            payDialog.show();
                                            hideProgressDialog(100,null);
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
        onGetNet();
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
                    Order.onCheckPayStatus(WXFriendActivity.this,Order.order_id, new NetEvent() {
                        @Override
                        public void onLoad(int state, String message) {
                            if(state==0) {
                                User.onGetUserInfo(WXFriendActivity.this,new NetEvent() {
                                    @Override
                                    public void onLoad(int state, String message) {
                                        hideProgressDialog(100, new NetEvent() {
                                            @Override
                                            public void onLoad(int state, String message) {
                                                if(payDialog!=null){
                                                    payDialog.setCancel();
                                                }
                                                onFinishActivity();
                                                Intent intent = new Intent(WXFriendActivity.this, WxActivity.class);
                                                intent.putExtra("title",getString(R.string.txt_wx));
                                                intent.putExtra("content",GetConfig.wxjiahaoyou_neirong);
                                                startActivity(intent,true);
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


    void onGetNet(){
        try {
            RequestParams params = new RequestParams(Configs.HTTP_MEMBERLIST);
            params.addParameter("id", 6);
            NetModel.onNetHttp(params, new NetResult() {
                @Override
                public void onResult(int rcode, String result) {
                    try {
                        if(rcode==0) {
                            JSONObject object = new JSONObject(result);
                            int code = object.optInt("code");
                            String msg = object.optString("msg");
                            if (code == 0) {
                                JSONArray data = object.optJSONArray("data");
                                int size = data.length();
                                for (int i = 0; i < size; i++) {
                                    JSONObject obj = data.optJSONObject(i);
                                    id = obj.optInt("id");
                                    present_price.setText(obj.optString("present_price")+"/次");
                                    member_name.setText(obj.optString("member_name"));
                                    member_desc.setText(obj.optString("member_desc").replace('|', '\n'));
                                    recommended_desc.setText(obj.optString("recommended_desc").trim());
                                }
                            }else {
                                Toast.makeText(WXFriendActivity.this, msg, Toast.LENGTH_SHORT).show();
                            }
                        }else{
                            Toast.makeText(WXFriendActivity.this, result, Toast.LENGTH_SHORT).show();
                        }
                    } catch (JSONException e) {
                        e.printStackTrace();
                    }

                }
            });
        }catch (Exception ex){
            ex.printStackTrace();
        }
    }
}