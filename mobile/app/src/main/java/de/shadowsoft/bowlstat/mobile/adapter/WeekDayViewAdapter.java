package de.shadowsoft.bowlstat.mobile.adapter;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ArrayAdapter;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

import java.util.Calendar;

import de.shadowsoft.bowlstat.mobile.R;

public class WeekDayViewAdapter extends ArrayAdapter<Integer> {

    private Context context;
    private Integer[] daysOfWeek;

    public WeekDayViewAdapter(@NonNull Context context, Integer[] daysOfWeek) {
        super(context, R.layout.sp_item_locale, daysOfWeek);
        this.daysOfWeek = daysOfWeek;
        this.context = context;
    }

    public View getView(int position, @Nullable View convertView, @NonNull ViewGroup parent) {
        return createItemView(position, convertView, parent);
    }

    @Override
    public View getDropDownView(int position, @Nullable View convertView, @NonNull ViewGroup parent) {
        return createItemView(position, convertView, parent);
    }

    private View createItemView(int position, View convertView, ViewGroup parent) {
        LayoutInflater inflater = LayoutInflater.from(context);
        View view = inflater.inflate(R.layout.sp_item_locale, parent, false);

        TextView textView = view.findViewById(R.id.liLocale_lblName);
        textView.setText(getWeekdayNameFromInteger(daysOfWeek[position]));

        return view;
    }

    private String getWeekdayNameFromInteger(int weekday) {
        switch (weekday) {
            case Calendar.MONDAY:
                return context.getString(R.string.lbl_monday);
            case Calendar.TUESDAY:
                return context.getString(R.string.lbl_tuesday);
            case Calendar.WEDNESDAY:
                return context.getString(R.string.lbl_wednesday);
            case Calendar.THURSDAY:
                return context.getString(R.string.lbl_thursday);
            case Calendar.FRIDAY:
                return context.getString(R.string.lbl_friday);
            case Calendar.SATURDAY:
                return context.getString(R.string.lbl_saturday);
            case Calendar.SUNDAY:
            default:
                return context.getString(R.string.lbl_sunday);
        }
    }

    public int getWeekday(int position) {
        try {
            return daysOfWeek[position];
        } catch (NullPointerException | IndexOutOfBoundsException e) {
            return 1;
        }
    }

}
