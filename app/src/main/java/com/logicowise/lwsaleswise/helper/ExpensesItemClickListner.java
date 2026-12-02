package com.logicowise.lwsaleswise.helper;

import com.logicowise.lwsaleswise.pojo.Expense;
/**
 * Created by logicowise on 5/24/18.
 */

public interface ExpensesItemClickListner {

    // 0 = vew attchmnt
    // 1 = read rejected reason

    public void onItemClick(Expense expense, int clickOn);
}
