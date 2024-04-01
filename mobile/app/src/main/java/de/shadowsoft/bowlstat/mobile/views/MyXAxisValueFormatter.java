package de.shadowsoft.bowlstat.mobile.views;

import com.github.mikephil.charting.components.AxisBase;
import com.github.mikephil.charting.formatter.ValueFormatter;

import java.util.List;

public class MyXAxisValueFormatter extends ValueFormatter {

    private final List<String> labels;

    public MyXAxisValueFormatter(List<String> labels) {
        this.labels = labels;
    }

    @Override
    public String getAxisLabel(float value, AxisBase axis) {
        // Überprüfe, ob der Index innerhalb des Bereichs der Labels liegt
        int index = (int) value;
        if (index >= 0 && index < labels.size()) {
            // Gib das entsprechende Datum als Label zurück
            return labels.get(index);
        }
        return ""; // Wenn der Index außerhalb des Bereichs liegt, gib einen leeren String zurück
    }
}
