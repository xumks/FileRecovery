package com.file.app.model;

/***
 * 文件
 */
public class FileItem {
    /**唯一编号*/
    public int id;
    /**文件类型 0:图片；1:音乐；2:视频；3：文本*/
    public int filetype;
    /**文件缩略图*/
    public int fileimg;
    /**文件路径*/
    public String fileurl;
    /**文件名称*/
    public String filename;
    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public int getFiletype() {
        return filetype;
    }

    public void setFiletype(int filetype) {
        this.filetype = filetype;
    }

    public int getFileimg() {
        return fileimg;
    }

    public void setFileimg(int fileimg) {
        this.fileimg = fileimg;
    }

    public String getFileurl() {
        return fileurl;
    }

    public void setFileurl(String fileurl) {
        this.fileurl = fileurl;
    }

    public String getFilename() {
        return filename;
    }

    public void setFilename(String filename) {
        this.filename = filename;
    }

}
