package com.logicowise.lwsaleswise.pojo;


import java.io.Serializable;


public class Products implements Serializable {

    private   int id;
    private   int itemCode;
    private   String barcode;
    private String prodName = "";
    private   int prodCategory;
    private String unitName = "";
    private float quantity;
    private   float purchaseRate;
    private   float prodMRP;
    private   float total_amt;
    private int noOfProducts;
    private String TAXCode;

    private double SGSTTaxAmount;
    private double SGSTTaxRATE;
    private double CGSTTaxAmount;
    private double CGSTTaxRATE;
    private double IGSTTaxAmount;
    private double IGSTTaxRate;
    private double CESSTaxRate;
    private double CESSTaxAmount;

    private float unitSellPrice;
    private float dozenSellPrice;
    private float caseSellPrice;
    private int noOfProductsInDozen = 12;
    private int noOfProductsInCase;
    private String prodQtyUnit;

    private float unitProfitMargin;
    private float dozenProfitMargin;
    private float caseProfitMargin;
    private int taxMethod;     // inclusive or exclusive
    private long saleId;
    private int prodSubCategory;

    public int getTaxMethod() {
        return taxMethod;
    }

    public void setTaxMethod(int taxMethod) {
        this.taxMethod = taxMethod;
    }

    public int getItemCode() {
        return itemCode;
    }

    public void setItemCode(int itemCode) {
        this.itemCode = itemCode;
    }

    public float getUnitProfitMargin() {
        return unitProfitMargin;
    }

    public void setUnitProfitMargin(float unitProfitMargin) {
        this.unitProfitMargin = unitProfitMargin;
    }

    public float getDozenProfitMargin() {
        return dozenProfitMargin;
    }

    public void setDozenProfitMargin(float dozenProfitMargin) {
        this.dozenProfitMargin = dozenProfitMargin;
    }

    public float getCaseProfitMargin() {
        return caseProfitMargin;
    }

    public void setCaseProfitMargin(float caseProfitMargin) {
        this.caseProfitMargin = caseProfitMargin;
    }

    public String getProdQtyUnit() {
        return prodQtyUnit;
    }

    public void setProdQtyUnit(String prodQtyUnit) {
        this.prodQtyUnit = prodQtyUnit;
    }

    public void setUnitName(String unitName) {
        this.unitName = unitName;
    }

    public float getUnitSellPrice() {
        return unitSellPrice;
    }

    public void setUnitSellPrice(float unitSellPrice) {
        this.unitSellPrice = unitSellPrice;
    }

    public float getDozenSellPrice() {
        return dozenSellPrice;
    }

    public void setDozenSellPrice(float dozenSellPrice) {
        this.dozenSellPrice = dozenSellPrice;
    }

    public float getCaseSellPrice() {
        return caseSellPrice;
    }

    public void setCaseSellPrice(float caseSellPrice) {
        this.caseSellPrice = caseSellPrice;
    }

    public int getNoOfProductsInDozen() {
        return noOfProductsInDozen;
    }

    public void setNoOfProductsInDozen(int noOfProductsInDozen) {
        this.noOfProductsInDozen = noOfProductsInDozen;
    }

    public int getNoOfProductsInCase() {
        return noOfProductsInCase;
    }

    public void setNoOfProductsInCase(int noOfProductsInCase) {
        this.noOfProductsInCase = noOfProductsInCase;
    }

    public double getIGSTTaxAmount() {
        return IGSTTaxAmount;
    }

    public void setIGSTTaxAmount(double IGSTTaxAmount) {
        this.IGSTTaxAmount = IGSTTaxAmount;
    }

    public double getIGSTTaxRate() {
        return IGSTTaxRate;
    }

    public void setIGSTTaxRate(double IGSTTaxRate) {
        this.IGSTTaxRate = IGSTTaxRate;
    }

    public double getCGSTTaxRATE() {
        return CGSTTaxRATE;
    }

    public void setCGSTTaxRATE(double CGSTTaxRATE) {
        this.CGSTTaxRATE = CGSTTaxRATE;
    }

    public double getCGSTTaxAmount() {
        return CGSTTaxAmount;
    }

    public void setCGSTTaxAmount(double CGSTTaxAmount) {
        this.CGSTTaxAmount = CGSTTaxAmount;
    }

    public double getSGSTTaxRATE() {
        return SGSTTaxRATE;
    }

    public void setSGSTTaxRATE(double SGSTTaxRATE) {
        this.SGSTTaxRATE = SGSTTaxRATE;
    }

    public double getSGSTTaxAmount() {
        return SGSTTaxAmount;
    }

    public void setSGSTTaxAmount(double SGSTTaxAmount) {
        this.SGSTTaxAmount = SGSTTaxAmount;
    }


    public String getTAXCode() {
        return TAXCode;
    }

    public void setTAXCode(String TAXCode) {
        this.TAXCode = TAXCode;
    }

    public int getNoOfProducts() {
        return noOfProducts;
    }

    public void setNoOfProducts(int noOfProducts) {
        this.noOfProducts = noOfProducts;
    }

    public String getUnitName() {
        return unitName;
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public String getProdName() {
        return prodName;
    }

    public void setProdName(String prodName) {
        this.prodName = prodName;
    }

    public int getProdCategory() {
        return prodCategory;
    }

    public void setProdCategory(int prodCategory) {
        this.prodCategory = prodCategory;
    }

    public float getQuantity() {
        return quantity;
    }

    public void setQuantity(float quantity) {
        this.quantity = quantity;
    }

    public double getPurchaseRate() {
        return purchaseRate;
    }

    public void setPurchaseRate(float purchaseRate) {
        this.purchaseRate = purchaseRate;
    }

    public double getProdMRP() {
        return prodMRP;
    }

    public void setProdMRP(float prodMRP) {
        this.prodMRP = prodMRP;
    }

    public float getTotal_amt() {
        return total_amt;
    }

    public void setTotal_amt(float total_amt) {
        this.total_amt = total_amt;
    }

    public void setCESSTaxRate(double CESSTaxRate) {
        this.CESSTaxRate = CESSTaxRate;
    }

    public void setCESSTaxAmount(double CESSTaxAmount) {
        this.CESSTaxAmount = CESSTaxAmount;
    }

    public double getCESSTaxRate() {
        return CESSTaxRate;
    }

    public double getCESSTaxAmount() {
        return CESSTaxAmount;
    }

    public String getBarcode() {
        return barcode;
    }

    public void setBarcode(String barcode) {
        this.barcode = barcode;
    }

    public long getSaleId() {
        return saleId;
    }

    public void setSaleId(long saleId) {
        this.saleId = saleId;
    }

    public int getProdSubCategory() {
        return prodSubCategory;
    }

    public void setProdSubCategory(int prodSubCategory) {
        this.prodSubCategory = prodSubCategory;
    }
}
