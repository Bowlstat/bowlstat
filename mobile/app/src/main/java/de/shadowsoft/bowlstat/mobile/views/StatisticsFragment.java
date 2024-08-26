package de.shadowsoft.bowlstat.mobile.views;

import android.app.Activity;
import android.app.DatePickerDialog;
import android.content.Context;
import android.content.res.Configuration;
import android.graphics.Color;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.FrameLayout;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.github.mikephil.charting.charts.BarChart;
import com.github.mikephil.charting.charts.LineChart;
import com.github.mikephil.charting.components.Description;
import com.github.mikephil.charting.components.Legend;
import com.github.mikephil.charting.components.XAxis;
import com.github.mikephil.charting.components.YAxis;
import com.github.mikephil.charting.data.BarData;
import com.github.mikephil.charting.data.BarDataSet;
import com.github.mikephil.charting.data.BarEntry;
import com.github.mikephil.charting.data.Entry;
import com.github.mikephil.charting.data.LineData;
import com.github.mikephil.charting.data.LineDataSet;
import com.github.mikephil.charting.interfaces.datasets.IBarDataSet;
import com.github.mikephil.charting.interfaces.datasets.ILineDataSet;

import java.io.IOException;
import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneId;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.Comparator;
import java.util.Date;
import java.util.List;

import de.shadowsoft.bowlstat.mobile.R;
import de.shadowsoft.bowlstat.mobile.adapter.TopNViewAdapter;
import de.shadowsoft.bowlstat.mobile.config.AppConfig;
import de.shadowsoft.bowlstat.mobile.config.AppConfigService;
import de.shadowsoft.bowlstat.mobile.data.BowlingData;
import de.shadowsoft.bowlstat.mobile.data.BowlingSession;
import de.shadowsoft.bowlstat.mobile.data.BowlingSingleResult;
import de.shadowsoft.bowlstat.mobile.data.RankedBowlingSingleResult;
import de.shadowsoft.bowlstat.mobile.errorHandling.ErrorBox;
import de.shadowsoft.bowlstat.mobile.tools.ShadowDateFormatter;

public class StatisticsFragment extends Fragment {


    private Calendar calendar;
    private FrameLayout ctnAvgPin;
    private FrameLayout ctnAvgOpenFrames;
    private List<BowlingSession> sessionList;

    private LocalDate dateFrom;
    private LocalDate dateTo;

    private TextView txtDateFrom;
    private TextView txtDateTo;

    private BarChart chrtAvgPin;
    private LineChart chrtAvgOpenFrames;

    private RecyclerView lvTopSingle;
    private RecyclerView lvTopSession;

    private TextView lblAvgPin;
    private TextView lblAvgFirstBall;
    private TextView lblPerfectGames;
    private TextView lblAvgSpares;
    private TextView lblAvgStrikes;
    private TextView lblAvgSplits;
    private TextView lblAvgKillerShots;

    private TextView lblTotalSpares;
    private TextView lblTotalStrikes;
    private TextView lblTotalSplits;
    private TextView lblTotalKillerShots;
    private TextView lblAvgPinPerSession;
    private TextView lblAvgGamesPerSession;
    private TextView lblTotalOpenFrames;
    private TextView lblTotalGutter;
    private TextView lblAvgGutter;
    private TextView lblGrandTotal;
    private TextView lblTotalGames;
    private TextView lblAvgOpenFrames;
    private Button btnApply;
    private long lastBackPressed;
    private TopNViewAdapter topSingleViewAdapter;
    private TopNViewAdapter topSessionViewAdapter;

    public StatisticsFragment() {

    }

