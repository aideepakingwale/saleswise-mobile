package com.logicowise.lwsaleswise.adapter;

import android.support.v4.app.Fragment;
import android.support.v4.app.FragmentManager;
import android.support.v4.app.FragmentStatePagerAdapter;
import com.logicowise.lwsaleswise.salesman_activities.place_orders.OrderListFragment;
import com.logicowise.lwsaleswise.salesman_activities.place_orders.PlaceOrderFragment;
import java.util.ArrayList;
import java.util.List;

/**
 * Created by User on 17/06/2017.
 */

public class TabAdapter extends FragmentStatePagerAdapter {


    int mNumOfTabs;
    private List<Fragment> fragments;

    public TabAdapter(FragmentManager fm, int NumOfTabs) {
        super(fm);
        this.mNumOfTabs = NumOfTabs;
        this.fragments = new ArrayList<Fragment>();
        fragments.add(new PlaceOrderFragment());
        fragments.add(new OrderListFragment());
    }

    @Override
    public Fragment getItem(int position) {
        System.out.println("Current Fragment return at position "+ position+ " by Adapter is " + fragments.get(position).getClass().getName());

        return fragments.get(position);

		/*switch (position) {
			case 0:
				BarcodeFragment tab3 = new BarcodeFragment();
				System.out.println("BarcodeFragment");
				return tab3;
			case 1:
				ProductListFragment tab1 = new ProductListFragment();
				System.out.println("ProductListFragment");
				return tab1;
			case 2:
				CartListFragment tab2 = new CartListFragment();
				System.out.println("CartListFragment");
				return tab2;
			default:
				return null;
		}*/
    }

    @Override
    public int getCount() {
        return mNumOfTabs;
    }

}
