package com.file.app.ui.activity.office.adapter;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.BaseAdapter;
import android.widget.ImageView;
import android.widget.TextView;

import com.file.app.R;
import com.file.app.ui.activity.office.item.OfficeItem;
import com.file.app.ui.activity.paid.item.PayItem;

import java.util.ArrayList;

public class OfficeAdapter extends BaseAdapter {
    ArrayList<OfficeItem> list = new ArrayList<>();
    Context context;
    LayoutInflater mInflater;

    public OfficeAdapter(Context context){
        this.context = context;
        mInflater= LayoutInflater.from(context);
    }

    public void setList(ArrayList<OfficeItem> list){
        this.list = list;
        notifyDataSetChanged();
    }
    public void setItem(OfficeItem item){
        list.add(item);
        notifyDataSetChanged();
    }

    public void clearList(){
        list.clear();
        notifyDataSetChanged();
    }

    @Override
    public boolean hasStableIds() {
        return true;
    }

    public void delete(Object object){
        list.remove(object);
    }



    @Override
    public int getCount() {
        if(list==null){
            return 0;
        }
        return list.size();
    }

    @Override
    public OfficeItem getItem(int i) {
        return list.get(i);
    }

    @Override
    public long getItemId(int i) {
        return i;
    }

    @Override
    public View getView(int i, View view, ViewGroup viewGroup) {
        {
            ViewHolder holder=null;
            if(holder==null){
                holder=new ViewHolder();
                view=mInflater.inflate(R.layout.item_office, null);
                holder.txt_name=view.findViewById(R.id.txt_name);
                holder.txt_time=view.findViewById(R.id.txt_time);
                view.setTag(holder);
            }else{
                holder=(ViewHolder)view.getTag();
            }
            OfficeItem item = getItem(i);
            holder.txt_name.setText(item.getName());
            holder.txt_time.setText(item.getTime());
            return view;
        }
    }

    class ViewHolder{
        public TextView txt_name;
        public TextView txt_time;
    }
}
