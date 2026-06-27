package com.file.app.model;

import android.content.Context;
import android.util.Config;
import android.util.Log;
import android.widget.Toast;

import com.file.app.config.Configs;
import com.file.app.db.DbMain;
import com.file.app.event.NetEvent;
import com.file.app.event.NetResult;
import com.file.app.tools.Tools;

import org.json.JSONException;
import org.json.JSONObject;
import org.xutils.db.annotation.Column;
import org.xutils.db.annotation.Table;
import org.xutils.ex.DbException;
import org.xutils.http.RequestParams;

@Table(name = "User")
public class User {
    @Column(name="uid",isId = true)
    public  String uid;
    @Column(name="head_img")
    public  String head_img;
    @Column(name="username")
    public  String username;
    @Column(name="token")
    public  String token;
    @Column(name="vip_level")
    public  int vip_level;
    @Column(name="vip_name")
    public  String vip_name;
    @Column(name="vip_end_date")
    public  String vip_end_date;

    public String getHead_img() {
        return head_img;
    }

    public void setHead_img(String head_img) {
        this.head_img = head_img;
    }

    public String getUid() {
        return uid;
    }

    public void setUid(String uid) {
        this.uid = uid;
    }

    public String getUsername() {
        return username;
    }

    public void setUsername(String username) {
        this.username = username;
    }

    public String getToken() {
        return token;
    }

    public void setToken(String token) {
        this.token = token;
    }

    public int getVip_level() {
        return vip_level;
    }

    public void setVip_level(int vip_level) {
        this.vip_level = vip_level;
    }

    public String getVip_name() {
        return vip_name;
    }

    public void setVip_name(String vip_name) {
        this.vip_name = vip_name;
    }

    public String getVip_end_date() {
        return vip_end_date;
    }

    public void setVip_end_date(String vip_end_date) {
        this.vip_end_date = vip_end_date;
    }



    public static void onAppRegister(Context context,NetEvent event){
        try {
            User user = DbMain.db().findFirst(User.class);
            if(user==null){
                onRegister(context,event);
            }else{
                event.onLoad(0,null);
            }
        } catch (Exception e) {
            e.printStackTrace();
        }

    }

    static void onRegister(Context context, NetEvent event){
        RequestParams params = new RequestParams(Configs.HTTP_REGISTER);
        params.addParameter("phone_vender",Tools.getDeviceBrand());
        params.addParameter("qd_ident",Tools.getChannelId(context));
        params.addParameter("imei",Tools.getAndroidId(context));
        params.addParameter("oaid",Configs.OAID);
        try {
            Log.e(">>>>>","oaid:"+params.toJSONString());
        } catch (JSONException e) {
            throw new RuntimeException(e);
        }
        NetModel.onNetHttp(params, new NetResult() {
            @Override
            public void onResult(int rcode, String result) {
                try {
                    Log.e(">>>>","rcode:"+rcode+","+result);
                    if(rcode==0) {
                        JSONObject object = new JSONObject(result);
                        int code = object.optInt("code");
                        String msg = object.optString("msg");
                        if (code == 0) {
                            JSONObject data = object.optJSONObject("data");
                            User user = new User();
                            user.setUid(data.optString("uid"));
                            user.setToken(data.optString("token"));
                            user.setHead_img(data.optString("head_img"));
                            user.setUsername(data.optString("username"));
                            user.setVip_level(0);
                            user.setVip_name("");
                            user.setVip_end_date("");
                            DbMain.db().saveOrUpdate(user);
                            event.onLoad(code, msg);
                        }else{
                            Toast.makeText(context, msg, Toast.LENGTH_SHORT).show();
                        }
                    }else{
                        event.onLoad(rcode, result);
                    }
                } catch (Exception e) {
                    e.printStackTrace();
                }
            }
        });

    }


    public static void onGetUserInfo(Context context,NetEvent netEvent){
        RequestParams params = new RequestParams(Configs.HTTP_GETUSERINFO);
        try {
            User user = DbMain.db().findFirst(User.class);
            params.addParameter("uid",user.uid);
            params.addParameter("token",user.token);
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
                                user.setUid(data.optString("uid"));
                                user.setHead_img(data.optString("head_img"));
                                user.setUsername(data.optString("username"));
                                int vip_level = data.optInt("vip_level");
                                user.setVip_level(vip_level);
                                user.setVip_name(data.optString("vip_name"));
                                user.setVip_end_date(data.optString("vip_end_date"));
                                DbMain.db().saveOrUpdate(user);
                                PayStatus status = DbMain.db().findFirst(PayStatus.class);
//                                if(Config.DEBUG) {
//                                    vip_level = 4;//仅供测试使用
//                                }
                                if(status==null){
                                    status =new PayStatus();
                                }
                                if(vip_level==0){//
                                    status.status_rm = false;
                                    status.status_hx = false;
                                }
                                if(vip_level>0&&vip_level<=3){
                                    status.status_rm = true;
                                    status.status_hx = false;
                                }

                                if(vip_level==4){
                                    status.status_rm = true;
                                    status.status_hx = true;
                                }

                                if(status.status_wx&&vip_level!=5){
                                    status.status_wx = false;
                                }

                                if(status.status_pg&&vip_level!=6){
                                    status.status_pg = false;
                                }

                                if(vip_level==5){//苹果专项会员
                                    status.status_pg = true;
                                }

                                if(vip_level==6){//微信
                                    status.status_wx = true;
                                }
                                DbMain.db().saveOrUpdate(status);
                                netEvent.onLoad(code, msg);
                            }else{
                                Toast.makeText(context, msg, Toast.LENGTH_SHORT).show();
                            }
                        }
                    } catch (Exception e) {
                        e.printStackTrace();
                    }

                }
            });
        } catch (DbException e) {
            e.printStackTrace();
        }

    }

}
