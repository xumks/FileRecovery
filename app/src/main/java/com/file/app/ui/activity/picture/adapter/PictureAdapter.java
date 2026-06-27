package com.file.app.ui.activity.picture.adapter;

import android.content.Context;
import android.graphics.Paint;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.BaseAdapter;
import android.widget.ImageView;
import android.widget.TextView;

import com.bumptech.glide.Glide;
import com.bumptech.glide.load.engine.DiskCacheStrategy;
import com.bumptech.glide.request.RequestOptions;
import com.file.app.R;
import com.file.app.ui.activity.paid.adapter.PayAdapter;
import com.file.app.ui.activity.paid.item.PayItem;
import com.file.app.ui.activity.picture.item.PictureItem;

import java.util.ArrayList;

public class PictureAdapter extends BaseAdapter {
    ArrayList<PictureItem> list = new ArrayList<>();
    Context context;
    LayoutInflater mInflater;

    public PictureAdapter(Context context){
        this.context = context;
        mInflater= LayoutInflater.from(context);
    }

    public void setList(ArrayList<PictureItem> list){
        this.list = list;
        notifyDataSetChanged();
    }

    public void clearList(){
        list.clear();
        notifyDataSetChanged();
    }
    public void setItem(PictureItem item){
        list.add(item);
        if(list.size()<32) {
            notifyDataSetChanged();
        }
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

//    @Override
//    public int getItemViewType(int position) {
//       return 1;
//    }
//    @Override
//    public int getViewTypeCount() {
//        return 1;
//    }

    @Override
    public PictureItem getItem(int i) {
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
            view=mInflater.inflate(R.layout.item_picture, null);
            holder.img_icon=view.findViewById(R.id.img_icon);
            holder.img_check=view.findViewById(R.id.img_check);
            view.setTag(holder);
        }else{
            holder=(ViewHolder)view.getTag();
        }
        PictureItem item = getItem(i);
//            Glide.with(context).asDrawable().diskCacheStrategy(DiskCacheStrategy.ALL).centerCrop().load(item.getPath())
//                    .into(holder.img_icon);
        Glide.with(context).asDrawable().skipMemoryCache(true).diskCacheStrategy(DiskCacheStrategy.ALL).centerCrop().override(200,200).load(item.getPath()).into(holder.img_icon);
        return view;
    }

    class ViewHolder{
        public ImageView img_icon;
        public ImageView img_check;
    }
}
