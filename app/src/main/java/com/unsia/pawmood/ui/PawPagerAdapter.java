package com.unsia.pawmood.ui;

import androidx.annotation.NonNull;
import androidx.fragment.app.Fragment;
import androidx.fragment.app.FragmentActivity;
import androidx.viewpager2.adapter.FragmentStateAdapter;

public class PawPagerAdapter extends FragmentStateAdapter {
    private final SignalListFragment[] fragments = new SignalListFragment[4];

    public PawPagerAdapter(@NonNull FragmentActivity fa) {
        super(fa);
    }

    @NonNull
    @Override
    public Fragment createFragment(int position) {
        SignalListFragment f = SignalListFragment.newInstance(position);
        fragments[position] = f;
        return f;
    }

    @Override
    public int getItemCount() {
        return 4;
    }

    public void refreshAll() {
        for (SignalListFragment f : fragments) {
            if (f != null && f.isAdded()) {
                f.refreshData();
            }
        }
    }
}
