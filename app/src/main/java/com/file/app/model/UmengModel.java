package com.file.app.model;

import android.content.Context;
import android.text.TextUtils;
import android.util.Config;

import androidx.annotation.NonNull;

import com.file.app.config.Configs;
import com.file.app.tools.Tools;
import com.jeremyliao.liveeventbus.LiveEventBus;
import com.umeng.analytics.MobclickAgent;
import com.umeng.commonsdk.UMConfigure;
import com.umeng.commonsdk.listener.OnGetOaidListener;

import java.util.HashMap;
import java.util.Map;

public class UmengModel {
    /***
     * 渠道渠道
     */
    final static HashMap<String,String> channelmap = new HashMap<>();
    /***
     * 事件对应
     */
    final static Map<String, Object> eventmap = new HashMap<String, Object>();

    static{
        channelmap.put("channel1","百度1");
        channelmap.put("channel2","百度2");
        channelmap.put("channel3","百度3");
        channelmap.put("channel4","搜狗1");
        channelmap.put("channel5","搜狗2");
        channelmap.put("channel6","神马1");
        channelmap.put("channel7","神马2");


        eventmap.put("xf_xiangce","恢复图片");
        eventmap.put("hf_music","恢复音频");
        eventmap.put("hf_video","恢复视频");
        eventmap.put("hf_file","恢复文件");

        eventmap.put("hf_wxhy","恢复微信好友");
        eventmap.put("hf_wxlt","恢复微信记录");
        eventmap.put("hf_bwl","恢复备忘录");
        eventmap.put("hf_duanxin","恢复短信");
        eventmap.put("hf_wx_List","恢复微信账单");
        eventmap.put("hf_qq","恢复QQ");

        eventmap.put("hf_fenxiang","分享");

        eventmap.put("hf_wxid","ID加好友");
        eventmap.put("hf_iphone","恢复苹果系统");
    }

    public static String getChannelName(String id){
        return channelmap.get(id);
    }


    /***
     * 事件ID	事件名称
     * hf_wxlt	恢复微信聊天
     * hf_fenxiang	分享
     * hf_qq	恢复QQ
     * hf_wx_List	恢复微信账单
     * hf_music	恢复音频
     * hf_wxid	wxid加友
     * hf_duanxin	恢复短信
     * hf_bwl	恢复备忘录
     * hf_video	视频恢复
     * xf_xiangce	相册恢复
     * hf_wxhy	恢复微信好友
     * hf_iphone	恢复苹果
     * hf_file	恢复文件
     *
     * @param context
     * @param id
     */
    public static void sendUmEvent(Context context, String id, @NonNull String data){
        Map<String, Object> senddata = new HashMap<String, Object>();
        senddata.put("info",  String.valueOf(eventmap.get(id)));
        MobclickAgent.onEventObject(context, id, senddata);
    }

    /***
     * 初始化
     * @param context
     */
    public static void onInit(Context context){
        try {
            String channelname = UmengModel.getChannelName(Tools.getChannelId(context));
            UMConfigure.preInit(context, Configs.UM_KEY, channelname);
            UMConfigure.init(context,Configs.UM_KEY,channelname,UMConfigure.DEVICE_TYPE_PHONE,"");
            // 支持在子进程中统计自定义事件
            UMConfigure.setProcessEvent(true);
            UMConfigure.submitPolicyGrantResult(context, true);
            UMConfigure.getOaid(context, new OnGetOaidListener() {
                @Override
                public void onGetOaid(String s) {
                    Configs.OAID = s;
                    LiveEventBus.get("Register").post(s);
                }
            });
            MobclickAgent.setPageCollectionMode(MobclickAgent.PageMode.AUTO);
            UMConfigure.setLogEnabled(false);
        }catch (Exception ex){
            ex.printStackTrace();
        }
    }

}
