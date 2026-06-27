package com.file.app.ui.fragment.home;

import android.Manifest;
import android.app.Activity;
import android.content.Intent;
import android.content.SharedPreferences;
import android.graphics.drawable.Drawable;
import android.view.View;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.widget.AppCompatImageView;

import com.bumptech.glide.Glide;
import com.bumptech.glide.load.engine.DiskCacheStrategy;
import com.file.app.App;
import com.file.app.R;
import com.file.app.db.DbMain;
import com.file.app.event.NetEvent;
import com.file.app.model.GetConfig;
import com.file.app.model.PayStatus;
import com.file.app.model.UmengModel;
import com.file.app.model.User;
import com.file.app.tools.Tools;
import com.file.app.ui.activity.LogoActivity;
import com.file.app.ui.activity.MainActivity;
import com.file.app.ui.activity.WebActivity;
import com.file.app.ui.activity.WxActivity;
import com.file.app.ui.activity.music.MusicActivity;
import com.file.app.ui.activity.office.OfficeActivity;
import com.file.app.ui.activity.paid.PaidActivity;
import com.file.app.ui.activity.paid.WXFriendActivity;
import com.file.app.ui.activity.picture.PictureActivity;
import com.file.app.ui.activity.video.VideoActivity;
import com.file.app.uibase.BaseActivity;
import com.file.app.uibase.BaseFragement;
//import com.file.app.widget.DialogPrivate;
//import com.file.app.widget.DialogTips;
//import com.github.dfqin.grantor.PermissionListener;
//import com.github.dfqin.grantor.PermissionsUtil;
import com.file.app.widget.DialogPermission;
import com.jeff.permission.CheckPermission;
import com.jeff.permission.PermissionItem;
import com.jeff.permission.PermissionListener;
import com.jeremyliao.liveeventbus.LiveEventBus;
import com.umeng.umlink.MobclickLink;
//import com.yanzhenjie.permission.AndPermission;
//import com.yanzhenjie.permission.Permission;
//import com.yanzhenjie.permission.PermissionListener;
//import com.yanzhenjie.permission.Rationale;
//import com.yanzhenjie.permission.RationaleListener;
//import com.yanzhenjie.permission.AndPermission;
//import com.yanzhenjie.permission.Permission;
//import com.yanzhenjie.permission.PermissionListener;
//import com.yanzhenjie.permission.Rationale;
//import com.yanzhenjie.permission.RationaleListener;

import org.json.JSONArray;
import org.xutils.ex.DbException;

import java.util.List;
//
//import pub.devrel.easypermissions.AfterPermissionGranted;
//import pub.devrel.easypermissions.EasyPermissions;

/***
 * 主页
 */
public class HomeFragment extends BaseFragement {
    final int REQUEST_CODE_SETTING = 300;
    private SharedPreferences getPreferences() {
        if(preferences==null){
            preferences = getActivity().getSharedPreferences("Permission",0);
        }
        return preferences;
    }

    private boolean isShow(){
        return getPreferences().getBoolean("isshow",true);
    }

    private  void setShowPermission(final int index){
        if(isShow()) {
            new DialogPermission(getActivity(), new DialogPermission.onClickCallback() {
                @Override
                public void onCall(DialogPermission dialog, int type) {
                    LiveEventBus.get("RunSearch").post(index);
                }
            }).show();
        }else{
            LiveEventBus.get("RunSearch").post(index);
        }
    }
    SharedPreferences preferences = null;
    void checkPermissions(int index){
        CheckPermission.instance(getContext())
                .check(new PermissionItem(Manifest.permission.WRITE_EXTERNAL_STORAGE,Manifest.permission.READ_EXTERNAL_STORAGE,Manifest.permission.READ_PHONE_STATE).rationalMessage("获取本地存储和手机状态权限，访问照片和文件，用于数据和图片恢复功能").rationalButton("获取").needGotoSetting(true), new PermissionListener() {
                    @Override
                    public void permissionGranted() {
//                        toast("Permission Granted");
                        switch (index){
                            case 0: {
                                Intent intent = new Intent(getActivity(), PictureActivity.class);
                                intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
                                onStartActivity(intent, false, 0);
                                UmengModel.sendUmEvent(mContext, "xf_xiangce", "");
                            }
                            break;
                            case 1:{
                                Intent intent = new Intent(getActivity(), MusicActivity.class);
                                intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
                                onStartActivity(intent,false,0);
                                UmengModel.sendUmEvent(mContext,"hf_music","");
                            }
                            break;
                            case 2:{
                                Intent intent = new Intent(getActivity(), VideoActivity.class);
                                intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
                                onStartActivity(intent,false,0);
                                UmengModel.sendUmEvent(mContext,"hf_video","");
                            }
                            break;
                            case 3:{
                                Intent intent = new Intent(getActivity(), OfficeActivity.class);
                                intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
                                onStartActivity(intent,false,0);
                                UmengModel.sendUmEvent(mContext,"hf_file","");
                            }
                            break;
                        }
                        getPreferences().edit().putBoolean("isshow",false).commit();
                        App.getInstance().onAppInit();

                    }

                    @Override
                    public void permissionDenied() {
//                        toast("Permission Denied");
                    }
                });

    }
    void onUserInit(){
        try{
            LiveEventBus.get("RunSearch").observe(this, o->{
                int index = (int)o;
                checkPermissions(index);
            });
        }catch (Exception ex){
            ex.printStackTrace();
        }
    }
    @Override
    protected void initView() {
        int iw = 100;
        int ih = 100;
        //图片恢复
        TextView but_picture = mView.findViewById(R.id.but_picture);
        Drawable icon = getResources().getDrawable(R.drawable.ic_home_b0);
        icon.setBounds(0,0,iw,ih);
        but_picture.setCompoundDrawables(null, icon, null, null);
        but_picture.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
//                Intent intent = new Intent(getActivity(), PictureActivity.class);
//                intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
//                onStartActivity(intent,false,0);
//                UmengModel.sendUmEvent(mContext,"xf_xiangce","");
//                LiveEventBus.get("RunSearch").post(0);
                setShowPermission(0);
            }
        });
        //音频恢复
        TextView but_music = mView.findViewById(R.id.but_music);
        icon = getResources().getDrawable(R.drawable.ic_home_b1);
        icon.setBounds(0,0,iw,ih);
        but_music.setCompoundDrawables(null, icon, null, null);
        but_music.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
