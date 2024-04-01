package de.shadowsoft.bowlstat.mobile.views;

import android.graphics.Color;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.FrameLayout;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;

import com.github.mikephil.charting.charts.BarChart;
import com.github.mikephil.charting.components.XAxis;
import com.github.mikephil.charting.data.BarData;
import com.github.mikephil.charting.data.BarDataSet;
import com.github.mikephil.charting.data.BarEntry;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

import de.shadowsoft.bowlstat.mobile.R;
import de.shadowsoft.bowlstat.mobile.data.BowlingData;
import de.shadowsoft.bowlstat.mobile.data.BowlingSession;

public class StatisticsFragment extends Fragment {
    private FrameLayout chartContainer;
    private List<BowlingSession> sessionList;

    private LocalDate dateFrom;
    private LocalDate dateTo;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
//        return inflater.inflate(R.layout.fm_statistics, container, false);
        View rootView = inflater.inflate(R.layout.fm_statistics, container, false);

        chartContainer = rootView.findViewById(R.id.chart_container);

        BarChart barChart = new BarChart(getActivity());
        FrameLayout.LayoutParams params = new FrameLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT);

        chartContainer.addView(barChart);

        ArrayList<BarEntry> entries = new ArrayList<>();
        ArrayList<String> labels = new ArrayList<>();
        dateFrom = LocalDate.now().minusMonths(3);
        dateTo = LocalDate.now();
        sessionList = new ArrayList<>();
        for (BowlingSession session : BowlingData.getInstance().getSessions()) {
            if (session.getDate().isAfter(dateFrom) && session.getDate().isBefore(dateTo)) {
                sessionList.add(session);
            }
        }
        for (int i = 0; i < sessionList.size(); i++) {
            BowlingSession session = sessionList.get(i);
            entries.add(new BarEntry(i, session.getAverage()));
            labels.add(session.getDate().toString());
        }

        BarDataSet dataSet = new BarDataSet(entries, "Average");
        dataSet.setColor(Color.BLUE);


        BarData data = new BarData(dataSet);
        barChart.setData(data);

        XAxis xAxis = barChart.getXAxis();
        xAxis.setValueFormatter(new MyXAxisValueFormatter(labels));
        xAxis.setPosition(XAxis.XAxisPosition.BOTTOM);

        barChart.invalidate();

        return rootView;
    }
}