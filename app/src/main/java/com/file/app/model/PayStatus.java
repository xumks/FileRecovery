package com.file.app.model;

import org.xutils.db.annotation.Column;
import org.xutils.db.annotation.Table;

@Table(name = "PayStatus")
public class PayStatus {
    @Column(name="id",isId=true)
    public int id;
    /**热门*/
    @Column(name="status_rm")
    public boolean status_rm=false;
    /**核心*/
    @Column(name="status_hx")
    public boolean status_hx =false;
    /**苹果*/
    @Column(name="status_pg")
    public boolean status_pg =false;
    /**微信好友*/
    @Column(name="status_wx")
    public boolean status_wx =false;

//    public int getId() {
//        return id;
//    }
//
//    public void setId(int id) {
//        this.id = id;
//    }
//
//    public boolean isStatus_rm() {
//        return status_rm;
//    }
//
//    public void setStatus_rm(boolean status_rm) {
//        this.status_rm = status_rm;
//    }
//
//    public boolean isStatus_hx() {
//        return status_hx;
//    }
//
//    public void setStatus_hx(boolean status_hx) {
//        this.status_hx = status_hx;
//    }
//
//    public boolean isStatus_pg() {
//        return status_pg;
//    }
//
//    public void setStatus_pg(boolean status_pg) {
//        this.status_pg = status_pg;
//    }
//
//    public boolean isStatus_wx() {
//        return status_wx;
//    }
//
//    public void setStatus_wx(boolean status_wx) {
//        this.status_wx = status_wx;
//    }

}
