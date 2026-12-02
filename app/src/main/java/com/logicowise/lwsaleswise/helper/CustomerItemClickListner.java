package com.logicowise.lwsaleswise.helper;

import android.view.View;

import com.logicowise.lwsaleswise.pojo.Customers;

/**
 * Created by logicowise on 5/24/18.
 */

public interface CustomerItemClickListner {
    public void onItemClick(Customers customers, String clickOnType);
}
