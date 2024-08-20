package de.shadowsoft.bowlstat.mobile.adapter;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import java.util.List;

import de.shadowsoft.bowlstat.mobile.R;
import de.shadowsoft.bowlstat.mobile.data.RankedBowlingSingleResult;

public class TopNViewAdapter extends RecyclerView.Adapter<TopNViewAdapter.ViewHolder> {

    private List<RankedBowlingSingleResult> dataList;
    private Context context;

    public TopNViewAdapter(List<RankedBowlingSingleResult> dataList) {
        this.dataList = dataList;
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.lv_item_stat_top_n, parent, false);
        context = parent.getContext();
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        RankedBowlingSingleResult data = dataList.get(position);
        holder.position.setText(String.valueOf(data.getRank()));
        holder.score.setText(String.valueOf(data.getResult()));
        holder.date.setText(data.getDate().toString());
    }

    @Override
    public int getItemCount() {
        return dataList.size();
    }

    static class ViewHolder extends RecyclerView.ViewHolder {
        private final TextView position;
        private final TextView score;
        private final TextView date;

        ViewHolder(View itemView) {
            super(itemView);
            position = itemView.findViewById(R.id.liStatTopN_pos);
            score = itemView.findViewById(R.id.liStatTopN_result);
            date = itemView.findViewById(R.id.liStatTopN_date);
        }
    }
}
