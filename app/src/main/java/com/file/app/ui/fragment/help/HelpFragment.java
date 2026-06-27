package com.file.app.ui.fragment.help;

import android.content.Intent;
import android.view.View;
import android.widget.AdapterView;
import android.widget.ImageView;
import android.widget.ListView;

import androidx.appcompat.widget.AppCompatTextView;

import com.file.app.R;
import com.file.app.event.NetEvent;
import com.file.app.model.GetConfig;
import com.file.app.model.HelpList;
import com.file.app.tools.Tools;
import com.file.app.ui.activity.HelpActivity;
import com.file.app.ui.activity.WebActivity;
import com.file.app.uibase.BaseActivity;
import com.file.app.uibase.BaseFragement;

import java.util.ArrayList;

/***
 * 帮助页面
 */
public class HelpFragment extends BaseFragement {

    HelpAdapter helpAdapter;
    ListView helplist =null;
    ImageView no_list;
    @Override
    protected void initView() {
        AppCompatTextView txt_title = mView.findViewById(R.id.txt_title);
        txt_title.setText("案例");

        no_list = mView.findViewById(R.id.no_list);
        helplist =mView.findViewById(R.id.help_list);
        helpAdapter = new HelpAdapter(mContext);
        helplist.setAdapter(helpAdapter);
        setList();
        helplist.setOnItemClickListener(new AdapterView.OnItemClickListener() {
            @Override
            public void onItemClick(AdapterView<?> adapterView, View view, int i, long l) {
                HelpItem item = (HelpItem) adapterView.getItemAtPosition(i);
                WebActivity.openWebView((BaseActivity) mContext,null,  item.getContent(), item.getTitle());
            }
        });
        HelpList.onGetConfig(mContext,helpAdapter, new NetEvent() {
            @Override
            public void onLoad(int state,String msg) {
                setList();
            }
        });
//        prepareGetData(true);
    }

    @Override
    public int getLayoutId() {
        return R.layout.fragment_help;
    }

    @Override
    protected void getDataFromServer() {
//        showProgressDialog();

//        hideProgressDialog(500);
    }


    void setList(){
        int size = helpAdapter.getCount();
        if(size<=0){
            helplist.setVisibility(View.GONE);
            no_list.setVisibility(View.VISIBLE);
        }else{
            no_list.setVisibility(View.GONE);
            helplist.setVisibility(View.VISIBLE);
        }
    }
}
