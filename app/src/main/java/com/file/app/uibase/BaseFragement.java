package com.file.app.uibase;

import android.app.ProgressDialog;
import android.content.Context;
import android.content.Intent;
import android.os.Bundle;
import android.os.Handler;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Toast;

import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;

import com.file.app.R;

public abstract class BaseFragement extends Fragment  {
    protected View mView;
    protected boolean isViewInitiated; //当前页面是否初始化
    protected boolean isVisibleToUser; //当前页面是否显示
    protected boolean isDataRequested; //是否已经请求了数据
    protected Context mContext;
    private ProgressDialog mProgressDialog;   // 加载进度对话框
    @Nullable
    @Override
    public View onCreateView(LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
//        AutoSize.autoConvertDensity(getActivity(), 360, true);
        mContext = getContext();
        mView = inflater.inflate(getLayoutId(), null);
        isViewInitiated = true;
        initView();
        prepareGetData();
        return mView;
    }

    /*初始化页面布局和数据*/
    protected abstract void initView();

    /*布局*/
    public abstract int getLayoutId();

    /*服务器获取数据*/
    protected abstract void getDataFromServer();

    /**
     * 当前页面是否展示
     *
     * @param isVisibleToUser 显示为true， 不显示为false
     */
    @Override
    public void setUserVisibleHint(boolean isVisibleToUser) {
        super.setUserVisibleHint(isVisibleToUser);
        this.isVisibleToUser = isVisibleToUser;
        prepareGetData();
    }

    /**
     * 如果只想第一次进入该页面请求数据，return prepareGetData(false)
     * 如果想每次进入该页面就请求数据，return prepareGetData(true)
     */
    private boolean prepareGetData() {
        return prepareGetData(true);
    }

    /**
     * 判断是否从服务器器获取数据
     *
     * @param isforceUpdate 强制更新的标记
     */
    protected boolean prepareGetData(boolean isforceUpdate) {
        if (isVisibleToUser && isViewInitiated && (!isDataRequested || isforceUpdate)) {
            /*从服务器获取数据*/
            getDataFromServer();
            isDataRequested = true;
            return true;
        }
        return false;
    }

    public void onStartActivity(Intent intent, boolean isfinish, long time){
        BaseActivity activity =(BaseActivity) getActivity();
        activity.startActivity(intent,isfinish);
    }

    public void onToast(String msg){
        Toast.makeText(getContext(), msg, Toast.LENGTH_LONG).show();
    }

    /**显示加载*/
    public void showProgressDialog() {
        if (mProgressDialog == null) {
            mProgressDialog = new ProgressDialog(mContext, R.style.Theme_ProgressDialogStyle);
            mProgressDialog.setCanceledOnTouchOutside(false);
            mProgressDialog.setCancelable(true);
        }
        if (mProgressDialog.isShowing()) {
            mProgressDialog.dismiss();
        }
        mProgressDialog.setMessage("加载中...");
        mProgressDialog.show();
    }

    public void hideProgressDialog(int time) {
        new Handler().postDelayed(new Runnable() {
            @Override
            public void run() {
                if (mProgressDialog != null) {
                    mProgressDialog.dismiss();
                }
            }
        },time);
    }

//    @Override
//    public boolean isBaseOnWidth() {
//        return true;
//    }
//
//    @Override
//    public float getSizeInDp() {
//        return 360;
//    }
}
