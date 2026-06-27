package com.file.app.ui.activity;

import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.AppCompatImageView;
import androidx.appcompat.widget.AppCompatTextView;

import android.content.Intent;
import android.os.Bundle;
import android.util.Log;
import android.view.View;
import android.widget.TextView;

import com.file.app.R;
import com.file.app.db.DbMain;
import com.file.app.event.PaidEvent;
import com.file.app.model.PayStatus;
import com.file.app.model.User;
import com.file.app.ui.activity.music.RecoverMusicActivity;
import com.file.app.ui.activity.office.RecoverOfficeActivity;
import com.file.app.ui.activity.paid.PaidActivity;
import com.file.app.ui.activity.picture.RecoverPictureActivity;
import com.file.app.ui.activity.video.RecoverVideoActivity;
import com.file.app.ui.activity.video.VideoActivity;
import com.file.app.uibase.BaseActivity;
import com.jeremyliao.liveeventbus.LiveEventBus;

import org.xutils.ex.DbException;

/***
 * 锁定页面
 */
public class LockActivity extends BaseActivity {

    int viewid = -1;
    @Override
    public void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_lock);
        onInit();
    }
//    @Subscribe(threadMode = ThreadMode.MAIN)
    public void onPayResult(PaidEvent e) {
        try {
//            User user = DbMain.db().findFirst(User.class);
            PayStatus payStatus = DbMain.db().findFirst(PayStatus.class);
            if(payStatus.status_rm||payStatus.status_hx) {
                Class sclass = null;
                switch (viewid){
                    case 0:
                        sclass = RecoverPictureActivity.class;
                        break;
                    case 1:
                        sclass = RecoverMusicActivity.class;
                        break;
                    case 2:
                        sclass = RecoverVideoActivity.class;
                        break;
                    case 3:
                        sclass = RecoverOfficeActivity.class;
                        break;
                }
                Intent intent = new Intent(LockActivity.this, sclass);
                startActivity(intent,false);
            }
        } catch (DbException ex) {
            ex.printStackTrace();
        }

    }

    void onInit(){
        AppCompatTextView txt_title = findViewById(R.id.txt_title);
        txt_title.setText("会员解锁");
        AppCompatImageView but_left = findViewById(R.id.but_left);
        but_left.setVisibility(View.VISIBLE);
        but_left.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                onKeyBack();
            }
        });
        TextView but_paid = findViewById(R.id.but_paid);
        but_paid.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                Intent intent = new Intent(LockActivity.this, PaidActivity.class);
                intent.putExtra("id","2,3,1");
                startActivity(intent,true);
            }
        });
        viewid = getIntent().getIntExtra("viewid",-1);
        LiveEventBus.get("Paid").observe(this, o -> {
            PaidEvent paidEvent = (PaidEvent)o;
            onPayResult(paidEvent);
        });
    }
    @Override
    protected void onKeyBack() {
        onFinishActivity();
    }
}