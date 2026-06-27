package com.file.app.model;

import android.content.Context;
import android.text.TextUtils;
import android.util.Log;
import android.widget.Toast;

import com.file.app.config.Configs;
import com.file.app.db.DbMain;
import com.file.app.event.NetEvent;
import com.file.app.event.NetResult;

import org.json.JSONObject;
import org.xutils.common.Callback;
import org.xutils.ex.DbException;
import org.xutils.http.RequestParams;
import org.xutils.x;

public class GetConfig {
    /**关于我们*/
    public static String about_me;
    /**用户协议*/
    public static String user_agreement;
    /**隐私条款*/
    public static String privacy_policy;
    /**版本*/
    public static String version;
    /**客服地址*/
    public static String kefu_link;
    /**人工地址*/
    public static String regong_neirong;
    /**首页广告位*/
    public static String index_banner_img ;
    /**服务协议*/
    public static String pay_server_shuoming ;
    /**苹果会员*/
    public static String pingguo_neirong;
    /**ID加好友内容*/
    public static String wxjiahaoyou_neirong;
    /**软件下载地址*/
    public static String software_download_link;
    /**客服类型  1-保持原有逻辑  2-全部都能打开*/
    public static int customer_service_type;

    public static void onGetConfig(Context context,NetEvent netEvent){
//        if(!TextUtils.isEmpty(user_agreement)){
//            netEvent.onLoad(0,"");
//            return;
//        }
        RequestParams params = new RequestParams(Configs.HTTP_CONFIGGET);

        try {
            User user = DbMain.db().findFirst(User.class);
            if(user!=null) {
                params.addParameter("uid", user.uid);
            }
        } catch (DbException e) {
            throw new RuntimeException(e);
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
                            JSONObject data = object.optJSONObject("data");
                            about_me = data.optString("about_me");
                            user_agreement = data.optString("user_agreement");
                            privacy_policy = data.optString("privacy_policy");
                            kefu_link = data.optString("kefu_link");
                            version = data.optString("version");
                            regong_neirong = data.optString("regong_neirong");
                            index_banner_img = data.optString("index_banner_img");
                            pay_server_shuoming = data.optString("pay_server_shuoming");
                            pingguo_neirong = data.optString("pingguo_neirong");
                            wxjiahaoyou_neirong = data.optString("wxjiahaoyou_neirong");
                            software_download_link = data.optString("software_download_link");
                            customer_service_type = data.optInt("customer_service_type");
                            netEvent.onLoad(0, msg);
                        }else{
                            Toast.makeText(context, msg, Toast.LENGTH_SHORT).show();
                        }
                    }
                } catch (Exception e) {
                    e.printStackTrace();
                }

            }

        });
    }
}
