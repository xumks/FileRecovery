package com.file.app.ui.activity.music.item;

import org.xutils.db.annotation.Column;
import org.xutils.db.annotation.Table;

import java.util.UUID;

@Table(name = "music")
public class MusicItem {
    @Column(name="id")
    int id;
    @Column(name="path",isId = true)
    String path;
    @Column(name="time")
    String time;
    @Column(name="name")
    String name;

    /**10kb以下，10kb-3m，3m以上*/
    @Column(name="sizetype")
    int sizetype;

    /**7天内。7-30天，30天以上*/
    @Column(name="datetype")
    int datetype;

    /**全部，手机相册，缓存，微信，qq，其他*/
    @Column(name="pathtype")
    int pathtype;

    public int getSizetype() {
        return sizetype;
    }

    public void setSizetype(int sizetype) {
        this.sizetype = sizetype;
    }

    public int getDatetype() {
        return datetype;
    }

    public void setDatetype(int datetype) {
        this.datetype = datetype;
    }

    public int getPathtype() {
        return pathtype;
    }

    public void setPathtype(int pathtype) {
        this.pathtype = pathtype;
    }

    public int getId() {
        return id;
    }
    public void setId(int id) {
        this.id = id;
    }
    public String getName() {
        return name;
    }
    public void setName(String name) {
        this.name = name;
    }
    public String getPath() {
        return path;
    }
    public void setPath(String path) {
        this.path = path;
    }
    public String getTime() {
        return time;
    }
    public void setTime(String time) {
        this.time = time;
    }

}
