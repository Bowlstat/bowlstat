package de.shadowsoft.bowlstat.mobile.adapter;


import android.app.AlertDialog;
import android.content.Context;
import android.content.DialogInterface;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import android.widget.ImageButton;
import android.widget.TextView;

import java.util.List;

import de.shadowsoft.bowlstat.mobile.R;
import de.shadowsoft.bowlstat.mobile.data.BowlingData;
import de.shadowsoft.bowlstat.mobile.tools.ShadowDateFormatter;

public class BowlingSessionResultViewAdapter extends RecyclerView.Adapter<BowlingSessionResultViewAdapter.ViewHolder> {

    private List<Integer> dataList;
    private Context context;

    public BowlingSessionResultViewAdapter(List<Integer> dataList) {
        this.dataList = dataList;
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.lv_item_result_list, parent, false);
        context = parent.getContext();
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        int data = dataList.get(holder.getAdapterPosition());
        holder.textView.setText(String.valueOf(data));
        holder.btnDelete.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                AlertDialog.Builder alert = new AlertDialog.Builder(context);
                alert.setTitle(context.getResources().getString(R.string.dlg_delete_result_title));
                alert.setMessage(context.getResources().getString(R.string.dlg_delete_result_description,
                        data)
                );

                alert.setPositiveButton(android.R.string.ok, new DialogInterface.OnClickListener() {
                    public void onClick(DialogInterface dialog, int whichButton) {
                        dataList.remove(holder.getAdapterPosition());
                        notifyDataSetChanged();
                    }
                });

                alert.setNegativeButton(android.R.string.cancel, new DialogInterface.OnClickListener() {
                    public void onClick(DialogInterface dialog, int whichButton) {
                        // Do nothing
                    }
                });
                alert.show();
            }
        });
    }

    @Override
    public int getItemCount() {
        return dataList.size();
    }

    static class ViewHolder extends RecyclerView.ViewHolder {
        private final TextView textView;
        private final ImageButton btnDelete;

        ViewHolder(View itemView) {
            super(itemView);
            textView = itemView.findViewById(R.id.liResultList_result);
            btnDelete = itemView.findViewById(R.id.liResultList_btnDelete);
        }
    }
}
