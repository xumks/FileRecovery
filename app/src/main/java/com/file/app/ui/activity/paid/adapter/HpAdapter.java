package com.file.app.ui.activity.paid.adapter;

import android.content.Context;
import android.graphics.Paint;
import android.text.TextUtils;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.BaseAdapter;
import android.widget.ImageView;
import android.widget.TextView;

import com.file.app.R;
import com.file.app.ui.activity.paid.item.HpItem;
import com.file.app.ui.activity.paid.item.PayItem;

import java.util.ArrayList;

public class HpAdapter extends BaseAdapter {
    Context context;
    LayoutInflater mInflater;
    ArrayList<HpItem> list =new ArrayList<>();
    public HpAdapter(Context context){
        this.context = context;
        mInflater=LayoutInflater.from(context);
    }

    public void setList( ArrayList<HpItem> list){
        this.list.clear();
        this.list.addAll(list);
        notifyDataSetChanged();
    }

    public void setItem(HpItem item){
        list.add(item);
    }


    @Override
    public int getCount() {
        return  list.size();
    }

    @Override
    public HpItem getItem(int i) {
        return list.get(i);
    }

    @Override
    public long getItemId(int i) {
        return i;
    }

    @Override
    public View getView(int i, View view, ViewGroup viewGroup) {
        ViewHolder holder=null;
        if(holder==null){
            holder=new ViewHolder();
            view=mInflater.inflate(R.layout.item_hp, null);
            holder.hp_head=view.findViewById(R.id.hp_head);
            holder.hp_name=view.findViewById(R.id.hp_name);
            holder.hp_content = view.findViewById(R.id.hp_content);
            holder.hp_img = view.findViewById(R.id.hp_img);
            view.setTag(holder);
        }else{
            holder=(ViewHolder)view.getTag();
        }
        HpItem item = getItem(i);
        holder.hp_head.setImageResource(item.icon);
        holder.hp_name.setText(item.name);
        holder.hp_content.setText(item.content);
        if(item.image!=-1) {
            holder.hp_img.setImageResource(item.image);
        }
//        holder.txt_oldmoney.setText(item.getOriginal_price());
//        holder.txt_time.setText(item.getMember_deadline());
//        holder.txt_type.setText(item.getMember_name());
//        holder.txt_info.setText(item.getMember_desc());
        return view;
    }


    class ViewHolder{
        public ImageView hp_head;
        public TextView hp_name;
        public TextView hp_content;
        public ImageView hp_img;
    }
}
