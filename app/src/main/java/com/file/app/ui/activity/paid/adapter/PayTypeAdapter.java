package com.file.app.ui.activity.paid.adapter;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.BaseAdapter;
import android.widget.ImageView;
import android.widget.TextView;

import com.file.app.R;
import com.file.app.ui.activity.paid.item.PayTypeItem;

import java.util.ArrayList;

public class PayTypeAdapter extends BaseAdapter {
    Context context;
    LayoutInflater mInflater;
    ArrayList<PayTypeItem> list =new ArrayList<>();
    public PayTypeAdapter(Context context){
        this.context = context;
        mInflater=LayoutInflater.from(context);
    }

    public void setList( ArrayList<PayTypeItem> list){
        this.list.clear();
        this.list.addAll(list);
        notifyDataSetChanged();
    }

    @Override
    public int getCount() {
        return  list.size();
    }

    @Override
    public PayTypeItem getItem(int i) {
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
            view=mInflater.inflate(R.layout.item_paytype, null);
            holder.txt_type=view.findViewById(R.id.txt_type);
            holder.img_icon=view.findViewById(R.id.img_icon);
            view.setTag(holder);
        }else{
            holder=(ViewHolder)view.getTag();
        }
        PayTypeItem item = getItem(i);
        holder.img_icon.setImageResource(item.payicon);
        holder.txt_type.setText(item.payname);

        return view;
    }


    class ViewHolder{
        public TextView txt_type;
        public ImageView img_icon;
    }
}
