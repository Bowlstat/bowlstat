package de.shadowsoft.bowlstat.mobile.views;

import android.app.AlertDialog;
import android.app.DatePickerDialog;
import android.content.Context;
import android.content.Intent;
import android.os.Bundle;
import android.text.InputType;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageButton;
import android.widget.TextView;

import androidx.activity.OnBackPressedCallback;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneId;
import java.util.Calendar;

import de.shadowsoft.bowlstat.mobile.R;
import de.shadowsoft.bowlstat.mobile.adapter.BowlingSessionResultViewAdapter;
import de.shadowsoft.bowlstat.mobile.config.AppConfigService;
import de.shadowsoft.bowlstat.mobile.data.BowlingData;
import de.shadowsoft.bowlstat.mobile.data.BowlingSession;
import de.shadowsoft.bowlstat.mobile.errorHandling.ErrorBox;
import de.shadowsoft.bowlstat.mobile.tools.IntentData;
import de.shadowsoft.bowlstat.mobile.tools.ShadowDateFormatter;
import de.shadowsoft.bowlstat.mobile.tools.ShadowLog;

public class NewBowlingSessionActivity extends BowlStatBaseActivity {
    final Calendar selectedDate = Calendar.getInstance();
    private TextView lblMode;
    private TextView uuid;
    private EditText txtDate;
    private EditText txtFirstBallAvg;
    private EditText txtStrikes;
    private EditText txtSpares;
    private EditText txtSplits;
    private EditText txtKillerShots;
    private EditText txtGutter;
    private EditText txtOpenFrames;
    private ImageButton btnAddResult;

    private Button btnSave;
    private Button btnCancel;

    private String dialogNumberInputResult;
    private RecyclerView lvResults;
    private LocalDate localDate;

    private BowlingSession session;

    private boolean isEdit;

    private Context context;

    private BowlingSessionResultViewAdapter resultViewAdapter;