//                Intent intent = new Intent(getActivity(), MusicActivity.class);
//                intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
//                onStartActivity(intent,false,0);
//                UmengModel.sendUmEvent(mContext,"hf_music","");
//                LiveEventBus.get("RunSearch").post(1);
                setShowPermission(1);
            }
        });
        //视频恢复
        TextView but_vedio = mView.findViewById(R.id.but_vedio);
        icon = getResources().getDrawable(R.drawable.ic_home_b2);
        icon.setBounds(0,0,iw,ih);
        but_vedio.setCompoundDrawables(null, icon, null, null);
        but_vedio.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
//                Intent intent = new Intent(getActivity(), VideoActivity.class);
//                intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
//                onStartActivity(intent,false,0);
//                UmengModel.sendUmEvent(mContext,"hf_video","");
//                LiveEventBus.get("RunSearch").post(2);
                setShowPermission(2);
            }
        });

        //文档恢复
        TextView but_office = mView.findViewById(R.id.but_office);

        icon = getResources().getDrawable(R.drawable.ic_home_b3);
        icon.setBounds(0,0,iw,ih);
        but_office.setCompoundDrawables(null, icon, null, null);

        but_office.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
//                Intent intent = new Intent(getActivity(), OfficeActivity.class);
//                intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
//                onStartActivity(intent,false,0);
//                UmengModel.sendUmEvent(mContext,"hf_file","");
//                LiveEventBus.get("RunSearch").post(3);
                setShowPermission(3);
            }
        });

        iw = 110;
        ih=  110;
        /**好友恢复找回*/
        TextView but_wxfriends = mView.findViewById(R.id.but_wxfriends);
        icon = getResources().getDrawable(R.drawable.ic_home_b4);
        icon.setBounds(0,0,iw,ih);
        but_wxfriends.setCompoundDrawables(null, icon, null, null);
        but_wxfriends.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                onRecovery(getString(R.string.txt_wxfriends),GetConfig.regong_neirong,"4",0);
            }
        });

        /**聊天记录恢复*/
        TextView but_wxrecord = mView.findViewById(R.id.but_wxrecord);
        icon = getResources().getDrawable(R.drawable.ic_home_b5);
        icon.setBounds(0,0,iw,ih);
        but_wxrecord.setCompoundDrawables(null, icon, null, null);
        but_wxrecord.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                onRecovery(getString(R.string.txt_wxrecord),GetConfig.regong_neirong,"4",1);
            }
        });
        /**备忘录恢复*/
        TextView but_memorial = mView.findViewById(R.id.but_memorial);
        icon = getResources().getDrawable(R.drawable.ic_home_b6);
        icon.setBounds(0,0,iw,ih);
        but_memorial.setCompoundDrawables(null, icon, null, null);
        but_memorial.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                onRecovery(getString(R.string.txt_memorial),GetConfig.regong_neirong,"4",2);
            }
        });

        /**短信恢复*/
        TextView but_sms = mView.findViewById(R.id.but_sms);
        icon = getResources().getDrawable(R.drawable.ic_home_b7);
        icon.setBounds(0,0,iw,ih);
        but_sms.setCompoundDrawables(null, icon, null, null);

        but_sms.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {

                onRecovery(getString(R.string.txt_sms),GetConfig.regong_neirong,"4",3);
            }
        });


        /**微信支付记录恢复*/
        TextView but_wxpay = mView.findViewById(R.id.but_wxpay);
        icon = getResources().getDrawable(R.drawable.ic_home_b8);
        icon.setBounds(0,0,iw,ih);
        but_wxpay.setCompoundDrawables(null, icon, null, null);
        but_wxpay.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                onRecovery(getString(R.string.txt_wxpay),GetConfig.regong_neirong,"4",4);
            }
        });

        /**QQ恢复*/
        TextView but_qq = mView.findViewById(R.id.but_qq);
        icon = getResources().getDrawable(R.drawable.ic_home_b9);
        icon.setBounds(0,0,iw,ih);
        but_qq.setCompoundDrawables(null, icon, null, null);
        but_qq.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                onRecovery(getString(R.string.txt_qq),GetConfig.regong_neirong,"4",5);
            }
        });

        iw = 120;
        ih=  120;
        /**ID加好友*/
        TextView but_wx = mView.findViewById(R.id.but_wx);
        icon = getResources().getDrawable(R.drawable.ic_home_b11);
        icon.setBounds(0,0,iw,ih);
        but_wx.setCompoundDrawables(null, icon, null, null);

        but_wx.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                try {
                    UmengModel.sendUmEvent(mContext,"hf_wxid","");
                    PayStatus status = DbMain.db().findFirst(PayStatus.class);
                    if(status.status_wx ){
                        Intent intent = new Intent(getContext(), WxActivity.class);
                        intent.putExtra("title",getString(R.string.txt_wx));
                        intent.putExtra("content",GetConfig.wxjiahaoyou_neirong);
                        onStartActivity(intent,false,0);
                    }else{
                        Intent intent = new Intent(mContext, WXFriendActivity.class);
                        onStartActivity(intent,false,0);
                    }
                } catch (Exception e) {
                    e.printStackTrace();
                }
            }
        });

        /**苹果系统*/
        TextView but_apple = mView.findViewById(R.id.but_apple);
        icon = getResources().getDrawable(R.drawable.ic_home_b10);
        icon.setBounds(0,0,iw,ih);
        but_apple.setCompoundDrawables(null, icon, null, null);
        but_apple.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                try{
                    UmengModel.sendUmEvent(mContext,"hf_iphone","");
                    PayStatus payStatus = DbMain.db().findFirst(PayStatus.class);
                    if(payStatus.status_pg){
                        Intent intent = new Intent(mContext, WxActivity.class);
                        intent.putExtra("title",getString(R.string.txt_apple));
                        intent.putExtra("content",GetConfig.pingguo_neirong);
                        onStartActivity(intent,false,0);
                    }else{
                        Intent intent = new Intent(mContext, PaidActivity.class);
                        intent.putExtra("id","5");
                        onStartActivity(intent,false,0);
                    }
                }catch (Exception ex){
                    ex.printStackTrace();
                }
            }
        });
        AppCompatImageView img_ad = mView.findViewById(R.id.img_ad);
        Glide.with(mContext).asBitmap().load(GetConfig.index_banner_img).into(img_ad);
        img_ad.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {

            }
        });
        onUserInit();
    }

    void onRecovery(String title,String content,String id,int umid){
        try {
            PayStatus payStatus = DbMain.db().findFirst(PayStatus.class);
            if(payStatus.status_hx){
                Intent intent = new Intent(mContext, WxActivity.class);
                intent.putExtra("title",title);
                intent.putExtra("content",content);
                onStartActivity(intent,false,0);
            }else{
                Intent intent = new Intent(mContext, PaidActivity.class);
                intent.putExtra("id",id);
                onStartActivity(intent,false,0);
            }
            switch (umid){
                case 0:
                    UmengModel.sendUmEvent(mContext,"hf_wxhy","");
                    break;
                case 1:
                    UmengModel.sendUmEvent(mContext,"hf_wxlt","");
                    break;
                case 2:
                    UmengModel.sendUmEvent(mContext,"hf_bwl","");
                    break;
                case 3:
                    UmengModel.sendUmEvent(mContext,"hf_duanxin","");
                    break;
                case 4:
                    UmengModel.sendUmEvent(mContext,"hf_wx_List","");
                    break;
                case 5:
                    UmengModel.sendUmEvent(mContext,"hf_qq","");
                    break;
            }

        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    @Override
    public int getLayoutId() {
        return R.layout.fragment_home;
    }

    @Override
    protected void getDataFromServer() {

    }
}