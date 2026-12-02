package com.logicowise.lwsaleswise.adapter;

import android.support.v4.app.Fragment;
import android.support.v4.app.FragmentManager;
import android.support.v4.app.FragmentStatePagerAdapter;

import com.logicowise.lwsaleswise.salesman_activities.offline_orders.OfflineOrderFragment;
import com.logicowise.lwsaleswise.salesman_activities.offline_orders.OfflineProductListFragment;
import com.logicowise.lwsaleswise.salesman_activities.place_orders.OrderListFragment;
import com.logicowise.lwsaleswise.salesman_activities.place_orders.PlaceOrderFragment;

import java.util.ArrayList;
import java.util.List;

/**
 * Created by User on 17/06/2017.
 */

public class OfflineTabAdapter extends FragmentStatePagerAdapter {


    int mNumOfTabs;
    private List<Fragment> fragments;

    public OfflineTabAdapter(FragmentManager fm, int NumOfTabs) {
        super(fm);
        this.mNumOfTabs = NumOfTabs;
        this.fragments = new ArrayList<Fragment>();
        fragments.add(new OfflineProductListFragment());
        fragments.add(new OfflineOrderFragment());
    }

    @Override
    public Fragment getItem(int position) {
        System.out.println("Current Fragment return at position "+ position+ " by Adapter is " + fragments.get(position).getClass().getName());

        return fragments.get(position);
    }

    @Override
    public int getCount() {
        return mNumOfTabs;
    }

}
