package com.logicowise.lwsaleswise.pojo;

import android.util.Log;

import com.google.android.gms.maps.model.LatLng;

import java.io.Serializable;

/**
 * Created by ADMIN on 6/15/2018.
 */

public class OfflinePlaceOrder implements Serializable {

    private int orderId;
    private int custId;
    private int offlineCustId;
    private String customerNm = "";
    private String date;
    private int status;
    private String salesmanId;
    private int totalItemsInSale;
    private double latitude;
    private double longitude;
    private LatLng latLng;

    public double getLongitude() {
        Log.d("longitude in pojo", String.valueOf(longitude));
        return longitude;
    }

    public void setLongitude(double longitude) {

        this.longitude = longitude;
    }

    public double getLatitude() {
        Log.d("latitude in pojo", String.valueOf(latitude));
        return latitude;
    }

    public void setLatitude(double latitude) {

        this.latitude = latitude;
    }



    public LatLng getLatLng() {
        return latLng;
    }

    public void setLatLng(LatLng latLng) {
        this.latLng = latLng;
    }



    public int getOrderId() {
        return orderId;
    }

    public void setOrderId(int orderId) {
        this.orderId = orderId;
    }

    public int getCustId() {
        return custId;
    }

    public void setCustId(int custId) {
        this.custId = custId;
    }

    public String getCustomerNm() {
        return customerNm;
    }

    public void setCustomerNm(String customerNm) {
        this.customerNm = customerNm;
    }

    public String getDate() {
        return date;
    }

    public void setDate(String date) {
        this.date = date;
    }

    public int getStatus() {
        return status;
    }

    public void setStatus(int status) {
        this.status = status;
    }

    public String getSalesmanId() {
        return salesmanId;
    }

    public void setSalesmanId(String salesmanId) {
        this.salesmanId = salesmanId;
    }

    public int getTotalItemsInSale() {
        return totalItemsInSale;
    }

    public void setTotalItemsInSale(int totalItemsInSale) {
        this.totalItemsInSale = totalItemsInSale;
    }

    public int getOfflineCustId() {
        return offlineCustId;
    }

    public void setOfflineCustId(int offlineCustId) {
        this.offlineCustId = offlineCustId;
    }
}

