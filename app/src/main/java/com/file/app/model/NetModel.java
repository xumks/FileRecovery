package com.file.app.model;

import android.content.Context;
import android.util.Log;
import android.widget.Toast;

import com.file.app.event.NetResult;

import org.json.JSONObject;
import org.xutils.common.Callback;
import org.xutils.http.RequestParams;
import org.xutils.x;

public class NetModel {
    public static  void onNetHttp(RequestParams requestParams,NetResult netResult){
//        Log.d("debug>>>","==="+requestParams.toString());
        x.http().get(requestParams, new Callback.CommonCallback<String>() {
            @Override
            public void onSuccess(String result) {
//                Log.d("debug>>>","==="+result);
                netResult.onResult(0,result);
            }

            @Override
            public void onError(Throwable ex, boolean isOnCallback) {
                netResult.onResult(1,ex.getMessage());
            }

            @Override
            public void onCancelled(CancelledException cex) {

            }

            @Override
            public void onFinished() {

            }
        });
    }

    static boolean isJson(String json){
        try{
            JSONObject obj = new JSONObject(json);
        }catch (Exception ex){
            return false;
        }
        return true;
    }
}
