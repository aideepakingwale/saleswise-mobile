package com.logicowise.lwsaleswise.pojo;

import com.google.android.gms.maps.model.LatLng;

import java.io.Serializable;

public class Salesmans implements Serializable{

    private int id;
    private String salesmanName;
    private String email;
    private String loginStatus;

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public String getSalesmanName() {
        return salesmanName;
    }

    public void setSalesmanName(String salesmanName) {
        this.salesmanName = salesmanName;
    }

    public String getLoginStatus() {
        return loginStatus;
    }

    public void setLoginStatus(String loginStatus) {
        this.loginStatus = loginStatus;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }
}
