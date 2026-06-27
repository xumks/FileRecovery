package com.file.app.ui.activity;

import android.os.Bundle;
import android.util.Log;
import android.view.MenuItem;
import android.view.View;
import android.widget.Toast;

import com.file.app.R;
import com.file.app.config.Configs;
import com.file.app.event.NetEvent;
import com.file.app.model.User;
import com.file.app.ui.fragment.help.HelpFragment;
import com.file.app.ui.fragment.home.HomeFragment;
import com.file.app.ui.fragment.order.OrderFragment;
import com.file.app.ui.fragment.user.UserFragment;
import com.file.app.uibase.BaseActivity;
import com.file.app.uibase.BaseFragement;
import com.file.app.widget.NoSlidingViewPaper;
import com.google.android.material.bottomnavigation.BottomNavigationView;

import androidx.annotation.NonNull;
import androidx.fragment.app.Fragment;
import androidx.fragment.app.FragmentPagerAdapter;
import com.google.android.material.navigation.NavigationBarView;


import java.util.ArrayList;

/***
 * 主页
 */
public class MainActivity extends BaseActivity {
    NoSlidingViewPaper mViewPager = null;
    long lastTime = -1;
    @Override
    public void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);
        onInitView();

    }

    @Override
    protected void onKeyBack() {
        if ((System.currentTimeMillis() - lastTime) > 2000) {
            lastTime = System.currentTimeMillis();
            onToast( "再点一次退出当前应用！");
        } else {
            finish();
        }
    }

    void onInitView(){
        mViewPager = findViewById(R.id.view_pager);
        final ArrayList<BaseFragement> fgLists = new ArrayList<>(4);
        fgLists.add(new HomeFragment());
        fgLists.add(new HelpFragment());
        fgLists.add(new OrderFragment());
        fgLists.add(new UserFragment());

        FragmentPagerAdapter mAdapter  = new FragmentPagerAdapter(getSupportFragmentManager(), FragmentPagerAdapter.BEHAVIOR_SET_USER_VISIBLE_HINT) {
            @NonNull
            @Override
            public Fragment getItem(int position) {
                return fgLists.get(position);
            }
            @Override
            public int getCount() {
                return fgLists.size();
            }
        };
        mViewPager.setAdapter(mAdapter);
        mViewPager.setOffscreenPageLimit(4);

        BottomNavigationView navigation = findViewById(R.id.nav_view);
        navigation.setOnItemSelectedListener(new NavigationBarView.OnItemSelectedListener() {
            @Override
            public boolean onNavigationItemSelected(@NonNull MenuItem item) {

                switch (item.getItemId()) {
                    case R.id.navigation_home:
                        mViewPager.setCurrentItem(0,false);
                        return true;
                    case R.id.navigation_help:
                        mViewPager.setCurrentItem(1,false);
                        return true;
                    case R.id.navigation_order:
                        mViewPager.setCurrentItem(2,false);
                        return true;
                    case R.id.navigation_user:
                        mViewPager.setCurrentItem(3,false);
                        return true;
                }
                return false;
            }
        });
        User.onGetUserInfo(MainActivity.this,new NetEvent() {
            @Override
            public void onLoad(int state,String msg) {

            }
        });

    }




}