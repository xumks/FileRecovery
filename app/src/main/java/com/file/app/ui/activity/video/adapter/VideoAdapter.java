package com.file.app.ui.activity.video.adapter;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.BaseAdapter;
import android.widget.ImageView;

import com.bumptech.glide.Glide;
import com.bumptech.glide.request.RequestOptions;
import com.file.app.R;
import com.file.app.ui.activity.paid.item.PayItem;
import com.file.app.ui.activity.video.item.VideoItem;

import java.util.ArrayList;

public class VideoAdapter extends BaseAdapter {
    ArrayList<VideoItem> list = new ArrayList<>();
    Context context;
    LayoutInflater mInflater;

    public VideoAdapter(Context context){
        this.context = context;
        mInflater= LayoutInflater.from(context);
    }

    public void setList(ArrayList<VideoItem> list){
        this.list = list;
        notifyDataSetChanged();
    }

    public void clearList(){
        list.clear();
        notifyDataSetChanged();
    }

    public void setItem(VideoItem item){
        list.add(item);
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
    public VideoItem getItem(int i) {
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
            view=mInflater.inflate(R.layout.item_video, null);
            holder.img_icon=view.findViewById(R.id.img_icon);
            holder.img_check=view.findViewById(R.id.img_check);
            view.setTag(holder);
        }else{
            holder=(ViewHolder)view.getTag();
        }
        VideoItem item = getItem(i);
        Glide.with(context).setDefaultRequestOptions(new RequestOptions().frame(0).centerCrop()).
                load(item.getPath()).into(holder.img_icon);
        return view;
    }

    class ViewHolder{
        public ImageView img_icon;
        public ImageView img_check;
    }
}