    @Override
    public void onResume() {
        super.onResume();
        updateStats();
    }


    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        View rootView = inflater.inflate(R.layout.fm_statistics, container, false);
        calendar = Calendar.getInstance();
        calendar.setFirstDayOfWeek(AppConfigService.getInstance(this.requireContext()).getConfig().getFirstDayOfTheWeek());
        dateFrom = AppConfigService.getInstance(requireContext()).getConfig().getLastFrom();
        dateTo = AppConfigService.getInstance(requireContext()).getConfig().getLastTo();
        initializeView(rootView);
        updateLabel();
        configureViews();
        configureAvgPinChart();
        configureAvgOpenFramesChart();
        return rootView;
    }

    private void configureViews() {

    }

    private void initializeView(View rootView) {
        ctnAvgPin = rootView.findViewById(R.id.tabStat_chrtAvgPin);
        ctnAvgOpenFrames = rootView.findViewById(R.id.tabStat_chrtAvgOpenFrames);
        lblAvgPin = rootView.findViewById(R.id.tabStat_lblAvgPin);
        lblPerfectGames = rootView.findViewById(R.id.tabStat_lbl300Counter);
        lblAvgOpenFrames = rootView.findViewById(R.id.tabStat_lblAvgOpenFrames);
        lblAvgFirstBall = rootView.findViewById(R.id.tabStat_lblAvgFirstBall);
        lblAvgSpares = rootView.findViewById(R.id.tabStat_lblAvgSpare);
        lblAvgStrikes = rootView.findViewById(R.id.tabStat_lblAvgStrike);
        lblTotalSplits = rootView.findViewById(R.id.tabStat_lblTotalSplit);
        lblTotalKillerShots = rootView.findViewById(R.id.tabStat_lblTotalKillerShot);
        lblGrandTotal = rootView.findViewById(R.id.tabStat_lblTotalPin);
        lblTotalOpenFrames = rootView.findViewById(R.id.tabStat_lblTotalOpenFrames);
        lblTotalStrikes = rootView.findViewById(R.id.tabStat_lblTotalStrike);
        lblTotalSpares = rootView.findViewById(R.id.tabStat_lblTotalSpare);
        lblAvgGamesPerSession = rootView.findViewById(R.id.tabStat_lblAvgGamesPerSession);
        lblAvgKillerShots = rootView.findViewById(R.id.tabStat_lblAvgKillerShot);
        lblAvgPinPerSession = rootView.findViewById(R.id.tabStat_lblAvgPinPerSession);
        lblAvgSplits = rootView.findViewById(R.id.tabStat_lblAvgSplit);
        lblAvgGutter = rootView.findViewById(R.id.tabStat_lblAvgGutter);
        lblTotalGutter = rootView.findViewById(R.id.tabStat_lblTotalGutter);
        lblTotalGames = rootView.findViewById(R.id.tabStat_lblTotalGames);
        lvTopSingle = rootView.findViewById(R.id.tabStat_lvTopSingel);
        lvTopSession = rootView.findViewById(R.id.tabStat_lvTopSession);
        txtDateFrom = rootView.findViewById(R.id.tabStat_txtDateRangeFrom);
        txtDateTo = rootView.findViewById(R.id.tabStat_txtDateRangeTo);
        btnApply = rootView.findViewById(R.id.tabStat_btnDateRangeApply);
        DatePickerDialog datePickerFrom = new DatePickerDialog(rootView.getContext(), prepareCalendarPopup(DateModifier.DATE_FROM), calendar.get(Calendar.YEAR), calendar.get(Calendar.MONTH), calendar.get(Calendar.DAY_OF_MONTH));
        datePickerFrom.getDatePicker().setFirstDayOfWeek(AppConfigService.getInstance(requireContext()).getConfig().getFirstDayOfTheWeek());
        DatePickerDialog datePickerTo = new DatePickerDialog(rootView.getContext(), prepareCalendarPopup(DateModifier.DATE_TO), calendar.get(Calendar.YEAR), calendar.get(Calendar.MONTH), calendar.get(Calendar.DAY_OF_MONTH));
        datePickerTo.getDatePicker().setFirstDayOfWeek(AppConfigService.getInstance(requireContext()).getConfig().getFirstDayOfTheWeek());
        txtDateFrom.setOnClickListener(view -> {
            calendar.setTime(Date.from(dateFrom.atStartOfDay(ZoneId.systemDefault()).toInstant()));
            datePickerFrom.show();
        });
        txtDateTo.setOnClickListener(view -> {
            calendar.setTime(Date.from(dateTo.atStartOfDay(ZoneId.systemDefault()).toInstant()));
            datePickerTo.show();
        });
        btnApply.setOnClickListener(v -> {
            AppConfig config = AppConfigService.getInstance(requireContext()).getConfig();
            boolean isToday = dateTo.getDayOfYear() == LocalDate.now().getDayOfYear() &&
                    dateTo.getYear() == LocalDate.now().getYear();
            config.setLastToWasToday(isToday);
            config.setLastTo(dateTo);
            config.setLastFrom(dateFrom);
            try {
                AppConfigService.getInstance(requireContext()).saveData();
            } catch (IOException e) {
                new ErrorBox(getString(R.string.err_unable_to_persist_data_title), getString(R.string.err_unable_to_persist_data_description), requireContext()).show();
            }
            updateStats();
        });
    }

    private void updateCharts() {
        ArrayList<BarEntry> avgPinEntries = new ArrayList<>();
        ArrayList<String> avgPinLabels = new ArrayList<>();
        ArrayList<Entry> avgOpenFramesEntries = new ArrayList<>();
        ArrayList<String> avgOpenFramesLabels = new ArrayList<>();

        for (int i = 0; i < sessionList.size(); i++) {
            BowlingSession session = sessionList.get(i);
            avgPinEntries.add(new BarEntry(i, session.getAverage()));
            avgOpenFramesEntries.add(new Entry(i, session.getAvgOpenFrames()));
            avgPinLabels.add(session.getDate().format(ShadowDateFormatter.format()));
            avgOpenFramesLabels.add(session.getDate().format(ShadowDateFormatter.format()));
        }

        LineDataSet dataSet = new LineDataSet(avgOpenFramesEntries, "");
        dataSet.setColor(Color.BLUE);
        dataSet.setValueTextColor(Color.WHITE);

        XAxis xAxis = chrtAvgOpenFrames.getXAxis();
        xAxis.setValueFormatter(new XAxisValueFormatter(avgOpenFramesLabels));
        xAxis.setPosition(XAxis.XAxisPosition.BOTTOM);

        LineData lineData = new LineData(dataSet);
        chrtAvgOpenFrames.setData(lineData);

        Description description = new Description();
        description.setText("");
        chrtAvgOpenFrames.setDescription(description);

        int nightModeFlags = getResources().getConfiguration().uiMode & Configuration.UI_MODE_NIGHT_MASK;
        switch (nightModeFlags) {
            case Configuration.UI_MODE_NIGHT_YES:
                setupLineChartDarkMode(chrtAvgOpenFrames);
                break;
            case Configuration.UI_MODE_NIGHT_NO:
                setupLineChartLightMode(chrtAvgOpenFrames);
                break;
        }


        // Aktualisieren des Charts
        chrtAvgOpenFrames.notifyDataSetChanged();
        chrtAvgOpenFrames.invalidate(); // refresh


        setupAvgPinBarChart(avgPinEntries, avgPinLabels);
    }

    private void setupLineChartLightMode(LineChart lineChart) {
        XAxis xAxis = lineChart.getXAxis();
        xAxis.setTextColor(Color.BLACK);

        YAxis yAxisLeft = lineChart.getAxisLeft();
        yAxisLeft.setTextColor(Color.BLACK);

        YAxis yAxisRight = lineChart.getAxisRight();
        yAxisRight.setTextColor(Color.BLACK);

        Description description = lineChart.getDescription();
        description.setTextColor(Color.BLACK);

        LineData barData = lineChart.getLineData();
        for (ILineDataSet lineDataSet : barData.getDataSets()) {
            LineDataSet lds = (LineDataSet) lineDataSet;
            lds.setValueTextColor(Color.BLACK);
        }

        Legend legend = lineChart.getLegend();
        legend.setTextColor(Color.BLACK);
    }

    private void setupLineChartDarkMode(LineChart lineChart) {
        XAxis xAxis = lineChart.getXAxis();
        xAxis.setTextColor(Color.WHITE);

        YAxis yAxisLeft = lineChart.getAxisLeft();
        yAxisLeft.setTextColor(Color.WHITE);

        YAxis yAxisRight = lineChart.getAxisRight();
        yAxisRight.setTextColor(Color.WHITE);

        Description description = lineChart.getDescription();
        description.setTextColor(Color.WHITE);

        LineData barData = lineChart.getLineData();
        for (ILineDataSet lineDataSet : barData.getDataSets()) {
            LineDataSet lds = (LineDataSet) lineDataSet;
            lds.setValueTextColor(Color.WHITE);
        }

        Legend legend = lineChart.getLegend();
        legend.setTextColor(Color.WHITE);
    }

    private void setupAvgPinBarChart(ArrayList<BarEntry> avgPinEntries, ArrayList<String> avgPinLabels) {
        BarDataSet dataSet = new BarDataSet(avgPinEntries, getResources().getString(R.string.stat_chrt_avg_pin_bar));
        dataSet.setColor(Color.BLUE);

        BarData data = new BarData(dataSet);
        chrtAvgPin.setData(data);

        XAxis xAxis = chrtAvgPin.getXAxis();
        xAxis.setValueFormatter(new XAxisValueFormatter(avgPinLabels));
        xAxis.setPosition(XAxis.XAxisPosition.BOTTOM);

        Description description = new Description();
        description.setText(getResources().getString(R.string.stat_chrt_avg_pin_description));
        description.setTextSize(10f);
        chrtAvgPin.setDescription(description);

        int nightModeFlags = getResources().getConfiguration().uiMode & Configuration.UI_MODE_NIGHT_MASK;
        switch (nightModeFlags) {
            case Configuration.UI_MODE_NIGHT_YES:
                setupBarChartDarkMode(chrtAvgPin);
                break;
            case Configuration.UI_MODE_NIGHT_NO:
                setupBarChartLightMode(chrtAvgPin);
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


    private void configureAvgOpenFramesChart() {
        chrtAvgOpenFrames = new LineChart(getActivity());
        ctnAvgOpenFrames.addView(chrtAvgOpenFrames);
    }

    private void configureAvgPinChart() {
        chrtAvgPin = new BarChart(getActivity());
        ctnAvgPin.addView(chrtAvgPin);
    }

    private void setupBarChartLightMode(BarChart barChart) {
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

    private void setupBarChartDarkMode(BarChart barChart) {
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
        final Activity parentActivity = getActivity();
        // Compile relevant session per user selection
        sessionList = new ArrayList<>();
        for (BowlingSession session : BowlingData.getInstance().getSessions()) {
            if (session.getDate().isAfter(dateFrom.minusDays(1)) && session.getDate().isBefore(dateTo.plusDays(1))) {
                sessionList.add(session);
            }
        }

        // sort sessions by date
        sessionList.sort(Comparator.comparing(BowlingSession::getDate));

        // Calculate standard KPI
        new Thread(() -> {
            int totalPinFall = 0;
            int totalOpenFrames = 0;
            int totalGames = 0;
            int totalStrikes = 0;
            int totalSpares = 0;
            int totalSplits = 0;
            int totalKillerShots = 0;
            int totalGutter = 0;
            float totalFirstBallAvg = 0;
            float avgOpenFrames = 0;
            float avgPin = 0;
            float avgSpare = 0;
            float avgStrike = 0;
            float avgSplit = 0;
            float percentKillerShot = 0;
            float avgFirstBall = 0;
            float pinsPerSession = 0;
            float gamesPerSession = 0;
            float avgGutter = 0;

            for (BowlingSession session : sessionList) {
                totalPinFall += session.getTotalPinFall();
                totalOpenFrames += session.getOpenFrames();
                totalGames += session.getGameCount();
                totalStrikes += session.getStrikes();
                totalSpares += session.getSpares();
                totalSplits += session.getSplits();
                totalKillerShots += session.getKillerShots();
                totalFirstBallAvg += session.getFirstBallAverage();
                totalGutter += session.getGutter();
                avgPin = (float) totalPinFall / (float) totalGames;
                avgOpenFrames = (float) totalOpenFrames / (float) totalGames;
                avgSpare = (float) totalSpares / (float) totalGames;
                avgStrike = (float) totalStrikes / (float) totalGames;
                avgSplit = (float) totalSplits / (float) totalGames;
                avgGutter = (float) totalGutter / (float) totalGames;
                percentKillerShot = ((float) totalKillerShots / (float) totalSplits) * 100;
            }

            avgFirstBall = totalFirstBallAvg / (float) sessionList.size();
            pinsPerSession = totalPinFall / (float) sessionList.size();
            gamesPerSession = totalGames / (float) sessionList.size();
            float finalAvgPin = avgPin;
            float finalAvgFirstBall = avgFirstBall;
            float finalAvgOpenFrames = avgOpenFrames;
            int finalTotalOpenFrames = totalOpenFrames;
            int finalTotalStrikes = totalStrikes;
            int finalTotalSpares = totalSpares;
            int finalTotalSplits = totalSplits;
            int finalTotalGutter = totalGutter;
            int finalTotalKillerShots = totalKillerShots;
            float finalAvgStrike = avgStrike;
            float finalAvgSpare = avgSpare;
            float finalAvgSplit = avgSplit;
            float finalAvgGutter = avgGutter;
            float finalPercentKillerShot = percentKillerShot;
            int finalTotalPinFall = totalPinFall;
            int finalTotalGames = totalGames;
            float finalPinsPerSession = pinsPerSession;
            float finalGamesPerSession = gamesPerSession;
            int counter = 0;
            for (BowlingSession session : sessionList) {
                for (int res : session.getResults()) {
                    if (res == 300) {
                        counter++;
                    }
                }
            }

            int finalCounter = counter;


            List<BowlingSingleResult> singleResults = new ArrayList<>();
            for (BowlingSession session : sessionList) {
                for (int res : session.getResults()) {
                    singleResults.add(new BowlingSingleResult(res, session.getDate()));
                }
            }
            singleResults.sort(Comparator.comparing(BowlingSingleResult::getResult).reversed());
            List<RankedBowlingSingleResult> rankedBowlingSingleResults = new ArrayList<>();
            for (int i = 0; i < Math.min(singleResults.size(), 10); i++) {
                rankedBowlingSingleResults.add(new RankedBowlingSingleResult(singleResults.get(i), i + 1));
            }
            topSingleViewAdapter = new TopNViewAdapter(rankedBowlingSingleResults);

            List<BowlingSingleResult> sessionResults = new ArrayList<>();
            for (BowlingSession session : sessionList) {
                sessionResults.add(new BowlingSingleResult(Math.round(session.getAverage()), session.getDate()));
            }
            sessionResults.sort(Comparator.comparing(BowlingSingleResult::getResult).reversed());
            List<RankedBowlingSingleResult> rankedBowlingSessionResults = new ArrayList<>();
            for (int i = 0; i < Math.min(sessionResults.size(), 10); i++) {
                rankedBowlingSessionResults.add(new RankedBowlingSingleResult(sessionResults.get(i), i + 1));
            }
            topSessionViewAdapter = new TopNViewAdapter(rankedBowlingSessionResults);

            new Handler(Looper.getMainLooper()).post(() -> {
                if (isAdded() && isResumed()) {
                    Context context = requireContext();
                    lblAvgPin.setText(context.getResources().getString(R.string.stat_kpi_avg_pin, Math.round(finalAvgPin)));
                    lblAvgFirstBall.setText(context.getResources().getString(R.string.stat_kpi_avg_first_ball, finalAvgFirstBall));
                    lblAvgOpenFrames.setText(context.getResources().getString(R.string.stat_kpi_avg_open_frames, finalAvgOpenFrames));
                    lblTotalOpenFrames.setText(context.getResources().getString(R.string.stat_kpi_total_open_frames, finalTotalOpenFrames));
                    lblTotalStrikes.setText(context.getResources().getString(R.string.stat_kpi_total_strikes, finalTotalStrikes));
                    lblTotalSpares.setText(context.getResources().getString(R.string.stat_kpi_total_spares, finalTotalSpares));
                    lblTotalSplits.setText(context.getResources().getString(R.string.stat_kpi_total_splits, finalTotalSplits));
                    lblTotalGutter.setText(context.getResources().getString(R.string.stat_kpi_total_gutter, finalTotalGutter));
                    lblTotalKillerShots.setText(context.getResources().getString(R.string.stat_kpi_total_killer_shots, finalTotalKillerShots));
                    lblAvgStrikes.setText(context.getResources().getString(R.string.stat_kpi_avg_strike, finalAvgStrike));
                    lblAvgSpares.setText(context.getResources().getString(R.string.stat_kpi_avg_spare, finalAvgSpare));
                    lblAvgSplits.setText(context.getResources().getString(R.string.stat_kpi_avg_split, finalAvgSplit));
                    lblAvgGutter.setText(context.getResources().getString(R.string.stat_kpi_avg_gutter, finalAvgGutter));
                    lblAvgKillerShots.setText(context.getResources().getString(R.string.stat_kpi_avg_killer_shot, finalPercentKillerShot));
                    lblGrandTotal.setText(context.getResources().getString(R.string.stat_kpi_grand_total, finalTotalPinFall));
                    lblTotalGames.setText(context.getResources().getString(R.string.stat_kpi_total_games, finalTotalGames));
                    lblAvgPinPerSession.setText(context.getResources().getString(R.string.stat_kpi_pins_per_session, finalPinsPerSession));
                    lblAvgGamesPerSession.setText(context.getResources().getString(R.string.stat_kpi_games_per_session, finalGamesPerSession));
                    lblPerfectGames.setText(context.getResources().getString(R.string.stat_kpi_perfect_games, finalCounter));
                    lvTopSingle.setAdapter(topSingleViewAdapter);
                    lvTopSingle.setLayoutManager(new LinearLayoutManager(requireContext()));
                    lvTopSession.setAdapter(topSessionViewAdapter);
                    lvTopSession.setLayoutManager(new LinearLayoutManager(requireContext()));
                    updateCharts();
                }
            });
        }).start();
    }

    enum DateModifier {
        DATE_TO, DATE_FROM
    }
}