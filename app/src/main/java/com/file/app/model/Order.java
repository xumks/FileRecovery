package com.file.app.model;

import android.content.Context;
import android.util.Log;
import android.widget.Toast;

import com.file.app.config.Configs;
import com.file.app.db.DbMain;
import com.file.app.event.NetEvent;
import com.file.app.event.NetResult;
import com.file.app.ui.activity.paid.adapter.PayAdapter;
import com.file.app.ui.activity.paid.item.PayItem;
import com.file.app.ui.fragment.order.OrderAdapter;
import com.file.app.ui.fragment.order.OrderItem;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;
import org.xutils.common.Callback;
import org.xutils.http.RequestParams;
import org.xutils.x;

import java.util.ArrayList;

/***
 * 订单处理
 */
public class Order {
    public static  int order_id;
    /***
     * 创建订单
     * @param member_id
     * @param event
     */
    public static void onCreateOrder(Context context,int member_id,String wxid, NetEvent event){
        try {
            User user = DbMain.db().findFirst(User.class);
            RequestParams params = new RequestParams(Configs.HTTP_CREATEORDER);
            params.addParameter("member_id", member_id);
            params.addParameter("uid", user.uid);
            params.addParameter("token", user.token);
            if(member_id==6){
                params.addParameter("wxid",wxid);
            }
            NetModel.onNetHttp(params, new NetResult() {
                @Override
                public void onResult(int rcode, String result) {
                    try {
                        if(rcode==0) {
                            JSONObject object = new JSONObject(result);
                            int code = object.optInt("code");
                            String msg = object.optString("msg");
                            if (code == 0) {
                                JSONObject obj = object.optJSONObject("data");
                                order_id = obj.optInt("order_id");
                                event.onLoad(0, msg);
                            }else{
                                Toast.makeText(context, msg, Toast.LENGTH_SHORT).show();
                            }
                        }else{
                            event.onLoad(1, result);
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

    /***
     * 支付订单
     * @param order_id
     * @param event
     */
    public static void onPayOrder(Context context,int order_id,int pay_way, NetEvent event){
        try {
            User user = DbMain.db().findFirst(User.class);
            RequestParams params = new RequestParams(Configs.HTTP_PAYORDER);
            params.addParameter("order_id", order_id);
            params.addParameter("uid", user.uid);
            params.addParameter("token", user.token);
            params.addParameter("pay_way",pay_way);
            NetModel.onNetHttp(params, new NetResult() {
                @Override
                public void onResult(int rcode, String result) {
                    try {
                        if(rcode==0) {
                            boolean isJson = isJson(result);
                            if (isJson) {
                                JSONObject object = new JSONObject(result);
                                int code = object.optInt("code");
                                String msg = object.optString("msg");
                                if(code!=0){
                                    Toast.makeText(context, msg, Toast.LENGTH_SHORT).show();
                                }
                                event.onLoad(code, msg);
                            } else {
                                event.onLoad(0, result);
                            }
                        }else{
                            event.onLoad(rcode, result);
                        }
                    } catch (Exception e) {
                        e.printStackTrace();
                    }

                }
            });
        }catch (Exception ex){
            ex.printStackTrace();
        }
    }

   static boolean isJson(String json){
        try{
            JSONObject obj = new JSONObject(json);
        }catch (Exception ex){
            return false;
        }
        return true;
    }
    /***
     * 检查支付状态
     * @param order_id
     * @param event
     */
    public static void onCheckPayStatus(Context context,int  order_id, NetEvent event){
        try {
            User user = DbMain.db().findFirst(User.class);
            RequestParams params = new RequestParams(Configs.HTTP_CHECKPAYSTATUS);
            params.addParameter("order_id", order_id);
            params.addParameter("uid", user.uid);
            params.addParameter("token", user.token);
            NetModel.onNetHttp(params, new NetResult() {
                @Override
                public void onResult(int rcode, String result) {
                    try {
                        if(rcode==0) {
                            JSONObject object = new JSONObject(result);
                            int code = object.optInt("code");
                            String msg = object.optString("msg");
                            event.onLoad(code, msg);
                        }else{
                            event.onLoad(rcode, result);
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

   public static int pstatus;
    /***
     * 获取订单列表
     * @param status
     * @param event
     */
    public static void onGetOrderList(Context context,int status, OrderAdapter orderAdapter, NetEvent event){
        try {
            pstatus = status;
            User user = DbMain.db().findFirst(User.class);
            RequestParams params = new RequestParams(Configs.HTTP_ORDERLIST);
            if(status!=-1) {
                params.addParameter("status", status);
            }
            params.addParameter("uid", user.uid);
            params.addParameter("token", user.token);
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
                                ArrayList<OrderItem> list = new ArrayList<>();
                                for (int i = size - 1; i >= 0; i--) {
                                    JSONObject obj = data.optJSONObject(i);
                                    OrderItem item = new OrderItem();
                                    item.setId(obj.optInt("id"));
                                    item.setOrder_code(obj.optString("order_code"));
                                    int status = obj.optInt("status");
//                                    int status = 1;
                                    if (status == 1) {
                                        item.setPay_date(obj.optString("pay_date"));
                                    }
                                    item.setStatus(status);
                                    item.setOrder_money(obj.optString("order_money"));
                                    item.setMember_name(obj.optString("member_name"));
                                    item.setMember_desc(obj.optString("member_desc").replace('|', '\n'));
                                    item.setMember_time(obj.optString("member_time"));
                                    list.add(item);
                                }
                                orderAdapter.setList(list);
                                event.onLoad(0, msg);
                            }else{
                                Toast.makeText(context, msg, Toast.LENGTH_SHORT).show();
                            }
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


    /***
     * 问题反馈
     * @param order_id
     * @param event
     */
    public static void onFeedBack(int order_id,String content,String tel, NetEvent event){
        try {
            User user = DbMain.db().findFirst(User.class);
            RequestParams params = new RequestParams(Configs.HTTP_FEEDBACK);
            params.addParameter("order_id", order_id);
            params.addParameter("content", content);
            params.addParameter("tel", tel);
            params.addParameter("uid", user.uid);
            params.addParameter("token", user.token);
            NetModel.onNetHttp(params, new NetResult() {
                @Override
                public void onResult(int rcode, String result) {
                    try {
                        if(rcode==0) {
                            JSONObject object = new JSONObject(result);
                            int code = object.optInt("code");
                            String msg = object.optString("msg");
                            event.onLoad(code, msg);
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

    /***
     * 会员列表
     * @param payAdapter
     * @param event
     */
    public static void onMemberList(Context context,String id,PayAdapter payAdapter, NetEvent event){
        try {
            RequestParams params = new RequestParams(Configs.HTTP_MEMBERLIST);
            params.addParameter("id", id);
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
                                    PayItem item = new PayItem();
                                    item.setMember_id(obj.optInt("id"));
                                    item.setOriginal_price(obj.optString("original_price"));
                                    item.setPresent_price(obj.optString("present_price"));

                                    item.setMember_name(obj.optString("member_name"));
                                    item.setMember_deadline(obj.optString("member_deadline"));

                                    item.setMember_desc(obj.optString("member_desc").replace('|', '\n'));
                                    item.setRecommended_desc(obj.optString("recommended_desc").trim());
                                    payAdapter.setItem(item);
                                }
                                event.onLoad(0,msg);
                            }else {
                                Toast.makeText(context, msg, Toast.LENGTH_SHORT).show();
                            }
                        }else{
                            event.onLoad(rcode,result);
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
