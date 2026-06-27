package com.file.app.ui.activity.problem;

/***
 * 帮助列表项
 */
public class ProblemItem {
    /**id*/
    int id;
    /**标题*/
    String title;
    /**图标地址*/
    String title_img;
    /**创建时间*/
    String create_date;
    /**列表项详情*/
    String content;


    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public String getTitle_img() {
        return title_img;
    }

    public void setTitle_img(String title_img) {
        this.title_img = title_img;
    }

    public String getCreate_date() {
        return create_date;
    }

    public void setCreate_date(String create_date) {
        this.create_date = create_date;
    }


    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public String getContent() {
        return content;
    }

    public void setContent(String content) {
        this.content = content;
    }


}
