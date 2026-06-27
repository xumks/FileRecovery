package com.file.app.model;

import android.content.Context;
import android.util.Log;
import android.widget.Toast;

import com.file.app.config.Configs;
import com.file.app.db.DbMain;
import com.file.app.event.NetEvent;
import com.file.app.event.NetResult;
import com.file.app.ui.activity.problem.ProblemAdapter;
import com.file.app.ui.activity.problem.ProblemItem;
import com.file.app.ui.fragment.help.HelpItem;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;
import org.xutils.common.Callback;
import org.xutils.http.RequestParams;
import org.xutils.x;

import java.util.ArrayList;

/***
 * 问题模块
 */
public class Problem {
    public static void onGetProblem(Context context,ProblemAdapter adapter, NetEvent event){
        try {
            RequestParams params = new RequestParams(Configs.HTTP_PROBLEMS);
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
                                ArrayList<ProblemItem> list = new ArrayList<>();
                                for (int i = size - 1; i >= 0; i--) {
                                    JSONObject obj = data.optJSONObject(i);
                                    ProblemItem item = new ProblemItem();
                                    item.setId(obj.optInt("id"));
                                    item.setTitle(obj.optString("title"));
                                    item.setContent(obj.optString("content"));
                                    item.setCreate_date(obj.optString("create_date"));
                                    list.add(item);
                                }
                                adapter.setList(list);
                                event.onLoad(0, msg);
                            }else{
                                Toast.makeText(context, msg, Toast.LENGTH_SHORT).show();
                            }
                        }else{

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
