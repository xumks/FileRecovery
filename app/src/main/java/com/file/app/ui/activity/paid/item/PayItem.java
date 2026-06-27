package com.file.app.ui.activity.paid.item;

import java.io.Serializable;

public class PayItem implements Serializable {
    /**会员ID*/
    int member_id;
    /**打折价格*/
    String present_price;
    /**原价*/
    String original_price;
    /**套餐类型：*/
    String member_name;
    /**会员时长：永久，季度，单日*/
    String member_deadline;
    /**用户是否推荐*/
    String recommended_desc;
    /**功能描述*/
    String member_desc;

    public int getMember_id() {
        return member_id;
    }

    public void setMember_id(int member_id) {
        this.member_id = member_id;
    }


    public String getMember_desc() {
        return member_desc;
    }

    public void setMember_desc(String member_desc) {
        this.member_desc = member_desc;
    }

    public String getPresent_price() {
        return present_price;
    }

    public void setPresent_price(String present_price) {
        this.present_price = present_price;
    }

    public String getOriginal_price() {
        return original_price;
    }

    public void setOriginal_price(String original_price) {
        this.original_price = original_price;
    }

    public String getMember_deadline() {
        return member_deadline;
    }

    public void setMember_deadline(String member_deadline) {
        this.member_deadline = member_deadline;
    }

    public String getMember_name() {
        return member_name;
    }

    public void setMember_name(String member_name) {
        this.member_name = member_name;
    }

    public String getRecommended_desc() {
        return recommended_desc;
    }

    public void setRecommended_desc(String recommended_desc) {
        this.recommended_desc = recommended_desc;
    }


}
