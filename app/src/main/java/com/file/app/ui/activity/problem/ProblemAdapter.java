package com.file.app.ui.activity.problem;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.BaseAdapter;
import android.widget.ImageView;
import android.widget.TextView;

import com.file.app.R;

import java.util.ArrayList;

public class ProblemAdapter extends BaseAdapter {
    Context context;
    LayoutInflater mInflater;
    ArrayList<ProblemItem> list =new ArrayList<>();

    public ProblemAdapter(Context context){
        this.context = context;
        mInflater=LayoutInflater.from(context);
    }
    public void setList(ArrayList<ProblemItem> list){
        this.list = list;
        notifyDataSetChanged();
    }

    public void setItem(ProblemItem item){
        list.add(item);
    }

    @Override
    public int getCount() {
        if(list==null){
            return 0;
        }
        return list.size();
    }

    @Override
    public ProblemItem getItem(int i) {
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
            view=mInflater.inflate(R.layout.item_problem, null);
            holder.title=view.findViewById(R.id.txt_title);
            holder.time = view.findViewById(R.id.txt_time);
            holder.content = view.findViewById(R.id.txt_content);
            view.setTag(holder);
        }else{
            holder=(ViewHolder)view.getTag();
        }
        ProblemItem problemItem = getItem(i);
        holder.title.setText(problemItem.getTitle());
        holder.content.setText(problemItem.getContent());
        holder.time.setText(problemItem.getCreate_date());
        return view;
    }

    class ViewHolder{
//        public ImageView icon;
        public TextView title;
        public TextView content;
        public TextView time;
    }
}
