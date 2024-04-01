package de.shadowsoft.bowlstat.mobile.views;

import android.graphics.Color;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.FrameLayout;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;

import com.github.mikephil.charting.charts.BarChart;
import com.github.mikephil.charting.components.XAxis;
import com.github.mikephil.charting.data.BarData;
import com.github.mikephil.charting.data.BarDataSet;
import com.github.mikephil.charting.data.BarEntry;

import org.w3c.dom.Text;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

import de.shadowsoft.bowlstat.mobile.R;
import de.shadowsoft.bowlstat.mobile.data.BowlingData;
import de.shadowsoft.bowlstat.mobile.data.BowlingSession;

public class StatisticsFragment extends Fragment {
    private FrameLayout ctnAvgPing;
    private List<BowlingSession> sessionList;

    private LocalDate dateFrom;
    private LocalDate dateTo;

    private BarChart chrtAvgPin;

    private TextView lblAvgPin;
    private TextView lblAvgFirstBall;
    private TextView lblAvgSpares;
    private TextView lblAvgStrikes;
    private TextView lblAvgSplits;
    private TextView lblAvgKillerShots;
    private TextView lblGrandTotal;
    private TextView lblTotalGames;


    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        View rootView = inflater.inflate(R.layout.fm_statistics, container, false);
        dateFrom = LocalDate.now().minusMonths(3);
        dateTo = LocalDate.now();
        initializeView(rootView);
        updateStats();
        configureAvgPinChart();
        return rootView;
    }

    private void initializeView(View rootView) {
        ctnAvgPing = rootView.findViewById(R.id.tabStat_chrtAvgPin);
        lblAvgPin = rootView.findViewById(R.id.tabStat_lblAvgPin);
        lblAvgFirstBall = rootView.findViewById(R.id.tabStat_lblAvgFirstBall);
        lblAvgSpares = rootView.findViewById(R.id.tabStat_lblAvgSpare);
        lblAvgStrikes = rootView.findViewById(R.id.tabStat_lblAvgStrike);
        lblAvgSplits = rootView.findViewById(R.id.tabStat_lblAvgSplit);
        lblAvgKillerShots = rootView.findViewById(R.id.tabStat_lblAvgKillerShot);
        lblGrandTotal = rootView.findViewById(R.id.tabStat_lblGrandTotal);
        lblTotalGames = rootView.findViewById(R.id.tabStat_lblTotalGames);
    }

    private void configureAvgPinChart() {
        chrtAvgPin = new BarChart(getActivity());
//        FrameLayout.LayoutParams params = new FrameLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT);

        ctnAvgPing.addView(chrtAvgPin);

        ArrayList<BarEntry> entries = new ArrayList<>();
        ArrayList<String> labels = new ArrayList<>();
        dateFrom = LocalDate.now().minusMonths(3);
        dateTo = LocalDate.now();
        updateStats();
        for (int i = 0; i < sessionList.size(); i++) {
            BowlingSession session = sessionList.get(i);
            entries.add(new BarEntry(i, session.getAverage()));
            labels.add(session.getDate().toString());
        }

        BarDataSet dataSet = new BarDataSet(entries, "Average");
        dataSet.setColor(Color.BLUE);


        BarData data = new BarData(dataSet);
        chrtAvgPin.setData(data);

        XAxis xAxis = chrtAvgPin.getXAxis();
        xAxis.setValueFormatter(new MyXAxisValueFormatter(labels));
        xAxis.setPosition(XAxis.XAxisPosition.BOTTOM);

        chrtAvgPin.invalidate();
    }

    private void updateStats() {

        int totalPinFall = 0;
        int totalGames = 0;
        int totalStrikes = 0;
        int totalSpares = 0;
        int totalSplits = 0;
        int totalKillerShots = 0;
        float totalFirstBallAvg = 0;
        float avgPin = 0;
        float avgSpare = 0;
        float avgStrike = 0;
        float avgSplit = 0;
        float avgKillerShot = 0;
        float avgFirstBall = 0;

        sessionList = new ArrayList<>();
        for (BowlingSession session : BowlingData.getInstance().getSessions()) {
            if (session.getDate().isAfter(dateFrom) && session.getDate().isBefore(dateTo)) {
                totalPinFall += session.getTotalPinFall();
                totalGames += session.getGameCount();
                totalStrikes += session.getStrikes();
                totalSpares += session.getSpares();
                totalSplits += session.getSplits();
                totalKillerShots += session.getKillerShots();
                totalFirstBallAvg += session.getFirstBallAverage();
                avgPin = (float) totalPinFall / (float) totalGames;
                avgSpare = (float) totalSpares / (float) totalGames;
                avgStrike = (float) totalStrikes / (float) totalGames;
                avgSplit = (float) totalSplits / (float) totalGames;
                avgKillerShot = (float) totalKillerShots / (float) totalGames;
                sessionList.add(session);
            }
        }
        avgFirstBall = totalFirstBallAvg / (float) sessionList.size();
        lblAvgPin.setText(getResources().getString(R.string.stat_kpi_avg_pin, Math.round(avgPin)));
        lblAvgFirstBall.setText(getResources().getString(R.string.stat_kpi_avg_first_ball, avgFirstBall));
        lblAvgStrikes.setText(getResources().getString(R.string.stat_kpi_avg_strike, avgStrike));
        lblAvgSpares.setText(getResources().getString(R.string.stat_kpi_avg_spare, avgSpare));
        lblAvgSplits.setText(getResources().getString(R.string.stat_kpi_avg_split, avgSplit));
        lblAvgKillerShots.setText(getResources().getString(R.string.stat_kpi_avg_killer_shot, avgKillerShot));
        lblGrandTotal.setText(getResources().getString(R.string.stat_kpi_grand_total, totalPinFall));
        lblTotalGames.setText(getResources().getString(R.string.stat_kpi_total_games, totalGames));
    }
}