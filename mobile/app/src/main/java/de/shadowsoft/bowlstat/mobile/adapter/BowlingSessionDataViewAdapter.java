package de.shadowsoft.bowlstat.mobile.adapter;


import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import java.util.ArrayList;
import java.util.List;

import de.shadowsoft.bowlstat.mobile.R;
import de.shadowsoft.bowlstat.mobile.data.BowlingSession;
import de.shadowsoft.bowlstat.mobile.views.BowlStat;

public class BowlingSessionDataViewAdapter extends RecyclerView.Adapter<BowlingSessionDataViewAdapter.ViewHolder> {

    private List<BowlingSession> bowlingSessions;

    public BowlingSessionDataViewAdapter(List<BowlingSession> bowlingSessions) {
        this.bowlingSessions = bowlingSessions;
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.lv_item_bowling_session, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        BowlingSession session = bowlingSessions.get(position);
        int total = 0;
        float avg = 0;
        if (!session.getResults().isEmpty()) {
            for (int val : session.getResults()) {
                total += val;
            }
            avg = (float) total / session.getResults().size();
        }
        holder.dateTextView.setText(session.getDate().toString());
        holder.avgScoreView.setText(BowlStat.getAppContext().getResources().getString(R.string.li_bowling_session_avg, Math.round(avg)));
        holder.gameCountView.setText(BowlStat.getAppContext().getResources().getString(R.string.li_bowling_session_game_count, session.getResults().size()));
    }

    @Override
    public int getItemCount() {
        return bowlingSessions.size();
    }

    public static class ViewHolder extends RecyclerView.ViewHolder {
        TextView dateTextView;
        TextView avgScoreView;
        TextView gameCountView;

        public ViewHolder(@NonNull View itemView) {
            super(itemView);
            dateTextView = itemView.findViewById(R.id.liBowlingSession_date);
            avgScoreView = itemView.findViewById(R.id.liBowlingSession_avg);
            gameCountView = itemView.findViewById(R.id.liBowlingSession_gameCount);
        }
    }
}

