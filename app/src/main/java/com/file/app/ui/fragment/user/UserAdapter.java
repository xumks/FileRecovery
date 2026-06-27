package com.file.app.ui.fragment.user;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.BaseAdapter;
import android.widget.ImageView;
import android.widget.TextView;

import com.file.app.R;
import com.file.app.model.GetConfig;

import java.util.ArrayList;

public class UserAdapter extends BaseAdapter {
    Context context;
    LayoutInflater mInflater;
    ArrayList<UserItem> list;

    public UserAdapter(Context context,ArrayList<UserItem> list){
        this.context = context;
        this.list = list;
        mInflater=LayoutInflater.from(context);
    }
    @Override
    public int getCount() {
        return list.size();
    }

    @Override
    public UserItem getItem(int i) {
        return list.get(i);
    }

    @Override
    public long getItemId(int i) {
        return 0;
    }

    @Override
    public View getView(int i, View view, ViewGroup viewGroup) {
        ViewHolder holder=null;
        if(holder==null){
            holder=new ViewHolder();
            view=mInflater.inflate(R.layout.item_user, null);
            holder.icon=view.findViewById(R.id.icon);
            holder.text=view.findViewById(R.id.text);
            holder.butnext = view.findViewById(R.id.but_next);
            view.setTag(holder);
        }else{
            holder=(ViewHolder)view.getTag();
        }
        UserItem userItem = getItem(i);
        holder.icon.setImageResource(userItem.icon);
        holder.text.setText(userItem.text);
        if(userItem.type==1){
            holder.butnext.setText(GetConfig.version);
            holder.butnext.setCompoundDrawables(null, null, null, null);
        }
        return view;
    }

    class ViewHolder{
        public ImageView icon;
        public TextView text;
        public TextView butnext;
    }
}
