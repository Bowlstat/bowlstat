package de.shadowsoft.bowlstat.mobile.views;

import android.app.DatePickerDialog;
import android.content.res.Configuration;
import android.graphics.Color;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.FrameLayout;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;

import com.github.mikephil.charting.charts.BarChart;
import com.github.mikephil.charting.components.Description;
import com.github.mikephil.charting.components.Legend;
import com.github.mikephil.charting.components.XAxis;
import com.github.mikephil.charting.components.YAxis;
import com.github.mikephil.charting.data.BarData;
import com.github.mikephil.charting.data.BarDataSet;
import com.github.mikephil.charting.data.BarEntry;
import com.github.mikephil.charting.interfaces.datasets.IBarDataSet;

import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneId;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.Comparator;
import java.util.Date;
import java.util.List;
import java.util.Locale;

import de.shadowsoft.bowlstat.mobile.R;
import de.shadowsoft.bowlstat.mobile.config.AppConfig;
import de.shadowsoft.bowlstat.mobile.config.AppConfigService;
import de.shadowsoft.bowlstat.mobile.data.BowlingData;
import de.shadowsoft.bowlstat.mobile.data.BowlingSession;
import de.shadowsoft.bowlstat.mobile.tools.ShadowDateFormatter;

public class StatisticsFragment extends Fragment {


    private final Calendar calendar;
    private FrameLayout ctnAvgPing;
    private List<BowlingSession> sessionList;

    private LocalDate dateFrom;
    private LocalDate dateTo;

    private TextView txtDateFrom;
    private TextView txtDateTo;

    private BarChart chrtAvgPin;

    private TextView lblAvgPin;
    private TextView lblAvgFirstBall;
    private TextView lblAvgSpares;
    private TextView lblAvgStrikes;
    private TextView lblAvgSplits;
    private TextView lblAvgKillerShots;
    private TextView lblGrandTotal;
    private TextView lblTotalGames;
    private TextView lblOpenFrames;
    private Button btnApply;
    private long lastBackPressed;


