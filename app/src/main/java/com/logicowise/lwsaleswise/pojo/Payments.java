package com.logicowise.lwsaleswise.pojo;

import java.io.Serializable;

/**
 * Created by ADMIN on 6/15/2018.
 */

public class Payments implements Serializable {

    private String currDate;
    private  int saleID;
    private String referenceNumber = "";
    private double amountToBePaid = 0;
    private int paidByPosition = 0;
    private String paidBy = "";
    private String chequeNumber = "";
    private String ccNumber = "";
    private String ccHolderName = "";
    private String ccMonth = "";
    private String ccYear = "";
    private String ccType = "";
    private String note = "";

    //extra fields for offline
    private  int offlinePaymentPKID;
    private  int offlineSaleID;
    private  int serverPaymentId;
    private  int companyID;
    private  int isSync;
    private  int salesmanID;

    public String getPaidBy() {
        return paidBy;
    }

    public void setPaidBy(String paidBy) {
        this.paidBy = paidBy;
    }

    public String getCurrDate() {
        return currDate;
    }

    public void setCurrDate(String currDate) {
        this.currDate = currDate;
    }

    public int getSaleID() {
        return saleID;
    }

    public void setSaleID(int saleID) {
        this.saleID = saleID;
    }

    public String getReferenceNumber() {
        return referenceNumber;
    }

    public void setReferenceNumber(String referenceNumber) {
        this.referenceNumber = referenceNumber;
    }

    public double getAmountToBePaid() {
        return amountToBePaid;
    }

    public void setAmountToBePaid(double amountToBePaid) {
        this.amountToBePaid = amountToBePaid;
    }

    public int getPaidByPosition() {
        return paidByPosition;
    }

    public void setPaidByPosition(int paidByPosition) {
        this.paidByPosition = paidByPosition;
    }

    public String getChequeNumber() {
        return chequeNumber;
    }

    public void setChequeNumber(String chequeNumber) {
        this.chequeNumber = chequeNumber;
    }

    public String getCcNumber() {
        return ccNumber;
    }

    public void setCcNumber(String ccNumber) {
        this.ccNumber = ccNumber;
    }

    public String getCcHolderName() {
        return ccHolderName;
    }

    public void setCcHolderName(String ccHolderName) {
        this.ccHolderName = ccHolderName;
    }

    public String getCcMonth() {
        return ccMonth;
    }

    public void setCcMonth(String ccMonth) {
        this.ccMonth = ccMonth;
    }

    public String getCcYear() {
        return ccYear;
    }

    public void setCcYear(String ccYear) {
        this.ccYear = ccYear;
    }

    public String getCcType() {
        return ccType;
    }

    public void setCcType(String ccType) {
        this.ccType = ccType;
    }

    public String getNote() {
        return note;
    }

    public void setNote(String note) {
        this.note = note;
    }

    public int getOfflineSaleID() {
        return offlineSaleID;
    }

    public void setOfflineSaleID(int offlineSaleID) {
        this.offlineSaleID = offlineSaleID;
    }

    public int getCompanyID() {
        return companyID;
    }

    public void setCompanyID(int companyID) {
        this.companyID = companyID;
    }

    public int getIsSync() {
        return isSync;
    }

    public void setIsSync(int isSync) {
        this.isSync = isSync;
    }

    public int getServerPaymentId() {
        return serverPaymentId;
    }

    public void setServerPaymentId(int serverPaymentId) {
        this.serverPaymentId = serverPaymentId;
    }

    public int getSalesmanID() {
        return salesmanID;
    }

    public void setSalesmanID(int salesmanID) {
        this.salesmanID = salesmanID;
    }

    public int getOfflinePaymentPKID() {
        return offlinePaymentPKID;
    }

    public void setOfflinePaymentPKID(int offlinePaymentPKID) {
        this.offlinePaymentPKID = offlinePaymentPKID;
    }
}

