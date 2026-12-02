package com.logicowise.lwsaleswise.pojo;

import com.google.android.gms.maps.model.LatLng;

/**
 * Created by logicowise on 5/23/18.
 */

public class Customers {

    private String name = "";
    private String businessName = "";
    private String address = "";
    private int id;
    private int offlineID;
    private String email= "";
    private String phone ;
    private String state ;
    private String city = "";
    private String postal_code = "";
    private double longitude;
    private double latitude;
    private LatLng latLng;
    private String GSTNo = "";
    private String FSSAINumber = "";
    private int stateTinNo;
    private int bitId;
    private int companyId;
    private int isSynced;
    private String salesmanId;

    public String getBusinessName() {
        return businessName;
    }

    public void setBusinessName(String businessName) {
        this.businessName = businessName;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getAddress() {
        return address;
    }

    public void setAddress(String address) {
        this.address = address;
    }


    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public String getPhone() {
        return phone;
    }

    public void setPhone(String phone) {
        this.phone = phone;
    }

    public String getState() {
        return state;
    }

    public void setState(String state) {
        this.state = state;
    }

    public String getCity() {
        return city;
    }

    public void setCity(String city) {
        this.city = city;
    }

    public String getPostal_code() {
        return postal_code;
    }

    public void setPostal_code(String postal_code) {
        this.postal_code = postal_code;
    }

    public double getLongitude() {
        return longitude;
    }

    public void setLongitude(double longitude) {
        this.longitude = longitude;
    }

    public double getLatitude() {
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

    public String getGSTNo() {
        return GSTNo;
    }

    public void setGSTNo(String GSTNo) {
        this.GSTNo = GSTNo;
    }

    public int getStateTinNo() {
        return stateTinNo;
    }

    public void setStateTinNo(int stateTinNo) {
        this.stateTinNo = stateTinNo;
    }

    public int getBitId() {
        return bitId;
    }

    public void setBitId(int bitId) {
        this.bitId = bitId;
    }

    public int getCompanyId() {
        return companyId;
    }

    public void setCompanyId(int companyId) {
        this.companyId = companyId;
    }

    public int getIsSynced() {
        return isSynced;
    }

    public void setIsSynced(int isSynced) {
        this.isSynced = isSynced;
    }

    public String getFSSAINumber() {
        return FSSAINumber;
    }

    public void setFSSAINumber(String FSSAINumber) {
        this.FSSAINumber = FSSAINumber;
    }

    public int getOfflineID() {
        return offlineID;
    }

    public void setOfflineID(int offlineID) {
        this.offlineID = offlineID;
    }

    public String getSalesmanId() {
        return salesmanId;
    }

    public void setSalesmanId(String salesmanId) {
        this.salesmanId = salesmanId;
    }
}
