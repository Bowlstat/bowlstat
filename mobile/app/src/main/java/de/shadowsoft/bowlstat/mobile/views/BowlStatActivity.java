package de.shadowsoft.bowlstat.mobile.views;

import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.util.Log;
import android.view.Menu;
import android.view.MenuInflater;
import android.view.MenuItem;
import android.widget.Toast;

import androidx.activity.OnBackPressedCallback;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.app.AppCompatDelegate;
import androidx.core.content.ContextCompat;
import androidx.fragment.app.Fragment;
import androidx.viewpager.widget.ViewPager;
import androidx.viewpager2.adapter.FragmentStateAdapter;
import androidx.viewpager2.widget.ViewPager2;

import com.google.android.material.tabs.TabLayout;
import com.google.android.material.tabs.TabLayoutMediator;

import java.io.IOException;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

import de.shadowsoft.bowlstat.mobile.R;
import de.shadowsoft.bowlstat.mobile.adapter.BowlingSessionDataViewAdapter;
import de.shadowsoft.bowlstat.mobile.config.AppConfigService;
import de.shadowsoft.bowlstat.mobile.data.BowlingData;
import de.shadowsoft.bowlstat.mobile.data.BowlingDataSerializer;
import de.shadowsoft.bowlstat.mobile.data.BowlingSession;
import de.shadowsoft.bowlstat.mobile.errorHandling.ErrorBox;
import de.shadowsoft.bowlstat.mobile.exception.DataLoadingException;
import de.shadowsoft.bowlstat.mobile.tools.IntentData;
import de.shadowsoft.bowlstat.mobile.tools.ShadowLog;
import de.shadowsoft.bowlstat.mobile.tools.ShadowRand;

public class BowlStatActivity extends BowlStatBaseActivity {

    private static final long BACK_PRESSED_EXIT_TIMEOUT = 3500;
    private static Context context;
    public static boolean DEV_MODE;
    private boolean dataInitialized;

    private long lastBackPressed;
    private BowlingSessionDataViewAdapter recyclerViewAdapter;

    private ViewPager2 viewPager;

    public BowlStatActivity() {
        dataInitialized = false;
    }

    public void onCreate(Bundle bundle) {
        super.onCreate(bundle);

        setOnBackBehaviour();
        BowlStatActivity.context = getApplicationContext();
//        AppConfigService.lastAppContext = getApplicationContext();
        AppConfigService.getInstance(getApplicationContext());
        Log.i(ShadowLog.LOG_TAG, "Application started");
        setContentView(R.layout.activity_main);

        viewPager = findViewById(R.id.viewPager);
        viewPager.setAdapter(new ViewPagerAdapter(this));
        List<String> tabTitles = new ArrayList<>();
        tabTitles.add(getResources().getString(R.string.main_tab_statistics_lbl));
        tabTitles.add(getResources().getString(R.string.main_tab_data_lbl));


        TabLayout tabLayout = findViewById(R.id.tabLayout);
        tabLayout.setTabTextColors(ContextCompat.getColor(this, R.color.orange_100), ContextCompat.getColor(this, R.color.orange_600));

        new TabLayoutMediator(tabLayout, viewPager, (tab, i) -> tab.setText(tabTitles.get(i))).attach();

    }

    private void initializeData() {
        BowlingDataSerializer bds = new BowlingDataSerializer();
        try {
            bds.loadData();
        } catch (DataLoadingException | IOException e) {
            new ErrorBox(
                    getResources().getString(R.string.err_load_data_title),
                    getResources().getString(R.string.err_load_data_description, e.getMessage()),
                    this
            ).show();
            e.printStackTrace();
        }
        if (BowlingData.getInstance().getSessions().isEmpty()) {
            List<BowlingSession> sessions = new ArrayList<>();
            if (AppConfigService.DEV_MODE) {
                for (int i = 0; i < 52; i++) {
                    sessions.add(new BowlingSession(LocalDate.now().minusWeeks(i),
                            ShadowRand.floatRand(1, 10, 1),
                            ShadowRand.intRand(0, 30),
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
            }
            try {
                BowlingData.getInstance().addMultiple(sessions);
            } catch (IOException e) {
                new ErrorBox(
                        getResources().getString(R.string.err_new_session_save_title),
                        getResources().getString(R.string.err_new_session_save_description, e.getMessage()),
                        context
                ).show();
            }
            try {
                bds.saveData();
            } catch (Exception e) {
                Log.e(ShadowLog.LOG_TAG, "Unable to save data: " + e.getMessage());
                e.printStackTrace();
            }

        }
    }

    @Override
    public void onResume() {
        super.onResume();
        if (!dataInitialized) {
            initializeData();
            dataInitialized = true;
        }
        String openTab = (String) getIntent().getSerializableExtra(IntentData.MAIN_ACTIVITY_OPEN_TAB_ID);
        int tabToOpen = 0;
        if (openTab != null) {
            tabToOpen = Integer.parseInt(openTab);
        }
        ViewPager2 viewPager = findViewById(R.id.viewPager);
        viewPager.setCurrentItem(tabToOpen);
        if (recyclerViewAdapter != null) {
            recyclerViewAdapter.notifyDataSetChanged();
        }

    }

    public static Context getAppContext() {
        return BowlStatActivity.context;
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

    @Override
    public boolean onCreateOptionsMenu(Menu menu) {
        MenuInflater inflater = getMenuInflater();
        inflater.inflate(R.menu.main_menu, menu);
        return true;
    }

    private void setOnBackBehaviour() {

        getOnBackPressedDispatcher().addCallback(this, new OnBackPressedCallback(true) {
            @Override
            public void handleOnBackPressed() {
                if (viewPager.getCurrentItem() == 0) {
                    viewPager.setCurrentItem(1);
                } else {
                    viewPager.setCurrentItem(0);
                }
            }
        });
    }

    @Override
    public boolean onOptionsItemSelected(MenuItem item) {
        // Handle item selection
        if (item.getItemId() == R.id.mnu_main_settings) {// Handle settings action
            Intent intent = new Intent(this, SettingsActivity.class);
            startActivity(intent);
            return true;
        }
        return super.onOptionsItemSelected(item);
    }
}