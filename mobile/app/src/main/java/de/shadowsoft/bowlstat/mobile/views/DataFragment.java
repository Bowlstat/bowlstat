package de.shadowsoft.bowlstat.mobile.views;

import android.content.Intent;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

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
        btnAddNewSession.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                openNewBowlingSessionActivity();
            }
        });

        return view;
    }

    private void openNewBowlingSessionActivity() {
        Intent intent = new Intent(getActivity(), NewBowlingSessionActivity.class);
        startActivity(intent);
    }


    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        // Initialisiere deine Datenquelle
        bowlingSessions = BowlingData.getInstance().getSessions();
        // Füge Daten hinzu (Beispiel)

        // Setup des RecyclerView
        recyclerView = view.findViewById(R.id.tabData_lvSessions);
        recyclerView.setLayoutManager(new LinearLayoutManager(getContext()));
        recyclerViewAdapter = new BowlingSessionDataViewAdapter(bowlingSessions);
        recyclerView.setAdapter(recyclerViewAdapter);

        // Hier kannst du den RecyclerView füllen lassen, entweder direkt oder im Hintergrund
        fillRecyclerViewInBackground(); // Wenn du Daten asynchron lädst
    }


    private void fillRecyclerViewInBackground() {
        Executor backgroundExecutor = Executors.newSingleThreadExecutor();
        Handler mainThreadHandler = new Handler(Looper.getMainLooper());

        backgroundExecutor.execute(() -> {
            // Simuliere eine Hintergrundaufgabe, z.B. das Laden von Daten
            // Beispiel: bowlingSessions.add(new BowlingSession("2024-04-01", 150));

            // Nachdem deine Daten geladen wurden, aktualisiere den RecyclerView im Hauptthread
            mainThreadHandler.post(() -> {
                // Stelle sicher, dass du Änderungen an der UI hier durchführst
                recyclerViewAdapter.notifyDataSetChanged();
            });
        });
    }
}
