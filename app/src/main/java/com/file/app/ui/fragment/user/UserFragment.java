package com.file.app.ui.fragment.user;

import android.content.Intent;
import android.text.TextUtils;
import android.view.View;
import android.widget.AdapterView;
import android.widget.ListView;
import android.widget.TextView;

import androidx.appcompat.widget.AppCompatImageView;
import androidx.appcompat.widget.AppCompatTextView;

import com.bumptech.glide.Glide;
import com.bumptech.glide.request.RequestOptions;
import com.file.app.R;
import com.file.app.db.DbMain;
import com.file.app.event.NetEvent;
import com.file.app.model.GetConfig;
import com.file.app.model.PayStatus;
import com.file.app.model.UmengModel;
import com.file.app.model.User;
import com.file.app.tools.Tools;
import com.file.app.ui.activity.ComplaintActivity;
import com.file.app.ui.activity.LogoActivity;
import com.file.app.ui.activity.WebActivity;
import com.file.app.ui.activity.music.MusicActivity;
import com.file.app.ui.activity.problem.ProblemActivity;
import com.file.app.uibase.BaseActivity;
import com.file.app.uibase.BaseFragement;
import com.file.app.widget.DialogTips;

import java.util.ArrayList;

/***
 * 用户页面
 */
public class UserFragment extends BaseFragement {
    String[] title = {"关于我们","常见问题","投诉建议","联系客服","用户协议","隐私条款","分享软件","当前版本"};
    int[] icon = {R.drawable.ic_user_l0,R.drawable.ic_user_l1,R.drawable.ic_user_l7,
            R.drawable.ic_user_l2,R.drawable.ic_user_l3,
            R.drawable.ic_user_l4, R.drawable.ic_user_l6,R.drawable.ic_user_l5,};
    int[] type= {0,0,0,0,0,0,0,1};

    UserAdapter userAdapter;
    @Override
    protected void initView() {
        onSetUser();
        ArrayList<UserItem> list = new ArrayList<>();
        for(int i=0;i<title.length;i++){
            UserItem  item = new UserItem();
            item.icon = icon[i];
            item.text= title[i];
            item.type = type[i];
            list.add(item);
        }
        ListView listView = mView.findViewById(R.id.user_list);
        userAdapter = new UserAdapter(mContext,list);
        listView.setAdapter(userAdapter);
        listView.setOnItemClickListener(new AdapterView.OnItemClickListener() {
            @Override
            public void onItemClick(AdapterView<?> adapterView, View view, int i, long l) {
                switch (i){
                    case 0://关于我们
                        WebActivity.openWebView((BaseActivity) mContext,null, GetConfig.about_me, "关于我们");
                        break;
                    case 1://常见问题
                        Intent intent = new Intent(getActivity(), ProblemActivity.class);
                        intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
                        onStartActivity(intent,false,0);
                        break;
                    case 2://意见反馈
                        Intent intents  = new Intent(getActivity(), ComplaintActivity.class);
                        onStartActivity(intents,false,0);
                        break;
                    case 3://联系客服
                        GetConfig.onGetConfig(getContext(), new NetEvent() {
                            @Override
                            public void onLoad(int state, String msg) {
                                try {
                                    if(GetConfig.customer_service_type==1){
                                        PayStatus payStatus = DbMain.db().findFirst(PayStatus.class);
                                        if(payStatus.status_rm||payStatus.status_hx||payStatus.status_wx||payStatus.status_pg) {
                                            WebActivity.openWebView((BaseActivity) mContext, GetConfig.kefu_link, null, "联系客服");
                                        }else{
                                            new DialogTips(mContext, new DialogTips.onClickCallback() {
                                                @Override
                                                public void onCall(DialogTips dialogTips,int type) {
                                                    switch (type) {
                                                        case DialogTips.TYPE_BTN_LEFT:
                                                            dialogTips.dismiss();
                                                            break;
                                                        case DialogTips.TYPE_BTN_RIGHT:
                                                            dialogTips.dismiss();
                                                            break;
                                                    }
                                                }
                                            },-1,"温馨提示","您还是不会员，请开通会员!",null,"去看看").show();
                                        }
                                    }else if(GetConfig.customer_service_type==2) {
                                        WebActivity.openWebView((BaseActivity) mContext, GetConfig.kefu_link, null, "联系客服");
                                    }
                                }catch (Exception ex){
                                    ex.printStackTrace();
                                }
                            }
                        });

                        break;
                    case 4://用户协议
                        WebActivity.openWebView((BaseActivity) mContext,null,  GetConfig.user_agreement, "用户协议");
                        break;
                    case 5://隐私条款
                        WebActivity.openWebView((BaseActivity) mContext,null,  GetConfig.privacy_policy, "隐私政策");
                        break;
                    case 6://分享软件
                        Tools.onSendText(mContext,GetConfig.software_download_link);
                        UmengModel.sendUmEvent(mContext,"hf_fenxiang","分享软件");
                        break;
                }
            }
        });

        //退出登录
        TextView but_exit = mView.findViewById(R.id.but_exit);
        but_exit.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {

            }
        });
    }

    void onSetUser(){
        try {
            User user = DbMain.db().findFirst(User.class);
            if(user!=null){
                AppCompatImageView user_icon = mView.findViewById(R.id.user_icon);
                RequestOptions options = new RequestOptions()
                        .circleCropTransform();
                if(!TextUtils.isEmpty(user.head_img)) {
                    Glide.with(mContext).asBitmap()
                            .load(user.head_img)
                            .apply(options)
                            .into(user_icon);
                }

                AppCompatTextView user_nickname = mView.findViewById(R.id.user_nickname);
                user_nickname.setText(user.username);
                AppCompatTextView user_id = mView.findViewById(R.id.user_id);
                user_id.setText(user.uid);

                TextView vip_name = mView.findViewById(R.id.vip_name);
                if (!TextUtils.isEmpty(user.vip_name)) {
                    vip_name.setText(user.vip_name);
                }
                TextView vip_date = mView.findViewById(R.id.vip_date);
                if (!TextUtils.isEmpty(user.vip_end_date)) {
                    vip_date.setText(user.vip_end_date);
                }
            }
        }catch (Exception ex){
            ex.printStackTrace();
        }
    }
    @Override
    public int getLayoutId() {
        return R.layout.fragment_user;
    }

    @Override
    protected void getDataFromServer() {
        User.onGetUserInfo(mContext,new NetEvent(){
            @Override
            public void onLoad(int state,String msg) {
                onSetUser();
            }
        });

        GetConfig.onGetConfig(mContext,new NetEvent() {
            @Override
            public void onLoad(int state,String msg) {
                userAdapter.notifyDataSetChanged();
            }
        });
    }
}