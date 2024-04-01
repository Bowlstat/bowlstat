package de.shadowsoft.bowlstat.mobile.adapter;


import android.app.AlertDialog;
import android.content.Context;
import android.content.DialogInterface;
import android.content.Intent;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageButton;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import java.io.IOException;
import java.util.List;

import de.shadowsoft.bowlstat.mobile.R;
import de.shadowsoft.bowlstat.mobile.data.BowlingData;
import de.shadowsoft.bowlstat.mobile.data.BowlingSession;
import de.shadowsoft.bowlstat.mobile.errorHandling.ErrorBox;
import de.shadowsoft.bowlstat.mobile.tools.IntentData;
import de.shadowsoft.bowlstat.mobile.tools.ShadowDateFormatter;
import de.shadowsoft.bowlstat.mobile.views.BowlStat;
import de.shadowsoft.bowlstat.mobile.views.NewBowlingSessionActivity;

public class BowlingSessionDataViewAdapter extends RecyclerView.Adapter<BowlingSessionDataViewAdapter.ViewHolder> {

    private final List<BowlingSession> bowlingSessions;
    private Context context;

    public BowlingSessionDataViewAdapter(List<BowlingSession> bowlingSessions) {
        this.bowlingSessions = bowlingSessions;
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.lv_item_bowling_session, parent, false);
        context = parent.getContext();

        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        BowlingSession session = bowlingSessions.get(position);
        holder.dateTextView.setText(session.getDate().toString());
        holder.avgScoreView.setText(BowlStat.getAppContext().getResources().getString(R.string.li_bowling_session_avg, Math.round(session.getAverage())));
        holder.gameCountView.setText(BowlStat.getAppContext().getResources().getString(R.string.li_bowling_session_game_count, session.getResults().size()));
        addEvents(holder, session);

    }

    private void addEvents(@NonNull ViewHolder holder, BowlingSession session) {
        holder.btnEdit.setOnClickListener(v -> {
            Intent intent = new Intent(context, NewBowlingSessionActivity.class);
            intent.putExtra(IntentData.SESSION_DATA, session);
            context.startActivity(intent);
        });

        holder.btnDelete.setOnClickListener(v -> {
            AlertDialog.Builder alert = new AlertDialog.Builder(context);
            alert.setTitle(context.getResources().getString(R.string.dlg_delete_session_title));
            alert.setMessage(context.getResources().getString(R.string.dlg_delete_session_description, session.getDate().format(ShadowDateFormatter.format()), session.getGameCount(), session.getTotalPinFall(), Math.round(session.getAverage())));
            alert.setPositiveButton(android.R.string.ok, (dialog, whichButton) -> removeItem(session));
            alert.setNegativeButton(android.R.string.cancel, (dialog, whichButton) -> {
            });
            alert.show();

        });

    }

    private void removeItem(BowlingSession session) {
        try {
            BowlingData.getInstance().removeSession(session);
        } catch (IOException e) {
            new ErrorBox(
                    context.getString(R.string.err_unable_to_persist_data_title),
                    context.getString(R.string.err_unable_to_persist_data_description),
                    context
            ).show();
        }
        notifyDataSetChanged();
    }

    @Override
    public int getItemCount() {
        return bowlingSessions.size();
    }

    public static class ViewHolder extends RecyclerView.ViewHolder {
        TextView dateTextView;
        TextView avgScoreView;
        TextView gameCountView;
        ImageButton btnEdit;
        ImageButton btnDelete;

        public ViewHolder(@NonNull View itemView) {
            super(itemView);
            dateTextView = itemView.findViewById(R.id.liBowlingSession_date);
            avgScoreView = itemView.findViewById(R.id.liBowlingSession_avg);
            gameCountView = itemView.findViewById(R.id.liBowlingSession_gameCount);
            btnEdit = itemView.findViewById(R.id.liBowlingSession_btnEdit);
            btnDelete = itemView.findViewById(R.id.liBowlingSession_btnDelete);
        }
    }
}

