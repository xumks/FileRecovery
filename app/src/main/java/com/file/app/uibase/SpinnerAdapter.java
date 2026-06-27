package com.file.app.uibase;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.BaseAdapter;
import android.widget.TextView;

import com.file.app.R;
import com.file.app.ui.activity.paid.adapter.HpAdapter;
import com.file.app.ui.activity.paid.item.HpItem;

import java.util.ArrayList;

public class SpinnerAdapter extends BaseAdapter {
    Context context;
    LayoutInflater mInflater;
//    ArrayList<SpinnerItem> list = new ArrayList<>();

    CharSequence[] contents =null;
    public SpinnerAdapter(Context context){
        this.context = context;
        mInflater=LayoutInflater.from(context);
    }
    public void setContents( CharSequence[] contents){
        this.contents=contents;
    }
//    public void setItem(SpinnerItem item){
//        list.add(item);
//    }

    @Override
    public int getCount() {
        return contents.length;
    }

    @Override
    public Object getItem(int i) {
        return contents[i];
    }

    @Override
    public long getItemId(int i) {
        return 0;
    }

    @Override
    public View getView(int i, View view, ViewGroup viewGroup) {
        {
            ViewHolder holder=null;
            if(holder==null){
                holder=new ViewHolder();
                view=mInflater.inflate(R.layout.item_spinner, null);
                holder.txt_type=view.findViewById(R.id.txt_type);
//                holder.txt_count=view.findViewById(R.id.txt_count);
                view.setTag(holder);
            }else{
                holder=(ViewHolder)view.getTag();
            }
//            SpinnerItem item = getItem(i);
            holder.txt_type.setText(contents[i]);
//            holder.txt_count.setText(String.format("（ %d ）",item.count));
            return view;
        }
    }

    class ViewHolder {
        TextView txt_type;
//        TextView txt_count;
    }
}
