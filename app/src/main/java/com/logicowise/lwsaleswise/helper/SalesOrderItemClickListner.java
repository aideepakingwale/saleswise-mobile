package com.logicowise.lwsaleswise.helper;

import com.logicowise.lwsaleswise.pojo.Customers;
import com.logicowise.lwsaleswise.pojo.SalesOrder;

/**
 * Created by logicowise on 5/24/18.
 */

public interface SalesOrderItemClickListner {
    //0= click on invoice layout
    //1= update delivery status
    //2= add payment against invoice
    public void onItemClick(SalesOrder salesOrder, int clickOn);
}
