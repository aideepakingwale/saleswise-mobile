package com.logicowise.lwsaleswise.pojo;

import com.google.android.gms.maps.model.LatLng;

public class SalesmanRoutes {

    private int routeId;
    private String routeDate;
    private String routeInfo;
    private LatLng startLatLng;
    private String startAddress;
    private LatLng lastLatLng;
    private String lastAddress;
    private String startDate;
    private String appededLatLng = "";   //for offline routes
    private int isRouteAlive;   //for offline routes
    private int isRouteSync;   //for offline routes
    private double totalDistance;   //for offline routes
    private int salesmanId;   //for offline routes

    public int getRouteId() {
        return routeId;
    }

    public void setRouteId(int routeId) {
        this.routeId = routeId;
    }

    public String getRouteDate() {
        return routeDate;
    }

    public void setRouteDate(String routeDate) {
        this.routeDate = routeDate;
    }

    public String getRouteInfo() {
        return routeInfo;
    }

    public void setRouteInfo(String routeInfo) {
        this.routeInfo = routeInfo;
    }

    public LatLng getStartLatLng() {
        return startLatLng;
    }

    public void setStartLatLng(LatLng startLatLng) {
        this.startLatLng = startLatLng;
    }

    public LatLng getLastLatLng() {
        return lastLatLng;
    }

    public void setLastLatLng(LatLng lastLatLng) {
        this.lastLatLng = lastLatLng;
    }

    public String getStartAddress() {
        return startAddress;
    }

    public void setStartAddress(String startAddress) {
        this.startAddress = startAddress;
    }

    public String getLastAddress() {
        return lastAddress;
    }

    public void setLastAddress(String lastAddress) {
        this.lastAddress = lastAddress;
    }

    public String getStartDate() {
        return startDate;
    }

    public void setStartDate(String startDate) {
        this.startDate = startDate;
    }

    public String getAppededLatLng() {
        return appededLatLng;
    }

    public void setAppededLatLng(String appededLatLng) {
        this.appededLatLng = appededLatLng;
    }

    public int getIsRouteAlive() {
        return isRouteAlive;
    }

    public void setIsRouteAlive(int isRouteAlive) {
        this.isRouteAlive = isRouteAlive;
    }

    public int getIsRouteSync() {
        return isRouteSync;
    }

    public void setIsRouteSync(int isRouteSync) {
        this.isRouteSync = isRouteSync;
    }

    public double getTotalDistance() {
        return totalDistance;
    }

    public void setTotalDistance(double totalDistance) {
        this.totalDistance = totalDistance;
    }

    public int getSalesmanId() {
        return salesmanId;
    }

    public void setSalesmanId(int salesmanId) {
        this.salesmanId = salesmanId;
    }
}
