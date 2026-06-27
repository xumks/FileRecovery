package com.file.app.config;

import android.os.Environment;
import android.util.Log;

import com.file.app.R;

import java.io.File;
import java.util.HashMap;
import java.util.Random;

/***
 * 地址配置
 */
public class Configs {
    //友盟
    public static String UM_KEY = "63593ac988ccdf4b7e54b2c7";

    public static  String APP_NAME = "手机数据修复精灵";
    //音乐路径
    public static   String MUSIC_PATH = null;
    //图片路径
    public static   String PICTURE_PATH =null;
    //文档路径
    public static   String OFFICE_PATH = null;
    //视频路径
    public static   String VIDEO_PATH = null;
    //唯一编号
    public static String OAID;
   public static String getFileRoot(String dir){
            StringBuffer buffer = new StringBuffer();
            buffer.append(Environment.getExternalStorageDirectory());
            buffer.append(File.separator);
            buffer.append(APP_NAME);
            buffer.append(File.separator);
            buffer.append(dir);
            buffer.append(File.separator);
            String url = buffer.toString();
            File file = new File(url);
            if(!file.exists()){
                file.mkdirs();
            }
            return url;
    }
    //正式地址
    public static final String HTTP_URL= "http://apphf.kfshuifu.com/api/";
    //测试地址
//    public static final String HTTP_URL= "http://shujuhuifu.tvx58.info/api/";
    //设备注册
    public static final String HTTP_REGISTER = HTTP_URL+"login/register";
    //用户信息
    public static final String HTTP_GETUSERINFO = HTTP_URL+"user/getUserinfo";

    //问题反馈
    public static final String HTTP_CONFIGGET =  HTTP_URL+"config/get";

    //获取案例列表
    public static final String HTTP_HELPLIST =  HTTP_URL+"help/get_list";

    //获取问题列表
    public static final String HTTP_PROBLEMS =  HTTP_URL+"Commonproblem/get_list";

    //创建订单
    public static final String HTTP_CREATEORDER =  HTTP_URL+"order/create";

    //支付订单
    public static final String HTTP_PAYORDER =  HTTP_URL+"order/pay";

    //检查支付状态
    public static final String HTTP_CHECKPAYSTATUS =  HTTP_URL+"order/check_pay_status";

    //订单列表
    public static final String HTTP_ORDERLIST = HTTP_URL+"order/order_list";

    //问题反馈
    public static final String HTTP_FEEDBACK =  HTTP_URL+"order/feedback";

    //会员列表
    //channel1使用list2
    public static final String HTTP_MEMBERLIST =  HTTP_URL+"member/list2";
    //其他渠道还是用list
//    public static final String HTTP_MEMBERLIST =  HTTP_URL+"member/list";


    //配置参数
    public static  final String[] phone = {"小米10s用户","小米11用户","小米12S用户","小米12X用户","小米12S用户","OPPO_reno8用户","华为P30用户","华为P20用户",
            "荣耀P30用户","一加9用户","一加8用户","一加9Pro用户","vivoX21用户","魅族18用户","魅族18s用户","魅族18Pro用户","魅族18s Pro用户","魅族17用户","魅族18X用户","MOTO S用户","华为mate20用户","华为mate30用户",
            "三星S21用户","三星S22用户","苹果11用户","苹果12用户","苹果mini3用户"};

    public static final String[] backtype={"好友恢复找回成功","聊天记录恢复成功",
            "图片恢复成功","音频恢复成功","视频恢复成功","文档恢复成功","备忘录恢复成功",
            "短信恢复成功","账单恢复成功","QQ记录恢复成功"};

    public static String[] getConfig(){
        String[] data =new String[3];
        Random random =new Random();
        int index =Math.abs( random.nextInt(Configs.phone.length));
        data[0] = phone[index];
        index =Math.abs( random.nextInt(Configs.backtype.length));
        data[1] = backtype[index];
        index =Math.abs( random.nextInt(60));
        StringBuffer buf = new StringBuffer();
        buf.append(index);
        buf.append("分钟前");
        data[2] = buf.toString();
        buf.delete(0,buf.length());
        buf =null;
        return data;
    }

    public static int[] icon = {R.drawable.ic_head0,R.drawable.ic_head1,R.drawable.ic_head2,R.drawable.ic_head3};
    public static String[] name = {"小人物","See You","长点心吧","四叶草"};
    public static String[] content={"刚开始以为是骗人的，真没想到全都恢复出来，还把之前删除的图片也都恢复了，还把我删除了N次的恶友也给恢复了，太强大了",
            "儿子玩手机的时候一下把照片全部删除格式化了，多亏了这个软件，真的很棒。",
    "一不小心把用户资料都给删除了，用了这个软件，全都恢复出来了，点赞。",
            "因为家庭琐事跟老公吵架，一气之下删除了老公，多亏了这个软件，把我们的点点滴滴又恢复出来，yyds."};
    public static int[]image = {R.drawable.ic_img0,-1,R.drawable.ic_img1,-1};

    public static int[] payicon = {R.drawable.ic_paid_i11,R.drawable.ic_paid_i12};
    public static String[] paytitle = {"支付宝支付","支付宝扫码支付"};
    public static int[] payway = {1,2};

}
