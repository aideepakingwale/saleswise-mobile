package com.logicowise.lwsaleswise.pojo;

public class ProdCategory {

    private   int Id;
    private String ProdCategoryName = "";
    private String isActive = "Yes";
    private int cuid;
    private int syncStatus;

    public ProdCategory(int id, String prodCategoryName, String isActive) {
        Id = id;
        ProdCategoryName = prodCategoryName;
        this.isActive = isActive;
    }

    public ProdCategory() {

    }

    public int getSyncStatus() {
        return syncStatus;
    }

    public void setSyncStatus(int syncStatus) {
        this.syncStatus = syncStatus;
    }

    public int getCuid() {
        return cuid;
    }

    public void setCuid(int cuid) {
        this.cuid = cuid;
    }

    public int getId() {
        return Id;
    }

    public void setId(int id) {
        Id = id;
    }

    public String getProdCategoryName() {
        return ProdCategoryName;
    }

    public void setProdCategoryName(String prodCategoryName) {
        ProdCategoryName = prodCategoryName;
    }

    public String getIsActive() {
        return isActive;
    }

    public void setIsActive(String isActive) {
        this.isActive = isActive;
    }
}