    public StatisticsFragment() {
        calendar = Calendar.getInstance();
        calendar.setFirstDayOfWeek(AppConfigService.getInstance().getConfig().getFirstDayOfTheWeek());
    }

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        View rootView = inflater.inflate(R.layout.fm_statistics, container, false);
        dateFrom = LocalDate.now().minusMonths(3);
        dateTo = LocalDate.now();
        initializeView(rootView);
        updateLabel();
        updateStats();
        configureAvgPinChart();
        return rootView;
    }

    private void initializeView(View rootView) {
        ctnAvgPing = rootView.findViewById(R.id.tabStat_chrtAvgPin);
        lblAvgPin = rootView.findViewById(R.id.tabStat_lblAvgPin);
        lblOpenFrames = rootView.findViewById(R.id.tabStat_lblAvgOpenFrames);
        lblAvgFirstBall = rootView.findViewById(R.id.tabStat_lblAvgFirstBall);
        lblAvgSpares = rootView.findViewById(R.id.tabStat_lblAvgSpare);
        lblAvgStrikes = rootView.findViewById(R.id.tabStat_lblAvgStrike);
        lblAvgSplits = rootView.findViewById(R.id.tabStat_lblAvgSplit);
        lblAvgKillerShots = rootView.findViewById(R.id.tabStat_lblAvgKillerShot);
        lblGrandTotal = rootView.findViewById(R.id.tabStat_lblGrandTotal);
        lblTotalGames = rootView.findViewById(R.id.tabStat_lblTotalGames);
        txtDateFrom = rootView.findViewById(R.id.tabStat_txtDateRangeFrom);
        txtDateTo = rootView.findViewById(R.id.tabStat_txtDateRangeTo);
        btnApply = rootView.findViewById(R.id.tabStat_btnDateRangeApply);
        DatePickerDialog datePickerFrom = new DatePickerDialog(rootView.getContext(), prepareCalendarPopup(DateModifier.DATE_FROM), calendar.get(Calendar.YEAR), calendar.get(Calendar.MONTH), calendar.get(Calendar.DAY_OF_MONTH));
        datePickerFrom.getDatePicker().setFirstDayOfWeek(AppConfigService.getInstance().getConfig().getFirstDayOfTheWeek());
        DatePickerDialog datePickerTo = new DatePickerDialog(rootView.getContext(), prepareCalendarPopup(DateModifier.DATE_TO), calendar.get(Calendar.YEAR), calendar.get(Calendar.MONTH), calendar.get(Calendar.DAY_OF_MONTH));
        datePickerTo.getDatePicker().setFirstDayOfWeek(AppConfigService.getInstance().getConfig().getFirstDayOfTheWeek());
        txtDateFrom.setOnClickListener(view -> {
            calendar.setTime(Date.from(dateFrom.atStartOfDay(ZoneId.systemDefault()).toInstant()));
            datePickerFrom.show();
        });
        txtDateTo.setOnClickListener(view -> {
            calendar.setTime(Date.from(dateTo.atStartOfDay(ZoneId.systemDefault()).toInstant()));
            datePickerTo.show();
        });
        btnApply.setOnClickListener(v -> {
            updateStats();
            updateCharts();
        });
    }

    private void updateCharts() {
        ArrayList<BarEntry> entries = new ArrayList<>();
        ArrayList<String> labels = new ArrayList<>();

        for (int i = 0; i < sessionList.size(); i++) {
            BowlingSession session = sessionList.get(i);
            entries.add(new BarEntry(i, session.getAverage()));
            labels.add(session.getDate().format(ShadowDateFormatter.format()));
        }

        BarDataSet dataSet = new BarDataSet(entries, getResources().getString(R.string.stat_chrt_avg_pin_bar));
        dataSet.setColor(Color.BLUE);

        BarData data = new BarData(dataSet);
        chrtAvgPin.setData(data);

        XAxis xAxis = chrtAvgPin.getXAxis();
        xAxis.setValueFormatter(new XAxisValueFormatter(labels));
        xAxis.setPosition(XAxis.XAxisPosition.BOTTOM);

        Description description = new Description();
        description.setText(getResources().getString(R.string.stat_chrt_avg_pin_description));
        description.setTextSize(10f);
        chrtAvgPin.setDescription(description);

        int nightModeFlags = getResources().getConfiguration().uiMode & Configuration.UI_MODE_NIGHT_MASK;
        switch (nightModeFlags) {
            case Configuration.UI_MODE_NIGHT_YES:
                setChartColorsForDarkMode(chrtAvgPin);
                break;
            case Configuration.UI_MODE_NIGHT_NO:
                setChartColorsForLightMode(chrtAvgPin);
                break;
        }

        chrtAvgPin.notifyDataSetChanged();
        chrtAvgPin.invalidate();
    }

    @NonNull
    private DatePickerDialog.OnDateSetListener prepareCalendarPopup(DateModifier modifier) {
        return (view, year, month, day) -> {
            calendar.set(Calendar.YEAR, year);
            calendar.set(Calendar.MONTH, month);
            calendar.set(Calendar.DAY_OF_MONTH, day);
            switch (modifier) {
                case DATE_TO:
                    dateTo = Instant.ofEpochMilli(calendar.getTime().getTime()).atZone(ZoneId.systemDefault()).toLocalDate();
                    break;
                case DATE_FROM:
                    dateFrom = Instant.ofEpochMilli(calendar.getTime().getTime()).atZone(ZoneId.systemDefault()).toLocalDate();
                    break;
            }
            updateLabel();
        };
    }

    private void updateLabel() {
        txtDateFrom.setText(dateFrom.format(ShadowDateFormatter.format()));
        txtDateTo.setText(dateTo.format(ShadowDateFormatter.format()));
    }


    private void configureAvgPinChart() {
        chrtAvgPin = new BarChart(getActivity());
        ctnAvgPing.addView(chrtAvgPin);
        updateStats();
        updateCharts();
    }

    private void setChartColorsForLightMode(BarChart barChart) {
        XAxis xAxis = barChart.getXAxis();
        xAxis.setTextColor(Color.BLACK);

        YAxis yAxisLeft = barChart.getAxisLeft();
        yAxisLeft.setTextColor(Color.BLACK);

        YAxis yAxisRight = barChart.getAxisRight();
        yAxisRight.setTextColor(Color.BLACK);

        Description description = barChart.getDescription();
        description.setTextColor(Color.BLACK);

        BarData barData = barChart.getBarData();
        for (IBarDataSet barDataSet : barData.getDataSets()) {
            BarDataSet bds = (BarDataSet) barDataSet;
            bds.setValueTextColor(Color.BLACK);
        }

        Legend legend = barChart.getLegend();
        legend.setTextColor(Color.BLACK);


    }

    private void setChartColorsForDarkMode(BarChart barChart) {
        XAxis xAxis = barChart.getXAxis();
        xAxis.setTextColor(Color.WHITE);

        YAxis yAxisLeft = barChart.getAxisLeft();
        yAxisLeft.setTextColor(Color.WHITE);

        YAxis yAxisRight = barChart.getAxisRight();
        yAxisRight.setTextColor(Color.WHITE);

        Description description = barChart.getDescription();
        description.setTextColor(Color.WHITE);

        BarData barData = barChart.getBarData();
        for (IBarDataSet barDataSet : barData.getDataSets()) {
            BarDataSet bds = (BarDataSet) barDataSet;
            bds.setValueTextColor(Color.WHITE);
        }

        Legend legend = barChart.getLegend();
        legend.setTextColor(Color.WHITE);

    }

    private void updateStats() {

        int totalPinFall = 0;
        int totalOpenFrames = 0;
        int totalGames = 0;
        int totalStrikes = 0;
        int totalSpares = 0;
        int totalSplits = 0;
        int totalKillerShots = 0;
        float totalFirstBallAvg = 0;
        float avgOpenFrames = 0;
        float avgPin = 0;
        float avgSpare = 0;
        float avgStrike = 0;
        float avgSplit = 0;
        float percentKillerShot = 0;
        float avgFirstBall = 0;

        sessionList = new ArrayList<>();
        for (BowlingSession session : BowlingData.getInstance().getSessions()) {
            if (session.getDate().isAfter(dateFrom.minusDays(1)) && session.getDate().isBefore(dateTo.plusDays(1))) {
                totalPinFall += session.getTotalPinFall();
                totalOpenFrames += session.getOpenFrames();
                totalGames += session.getGameCount();
                totalStrikes += session.getStrikes();
                totalSpares += session.getSpares();
                totalSplits += session.getSplits();
                totalKillerShots += session.getKillerShots();
                totalFirstBallAvg += session.getFirstBallAverage();
                avgPin = (float) totalPinFall / (float) totalGames;
                avgOpenFrames = (float) totalOpenFrames / (float) totalGames;
                avgSpare = (float) totalSpares / (float) totalGames;
                avgStrike = (float) totalStrikes / (float) totalGames;
                avgSplit = (float) totalSplits / (float) totalGames;
                percentKillerShot = ((float) totalKillerShots / (float) totalSplits) * 100;
                sessionList.add(session);
            }
        }
        sessionList.sort(Comparator.comparing(BowlingSession::getDate));
        avgFirstBall = totalFirstBallAvg / (float) sessionList.size();
        lblAvgPin.setText(getResources().getString(R.string.stat_kpi_avg_pin, Math.round(avgPin)));
        lblAvgFirstBall.setText(getResources().getString(R.string.stat_kpi_avg_first_ball, avgFirstBall));
        lblOpenFrames.setText(getResources().getString(R.string.stat_kpi_avg_open_frames, totalOpenFrames, avgOpenFrames));
        lblAvgStrikes.setText(getResources().getString(R.string.stat_kpi_avg_strike, totalStrikes, avgStrike));
        lblAvgSpares.setText(getResources().getString(R.string.stat_kpi_avg_spare, totalSpares, avgSpare));
        lblAvgSplits.setText(getResources().getString(R.string.stat_kpi_avg_split, totalSplits, avgSplit));
        lblAvgKillerShots.setText(getResources().getString(R.string.stat_kpi_avg_killer_shot, totalKillerShots, percentKillerShot));
        lblGrandTotal.setText(getResources().getString(R.string.stat_kpi_grand_total, totalPinFall));
        lblTotalGames.setText(getResources().getString(R.string.stat_kpi_total_games, totalGames));
    }

    enum DateModifier {
        DATE_TO, DATE_FROM
    }
}