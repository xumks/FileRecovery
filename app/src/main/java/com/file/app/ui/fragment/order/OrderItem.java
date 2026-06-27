package com.file.app.ui.fragment.order;

import java.io.Serializable;

public class OrderItem implements Serializable {
    /**订单ID*/
    int id;
    /**订单号*/
    String order_code;
    /**支付时间 status=1时 才有支付时间*/
    String pay_date;
    /**订单价格*/
    String order_money;
    /**订单状态  0-待支付  1-已支付*/
    int status;
    /**会员期限*/
    String member_time;
    /**服务项目*/
    String member_name;
    /**会员权益 */
    String member_desc;

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public String getOrder_code() {
        return order_code;
    }

    public void setOrder_code(String order_code) {
        this.order_code = order_code;
    }

    public String getPay_date() {
        return pay_date;
    }

    public void setPay_date(String pay_date) {
        this.pay_date = pay_date;
    }

    public String getOrder_money() {
        return order_money;
    }

    public void setOrder_money(String order_money) {
        this.order_money = order_money;
    }

    public int getStatus() {
        return status;
    }

    public void setStatus(int status) {
        this.status = status;
    }

    public String getMember_time() {
        return member_time;
    }

    public void setMember_time(String member_time) {
        this.member_time = member_time;
    }

    public String getMember_name() {
        return member_name;
    }

    public void setMember_name(String member_name) {
        this.member_name = member_name;
    }

    public String getMember_desc() {
        return member_desc;
    }

    public void setMember_desc(String member_desc) {
        this.member_desc = member_desc;
    }


}
