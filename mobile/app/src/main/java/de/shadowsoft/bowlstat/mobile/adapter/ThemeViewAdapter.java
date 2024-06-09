package de.shadowsoft.bowlstat.mobile.adapter;

import android.content.Context;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ArrayAdapter;

import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

import android.view.LayoutInflater;

import de.shadowsoft.bowlstat.mobile.R;
import de.shadowsoft.bowlstat.mobile.config.AppTheme;

public class ThemeViewAdapter extends ArrayAdapter<AppTheme> {

    private Context context;
    private AppTheme[] themes;

    public ThemeViewAdapter(@NonNull Context context, AppTheme[] themes) {
        super(context, R.layout.sp_item_theme, themes);
        this.themes = themes;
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
        View view = inflater.inflate(R.layout.sp_item_theme, parent, false);

        TextView textView = view.findViewById(R.id.liTheme_lblName);
        textView.setText(context.getString(themes[position].toStringId()));

        return view;
    }

}