    @Override
    public void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        context = this;
        session = (BowlingSession) getIntent().getSerializableExtra(IntentData.SESSION_DATA);
        if (session == null) {
            session = new BowlingSession();
            isEdit = false;
        } else {
            isEdit = true;
        }
        assignViews();
        prepopulateInputFields();
        updateLabel();
        setListeners();
        setOnBackBehaviour();
    }

    private void prepopulateInputFields() {
        if (!isEdit) {
            lblMode.setText(R.string.new_session_mode_lbl_create);
        } else {
            lblMode.setText(R.string.new_session_mode_lbl_edit);
        }
        localDate = session.getDate();
        uuid.setText(session.getId());
        txtFirstBallAvg.setText(String.valueOf(session.getFirstBallAverage()));
        txtOpenFrames.setText(String.valueOf(session.getOpenFrames()));
        txtStrikes.setText(String.valueOf(session.getStrikes()));
        txtSpares.setText(String.valueOf(session.getSpares()));
        txtSplits.setText(String.valueOf(session.getSplits()));
        txtKillerShots.setText(String.valueOf(session.getKillerShots()));
        txtGutter.setText(String.valueOf(session.getGutter()));
        updateLabel();
    }

    private void assignViews() {
        setContentView(R.layout.activity_new_bowling_session);
        txtDate = findViewById(R.id.newSession_txtDate);
        lblMode = findViewById(R.id.newSession_lblMode);
        uuid = findViewById(R.id.newSession_lblId);
        txtFirstBallAvg = findViewById(R.id.newSession_floatFirstBallAvg);
        txtOpenFrames = findViewById(R.id.newSession_intOpenFrames);
        txtStrikes = findViewById(R.id.newSession_intStrikes);
        txtSpares = findViewById(R.id.newSession_intSpares);
        txtSplits = findViewById(R.id.newSession_intSplits);
        txtKillerShots = findViewById(R.id.newSession_intKillerShots);
        txtGutter = findViewById(R.id.newSession_intGutter);
        lvResults = findViewById(R.id.newSession_lvResults);
        btnAddResult = findViewById(R.id.newSession_btnAddResult);
        btnSave = findViewById(R.id.newSession_btnSave);
        btnCancel = findViewById(R.id.newSession_btnCancel);
    }

    private void setListeners() {
        txtDate.setOnClickListener(view -> {
            DatePickerDialog dpd = new DatePickerDialog(NewBowlingSessionActivity.this, prepareCalendarPopup(), selectedDate.get(Calendar.YEAR), selectedDate.get(Calendar.MONTH), selectedDate.get(Calendar.DAY_OF_MONTH));
            dpd.getDatePicker().setFirstDayOfWeek(AppConfigService.getInstance(this.context).getConfig().getFirstDayOfTheWeek());
            dpd.show();
        });
        final Context context = this;


        btnSave.setOnClickListener(v -> {
            try {
                session.setDate(localDate);
                session.setFirstBallAverage(Float.parseFloat(txtFirstBallAvg.getText().toString()));
                session.setOpenFrames(Integer.parseInt(txtOpenFrames.getText().toString()));
                session.setSplits(Integer.parseInt(txtSplits.getText().toString()));
                session.setKillerShots(Integer.parseInt(txtKillerShots.getText().toString()));
                session.setSpares(Integer.parseInt(txtSpares.getText().toString()));
                session.setStrikes(Integer.parseInt(txtStrikes.getText().toString()));
                session.setGutter(Integer.parseInt(txtGutter.getText().toString()));
            } catch (Exception e) {
                Log.e(ShadowLog.LOG_TAG, "Unable to save session!\n" + e.getMessage());
                new ErrorBox(
                        getResources().getString(R.string.err_new_session_save_title),
                        getResources().getString(R.string.err_new_session_save_description, e.getMessage()),
                        context
                ).show();
            }

            try {
                BowlingData.getInstance().saveSession(session);
            } catch (Exception e) {
                new ErrorBox(
                        getResources().getString(R.string.err_new_session_save_title),
                        getResources().getString(R.string.err_new_session_save_description, e.getMessage()),
                        context
                ).show();
            }
            loadMainActivity();

        });
        btnCancel.setOnClickListener(v -> {
            AlertDialog.Builder alert = new AlertDialog.Builder(context);
            alert.setTitle(context.getResources().getString(R.string.dlg_discard_changes_title));
            alert.setMessage(context.getResources().getString(R.string.dlg_discard_changes_description));
            alert.setPositiveButton(android.R.string.ok, (dialog, whichButton) -> loadMainActivity());
            alert.setNegativeButton(android.R.string.cancel, (dialog, whichButton) -> {
            });
            alert.show();

        });

        btnAddResult.setOnClickListener(view ->

        {
            AlertDialog.Builder builder = new AlertDialog.Builder(context);
            builder.setTitle(getResources().getString(R.string.dlg_input_result));
            View viewInflated = LayoutInflater.from(BowlStatActivity.getAppContext()).inflate(R.layout.popup_enter_integer, null, false);
            final EditText input = (EditText) viewInflated.findViewById(R.id.dlg_txt_integer);
//            input.setInputType(InputType.TYPE_CLASS_NUMBER | InputType.TYPE_NUMBER_FLAG_DECIMAL | InputType.TYPE_TEXT_FLAG_NO_SUGGESTIONS);
            builder.setView(viewInflated);
            builder.setPositiveButton(android.R.string.ok, (dialog, which) -> {
                dialog.dismiss();
                try {
                    dialogNumberInputResult = input.getText().toString();
                    try {
                        for (String s : dialogNumberInputResult.split("[^0-9]+")) {
                            if (!s.isEmpty()) {
                                addSessionResult(Integer.parseInt(s));
                            }
                        }
//                        btnAddResult.callOnClick();
                    } catch (NumberFormatException nfe) {
                        if (!dialogNumberInputResult.isEmpty()) {
                            ErrorBox eb = new ErrorBox(getString(R.string.err_invalid_input),
                                    getString(R.string.err_is_not_a_number, dialogNumberInputResult),
                                    context);
                            eb.show();
                            btnAddResult.callOnClick();
                        } else {
                            // Do nothing. Nothing was entered. User obviously intended to close the Dialog with "OK" Button.
                        }
                    }
                } catch (NullPointerException npe) {
                    // Do nothing. Nothing was entered. User obviously intended to close the Dialog with "OK" Button.
                }
            });
            builder.setNegativeButton(android.R.string.cancel, (dialog, which) -> dialog.cancel());
            builder.show();
        });

        resultViewAdapter = new

                BowlingSessionResultViewAdapter(session.getResults());
        lvResults.setAdapter(resultViewAdapter);
        lvResults.setLayoutManager(new LinearLayoutManager(this));
        txtFirstBallAvg.setSelectAllOnFocus(true);
        txtOpenFrames.setSelectAllOnFocus(true);
        txtStrikes.setSelectAllOnFocus(true);
        txtSpares.setSelectAllOnFocus(true);
        txtSplits.setSelectAllOnFocus(true);
        txtKillerShots.setSelectAllOnFocus(true);
        txtGutter.setSelectAllOnFocus(true);
    }

    private void loadMainActivity() {
        Intent intent = new Intent(this, BowlStatActivity.class);
        intent.putExtra(IntentData.MAIN_ACTIVITY_OPEN_TAB_ID, IntentData.MAIN_ACTIVITY_DATA_TAB_ID);
        startActivity(intent);
    }

    @NonNull
    private DatePickerDialog.OnDateSetListener prepareCalendarPopup() {
        DatePickerDialog.OnDateSetListener date = (view, year, month, day) -> {
            selectedDate.set(Calendar.YEAR, year);
            selectedDate.set(Calendar.MONTH, month);
            selectedDate.set(Calendar.DAY_OF_MONTH, day);
            localDate = Instant.ofEpochMilli(selectedDate.getTime().getTime())
                    .atZone(ZoneId.systemDefault())
                    .toLocalDate();
            updateLabel();
        };
        return date;
    }

    private void updateLabel() {

        txtDate.setText(localDate.format(ShadowDateFormatter.format()));
    }

    private void addSessionResult(int result) {
        session.getResults().add(result);
        resultViewAdapter.notifyDataSetChanged();
    }

    private void setOnBackBehaviour() {

        getOnBackPressedDispatcher().addCallback(this, new OnBackPressedCallback(true) {
            @Override
            public void handleOnBackPressed() {
                alertAndDismiss();
            }
        });
    }

    private void alertAndDismiss() {
        AlertDialog.Builder alert = new AlertDialog.Builder(context);
        alert.setTitle(getString(R.string.dlg_discard_changes_title));
        alert.setMessage(getString(R.string.dlg_discard_changes_description));
        alert.setPositiveButton(android.R.string.ok, (dialog, whichButton) -> loadMainActivity());
        alert.setNegativeButton(android.R.string.cancel, (dialog, whichButton) -> {
        });
        alert.show();
    }
}

