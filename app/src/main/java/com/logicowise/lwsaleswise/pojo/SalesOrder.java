package com.logicowise.lwsaleswise.pojo;

import java.io.Serializable;

/**
 * Created by ADMIN on 6/15/2018.
 */

public class SalesOrder implements Serializable {

        private int invoiceNo;
        private int custId;
        private String customerNm;
        private float totalAmt;
        private  String date;
        private  String invoiceNumber;
        private  int invoiceSerialNumber;
        private int status;
        private double paidAmount;
        private double remaingAmount;

    //extra fields for assign deliberuy info
    int offlineSaleDeveryId;    // pk
    private int deliveryID;
    private int assignID;
    private String assignDate;
    private String salesmanName;
    private int assignPersonId;
    private int assignInvoiceId;
    private String paymentStatus;
    private int companyId;
    private int salesmanId;
    private int totalItems;
    private int isStatusUpdated;
    private boolean isSelected;


    private int billerId;


    public int getBillerId() {
        return billerId;
    }

    public void setBillerId(int billerId) {
        this.billerId = billerId;
    }

    public boolean isSelected() {
        return isSelected;
    }

    public void setSelected(boolean isSelected) {
        this.isSelected = isSelected;
    }


    public int getInvoiceSerialNumber() {
        return invoiceSerialNumber;
    }

    public void setInvoiceSerialNumber(int invoiceSerialNumber) {
        this.invoiceSerialNumber = invoiceSerialNumber;
    }

    public int getStatus() {
        return status;
    }

    public void setStatus(int status) {
        this.status = status;
    }

    public int getCustId() {
        return custId;
    }

    public void setCustId(int custId) {
        this.custId = custId;
    }

    public int getInvoiceNo() {
            return invoiceNo;
        }

        public void setInvoiceNo(int invoiceNo) {
            this.invoiceNo = invoiceNo;
        }

        public String getCustomerNm() {
            return customerNm;
        }

        public void setCustomerNm(String customerNm) {
            this.customerNm = customerNm;
        }

    public float getTotalAmt() {
        return totalAmt;
    }

    public void setTotalAmt(float totalAmt) {
        this.totalAmt = totalAmt;
    }

    public String getDate(){
        return date;
    }

    public void setDate(String date) {
        this.date = date;
    }

    public String getInvoiceNumber() {
        return invoiceNumber;
    }

    public void setInvoiceNumber(String invoiceNumber) {
        this.invoiceNumber = invoiceNumber;
    }

    public double getPaidAmount() {
        return paidAmount;
    }

    public void setPaidAmount(double paidAmount) {
        this.paidAmount = paidAmount;
    }

    public double getRemaingAmount() {
        return remaingAmount;
    }

    public void setRemaingAmount(double remaingAmount) {
        this.remaingAmount = remaingAmount;
    }

    public int getDeliveryID() {
        return deliveryID;
    }

    public void setDeliveryID(int deliveryID) {
        this.deliveryID = deliveryID;
    }

    public int getAssignID() {
        return assignID;
    }

    public void setAssignID(int assignID) {
        this.assignID = assignID;
    }

    public String getAssignDate() {
        return assignDate;
    }

    public void setAssignDate(String assignDate) {
        this.assignDate = assignDate;
    }

    public String getSalesmanName() {
        return salesmanName;
    }

    public void setSalesmanName(String salesmanName) {
        this.salesmanName = salesmanName;
    }

    public int getAssignPersonId() {
        return assignPersonId;
    }

    public void setAssignPersonId(int assignPersonId) {
        this.assignPersonId = assignPersonId;
    }

    public int getAssignInvoiceId() {
        return assignInvoiceId;
    }

    public void setAssignInvoiceId(int assignInvoiceId) {
        this.assignInvoiceId = assignInvoiceId;
    }

    public String getPaymentStatus() {
        return paymentStatus;
    }

    public void setPaymentStatus(String paymentStatus) {
        this.paymentStatus = paymentStatus;
    }

    public int getCompanyId() {
        return companyId;
    }

    public void setCompanyId(int companyId) {
        this.companyId = companyId;
    }

    public int getSalesmanId() {
        return salesmanId;
    }

    public void setSalesmanId(int salesmanId) {
        this.salesmanId = salesmanId;
    }

    public int getTotalItems() {
        return totalItems;
    }

    public void setTotalItems(int totalItems) {
        this.totalItems = totalItems;
    }

    public int getOfflineSaleDeveryId() {
        return offlineSaleDeveryId;
    }

    public void setOfflineSaleDeveryId(int offlineSaleDeveryId) {
        this.offlineSaleDeveryId = offlineSaleDeveryId;
    }

    public int getIsStatusUpdated() {
        return isStatusUpdated;
    }

    public void setIsStatusUpdated(int isStatusUpdated) {
        this.isStatusUpdated = isStatusUpdated;
    }
}

