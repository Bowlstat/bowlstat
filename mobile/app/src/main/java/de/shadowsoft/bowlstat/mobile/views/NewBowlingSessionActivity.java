package de.shadowsoft.bowlstat.mobile.views;

import android.app.DatePickerDialog;
import android.os.Bundle;
import android.view.View;
import android.widget.DatePicker;
import android.widget.EditText;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.RecyclerView;

import java.text.SimpleDateFormat;
import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.time.format.FormatStyle;
import java.util.Calendar;

import de.shadowsoft.bowlstat.mobile.R;
import de.shadowsoft.bowlstat.mobile.data.BowlingSession;

public class NewBowlingSessionActivity extends AppCompatActivity {
    final Calendar myCalendar = Calendar.getInstance();
    private TextView lblMode;
    private TextView uuid;
    private EditText txtDate;
    private EditText txtFirstBallAvg;
    private EditText txtStrikes;
    private EditText txtSpares;
    private EditText txtSplits;
    private EditText txtKillerShots;
    private RecyclerView lvResults;
    private LocalDate localDate;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_new_bowling_session);
        BowlingSession session = (BowlingSession) getIntent().getSerializableExtra("sessionData");

        txtDate = findViewById(R.id.newSession_txtDate);
        lblMode = findViewById(R.id.newSession_lblMode);
        uuid = findViewById(R.id.newSession_lblId);
        txtFirstBallAvg = findViewById(R.id.newSession_floatFirstBallAvg);
        txtStrikes = findViewById(R.id.newSession_intStrikes);
        txtSpares = findViewById(R.id.newSession_intSpares);
        txtSplits = findViewById(R.id.newSession_intSplits);
        txtKillerShots = findViewById(R.id.newSession_intKillerShots);
        lvResults = findViewById(R.id.newSession_lvResults);
        if (session == null) {
            session = new BowlingSession();
            lblMode.setText(R.string.new_session_mode_lbl_create);
        } else {
            lblMode.setText(R.string.new_session_mode_lbl_edit);
        }
        localDate = session.getDate();
        uuid.setText(session.getId());
        txtFirstBallAvg.setText(String.valueOf(session.getFirstBallAverage()));
        txtStrikes.setText(String.valueOf(session.getStrikes()));
        txtSpares.setText(String.valueOf(session.getSpares()));
        txtSplits.setText(String.valueOf(session.getSplits()));
        txtKillerShots.setText(String.valueOf(session.getKillerShots()));
        updateLabel();


        DatePickerDialog.OnDateSetListener date = new DatePickerDialog.OnDateSetListener() {
            @Override
            public void onDateSet(DatePicker view, int year, int month, int day) {
                myCalendar.set(Calendar.YEAR, year);
                myCalendar.set(Calendar.MONTH, month);
                myCalendar.set(Calendar.DAY_OF_MONTH, day);
                localDate = Instant.ofEpochMilli(myCalendar.getTime().getTime())
                        .atZone(ZoneId.systemDefault())
                        .toLocalDate();
                updateLabel();
            }
        };
        txtDate.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                new DatePickerDialog(NewBowlingSessionActivity.this, date, myCalendar.get(Calendar.YEAR), myCalendar.get(Calendar.MONTH), myCalendar.get(Calendar.DAY_OF_MONTH)).show();
            }
        });
    }

    private void updateLabel() {
        DateTimeFormatter dateFormatter = DateTimeFormatter.ofLocalizedDate(FormatStyle.SHORT);
        txtDate.setText(localDate.format(dateFormatter));
    }
}

