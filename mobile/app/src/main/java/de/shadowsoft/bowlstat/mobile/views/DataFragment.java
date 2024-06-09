package de.shadowsoft.bowlstat.mobile.views;

import android.content.Intent;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import androidx.activity.OnBackPressedCallback;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import java.util.List;
import java.util.concurrent.Executor;
import java.util.concurrent.Executors;

import android.os.Handler;
import android.os.Looper;
import android.widget.Button;

import de.shadowsoft.bowlstat.mobile.R;
import de.shadowsoft.bowlstat.mobile.adapter.BowlingSessionDataViewAdapter;
import de.shadowsoft.bowlstat.mobile.data.BowlingData;
import de.shadowsoft.bowlstat.mobile.data.BowlingSession;

public class DataFragment extends Fragment {
    private RecyclerView recyclerView;
    private BowlingSessionDataViewAdapter recyclerViewAdapter;
    private List<BowlingSession> bowlingSessions;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {

        View view = inflater.inflate(R.layout.fm_data, container, false);
        Button btnAddNewSession = view.findViewById(R.id.tabData_btnAddNewSession);
        btnAddNewSession.setOnClickListener(v -> openNewBowlingSessionActivity());
        return view;
    }

    private void openNewBowlingSessionActivity() {
        Intent intent = new Intent(getActivity(), NewBowlingSessionActivity.class);
        startActivity(intent);
    }


    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        bowlingSessions = BowlingData.getInstance().getSessions();

        recyclerView = view.findViewById(R.id.tabData_lvSessions);
        recyclerView.setLayoutManager(new LinearLayoutManager(getContext()));
        recyclerViewAdapter = new BowlingSessionDataViewAdapter(bowlingSessions);
        recyclerView.setAdapter(recyclerViewAdapter);
        fillRecyclerViewInBackground();
    }


    private void fillRecyclerViewInBackground() {
        Executor backgroundExecutor = Executors.newSingleThreadExecutor();
        Handler mainThreadHandler = new Handler(Looper.getMainLooper());

        backgroundExecutor.execute(() -> {
            mainThreadHandler.post(() -> {
                refreshRecycler();
            });
        });
    }

    public void refreshRecycler() {
        recyclerViewAdapter.notifyDataSetChanged();
    }
}
