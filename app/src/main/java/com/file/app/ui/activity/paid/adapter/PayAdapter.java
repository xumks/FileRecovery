package com.file.app.ui.activity.paid.adapter;

import android.content.Context;
import android.graphics.Paint;
import android.text.TextUtils;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.BaseAdapter;
import android.widget.GridLayout;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;

import com.file.app.R;
import com.file.app.ui.activity.paid.item.PayItem;

import java.util.ArrayList;

public class PayAdapter extends BaseAdapter {
    Context context;
    LayoutInflater mInflater;
    ArrayList<PayItem> list =new ArrayList<>();
    public PayAdapter(Context context){
        this.context = context;
        mInflater=LayoutInflater.from(context);
    }

    public void setList( ArrayList<PayItem> list){
        this.list = list;
        notifyDataSetChanged();
    }

    public void setItem(PayItem item){
        list.add(item);
    }


    @Override
    public int getCount() {
        if(list == null)
            return 0;
        return  list.size();
    }

    @Override
    public PayItem getItem(int i) {
        return list.get(i);
    }
    int selectedIndex = -1;

    @Override
    public long getItemId(int i) {
        return i;
    }

    @Override
    public View getView(int i, View view, ViewGroup viewGroup) {
        ViewHolder holder=null;
        if(holder==null){
            holder=new ViewHolder();
            view=mInflater.inflate(R.layout.item_pays, null);
            holder.txt_money=view.findViewById(R.id.txt_money);
            holder.txt_oldmoney=view.findViewById(R.id.txt_oldmoney);
            holder.txt_oldmoney.getPaint().setFlags(Paint.STRIKE_THRU_TEXT_FLAG);
            holder.txt_time = view.findViewById(R.id.txt_time);
            holder.txt_type=view.findViewById(R.id.txt_type);
            holder.txt_user=view.findViewById(R.id.txt_user);
            holder.txt_info = view.findViewById(R.id.txt_info);
            holder.img_choice = view.findViewById(R.id.img_choice);
            holder.grid_main = view.findViewById(R.id.grid_main);
            view.setTag(holder);
        }else{
            holder=(ViewHolder)view.getTag();
        }
        PayItem item = getItem(i);
        holder.txt_money.setText(item.getPresent_price());
        holder.txt_oldmoney.setText(item.getOriginal_price());
        holder.txt_time.setText(item.getMember_deadline());
        holder.txt_type.setText(item.getMember_name());
        holder.txt_info.setText(item.getMember_desc());
        if(!TextUtils.isEmpty(item.getRecommended_desc())) {
            holder.txt_user.setText(item.getRecommended_desc());
            holder.txt_user.setVisibility(View.VISIBLE);
        }else{
            holder.txt_user.setVisibility(View.GONE);
        }
        if(item.getMember_id()<4){
            holder.grid_main.setVisibility(View.GONE);
        }else{
            holder.grid_main.setVisibility(View.VISIBLE);
        }
        return view;
    }


    class ViewHolder{
        public TextView txt_money;
        public TextView txt_oldmoney;
        public TextView txt_time;
        public TextView txt_type;
        public TextView txt_user;
        public TextView txt_info;
        public ImageView img_choice;
        public LinearLayout grid_main;
    }
}
