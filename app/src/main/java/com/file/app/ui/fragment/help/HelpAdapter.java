package com.file.app.ui.fragment.help;

import android.content.Context;
import android.text.TextUtils;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.BaseAdapter;
import android.widget.ImageView;
import android.widget.TextView;

import com.bumptech.glide.Glide;
import com.file.app.R;
import com.file.app.model.GetConfig;
import com.file.app.ui.fragment.user.UserItem;

import java.util.ArrayList;

public class HelpAdapter extends BaseAdapter {
    Context context;
    LayoutInflater mInflater;
    ArrayList<HelpItem> list =new ArrayList<>();

    public HelpAdapter(Context context){
        this.context = context;
        mInflater=LayoutInflater.from(context);
    }
    public void setList(ArrayList<HelpItem> list){
        this.list = list;
        notifyDataSetChanged();
    }

    public void setItem(HelpItem item){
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
    public HelpItem getItem(int i) {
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
            view=mInflater.inflate(R.layout.item_help, null);
            holder.icon=view.findViewById(R.id.img_icon);
            holder.title=view.findViewById(R.id.txt_title);
            holder.time = view.findViewById(R.id.txt_time);
            view.setTag(holder);
        }else{
            holder=(ViewHolder)view.getTag();
        }
        HelpItem helpItem = getItem(i);
        holder.title.setText(helpItem.getTitle());
        holder.time.setText(helpItem.getCreate_date());
        if(!TextUtils.isEmpty(helpItem.getTitle_img())){
            holder.icon.setVisibility(View.VISIBLE);
            Glide.with(context).asDrawable().load(helpItem.getTitle_img()).into(holder.icon);

        }

        return view;
    }

    class ViewHolder{
        public ImageView icon;
        public TextView title;
        public TextView time;
    }
}
