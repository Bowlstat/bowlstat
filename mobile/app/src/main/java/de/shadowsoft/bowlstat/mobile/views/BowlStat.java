package de.shadowsoft.bowlstat.mobile.views;

import android.content.Context;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.util.Log;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.fragment.app.Fragment;
import androidx.viewpager2.adapter.FragmentStateAdapter;
import androidx.viewpager2.widget.ViewPager2;

import com.google.android.material.tabs.TabLayout;
import com.google.android.material.tabs.TabLayoutMediator;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;

import de.shadowsoft.bowlstat.mobile.R;
import de.shadowsoft.bowlstat.mobile.adapter.BowlingSessionDataViewAdapter;
import de.shadowsoft.bowlstat.mobile.data.BowlingData;
import de.shadowsoft.bowlstat.mobile.data.BowlingDataSerializer;
import de.shadowsoft.bowlstat.mobile.data.BowlingSession;
import de.shadowsoft.bowlstat.mobile.tools.ShadowLog;
import de.shadowsoft.bowlstat.mobile.tools.ShadowRand;

public class BowlStat extends AppCompatActivity {
    private static Context context;
    private BowlingSessionDataViewAdapter recyclerViewAdapter;

    public void onCreate(Bundle bundle) {
        super.onCreate(bundle);
        BowlStat.context = getApplicationContext();
        Log.i(ShadowLog.LOG_TAG, "Application started");
        BowlingDataSerializer bds = new BowlingDataSerializer();
        if (!bds.loadData()) {
            if (BowlingData.getInstance().getSessions().isEmpty()) {
                List<BowlingSession> sessions = new ArrayList<>();
                for (int i = 0; i < 52; i++) {
                    sessions.add(new BowlingSession(LocalDate.now().minusWeeks(i),
                            ShadowRand.floatRand(1, 10, 1),
                            ShadowRand.intRand(0, 30),
                            ShadowRand.intRand(0, 30),
                            ShadowRand.intRand(0, 30),
                            ShadowRand.intRand(0, 30),
                            new ArrayList<>(Arrays.asList(
                                    ShadowRand.intRand(80, 280),
                                    ShadowRand.intRand(80, 280),
                                    ShadowRand.intRand(80, 280),
                                    ShadowRand.intRand(80, 280),
                                    ShadowRand.intRand(80, 280),
                                    ShadowRand.intRand(80, 280),
                                    ShadowRand.intRand(80, 280)
                            ))
                    ));
                }
                BowlingData.getInstance().getSessions().addAll(sessions);
                BowlingData.getInstance().getSessions().sort((o1, o2) -> o2.getDate().compareTo(o1.getDate()));
                try {
//                    bds.saveData();
                } catch (Exception e) {
                    Log.e(ShadowLog.LOG_TAG, "Unable to save data: " + e.getMessage());
                    e.printStackTrace();
                }
            }
        }
        setContentView(R.layout.activity_main);

        ViewPager2 viewPager = findViewById(R.id.viewPager);
        viewPager.setAdapter(new ViewPagerAdapter(this));
        List<String> tabTitles = new ArrayList<>();
        tabTitles.add(getResources().getString(R.string.main_tab_statistics_lbl));
        tabTitles.add(getResources().getString(R.string.main_tab_data_lbl));


        TabLayout tabLayout = findViewById(R.id.tabLayout);
        new TabLayoutMediator(tabLayout, viewPager, (tab, i) -> tab.setText(tabTitles.get(i))).attach();

    }

    public static Context getAppContext() {
        return BowlStat.context;
    }


    private static class ViewPagerAdapter extends FragmentStateAdapter {
        private static final int NUM_PAGES = 2;

        public ViewPagerAdapter(AppCompatActivity activity) {
            super(activity);
        }

        @NonNull
        @Override
        public Fragment createFragment(int position) {
            switch (position) {
                case 0:
                    return new StatisticsFragment();
                case 1:
                default:
                    return new DataFragment();
            }
        }

        @Override
        public int getItemCount() {
            return NUM_PAGES;
        }
    }
}