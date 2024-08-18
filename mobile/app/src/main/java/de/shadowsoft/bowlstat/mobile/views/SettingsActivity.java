package de.shadowsoft.bowlstat.mobile.views;

import android.Manifest;
import android.app.Activity;
import android.app.AlertDialog;
import android.content.ContentResolver;
import android.content.ContentValues;
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.content.pm.PackageManager;
import android.net.Uri;
import android.os.Build;
import android.os.Bundle;
import android.os.Environment;
import android.os.FileUtils;
import android.provider.MediaStore;
import android.view.View;
import android.widget.AdapterView;
import android.widget.Button;
import android.widget.Spinner;
import android.widget.Toast;

import androidx.activity.OnBackPressedCallback;
import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.annotation.RequiresApi;
import androidx.appcompat.app.AppCompatDelegate;
import androidx.core.app.ActivityCompat;
import androidx.core.content.ContextCompat;

import com.google.gson.Gson;

import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.Date;
import java.util.List;

import de.shadowsoft.bowlstat.mobile.R;
import de.shadowsoft.bowlstat.mobile.adapter.ThemeViewAdapter;
import de.shadowsoft.bowlstat.mobile.adapter.WeekDayViewAdapter;
import de.shadowsoft.bowlstat.mobile.config.AppConfig;
import de.shadowsoft.bowlstat.mobile.config.AppConfigService;
import de.shadowsoft.bowlstat.mobile.config.AppTheme;
import de.shadowsoft.bowlstat.mobile.data.BowlingData;
import de.shadowsoft.bowlstat.mobile.data.BowlingDataImportExportService;
import de.shadowsoft.bowlstat.mobile.data.BowlingDataSerializerMode;
import de.shadowsoft.bowlstat.mobile.data.BowlingDataService;
import de.shadowsoft.bowlstat.mobile.data.BowlingSession;
import de.shadowsoft.bowlstat.mobile.errorHandling.ErrorBox;
import de.shadowsoft.bowlstat.mobile.exception.DataLoadingException;
import de.shadowsoft.bowlstat.mobile.tools.FileTool;
import de.shadowsoft.bowlstat.mobile.tools.IntentData;

public class SettingsActivity extends BowlStatBaseActivity {

    private Button btnApply;
    private Button btnCancel;
    private Button btnExport;
    private Button btnImport;
    private Spinner spTheme;
    private Spinner spFdow;

    private ThemeViewAdapter themeViewAdapter;
    private WeekDayViewAdapter weekDayViewAdapter;

    private AppTheme selectedAppTheme;
    private int selectedFirstDayOfWeek;
    private Context context;


    private ActivityResultLauncher<Intent> filePickerLauncher;

    @Override
    public void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        context = this;
//        AppConfigService.lastAppContext = context;
        assignViews();


        installListeners();
        updateSettingsView();
        setOnBackBehaviour();
    }

    private void updateSettingsView() {
        AppConfig config = AppConfigService.getInstance(this.context).getConfig();
        selectedAppTheme = config.getTheme();
        selectedFirstDayOfWeek = config.getFirstDayOfTheWeek();
        if (selectedAppTheme != null) {
            spTheme.setSelection(themeViewAdapter.getPosition(selectedAppTheme));
        }

        spFdow.setSelection(weekDayViewAdapter.getPosition(selectedFirstDayOfWeek));

    }

    private void installListeners() {
        AppTheme[] items = {AppTheme.DARK, AppTheme.LIGHT, AppTheme.SYSTEM};
        Integer[] daysOfWeek = {Calendar.MONDAY, Calendar.TUESDAY, Calendar.WEDNESDAY, Calendar.THURSDAY, Calendar.FRIDAY, Calendar.SATURDAY, Calendar.SUNDAY};
        themeViewAdapter = new ThemeViewAdapter(this, items);
        weekDayViewAdapter = new WeekDayViewAdapter(this, daysOfWeek);
        spTheme.setAdapter(themeViewAdapter);
        spTheme.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {
                selectedAppTheme = (AppTheme) parent.getItemAtPosition(position);
            }

            @Override
            public void onNothingSelected(AdapterView<?> parent) {
                // Do nothing
            }
        });
        spFdow.setAdapter(weekDayViewAdapter);
        spFdow.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {
                selectedFirstDayOfWeek = weekDayViewAdapter.getWeekday(position);
            }

            @Override
            public void onNothingSelected(AdapterView<?> parent) {
                // Do nothing
            }
        });
        btnApply.setOnClickListener(v -> {
            AppConfig config = AppConfigService.getInstance(this.context).getConfig();
            config.setTheme(selectedAppTheme);
            config.setFirstDayOfTheWeek(selectedFirstDayOfWeek);
            int themeMode = getSelectedTheme(selectedAppTheme);
            AppCompatDelegate.setDefaultNightMode(themeMode);

            SharedPreferences.Editor editor = getSharedPreferences("settings", MODE_PRIVATE).edit();
            editor.putInt("theme", themeMode);
            editor.apply();
            recreate();
            try {
                AppConfigService.getInstance(this.context).saveData();
                loadMainActivity();
            } catch (IOException e) {
                new ErrorBox(
                        getString(R.string.err_unable_to_persist_data_title),
                        getString(R.string.err_unable_to_persist_data_description),
                        context
                ).show();
            }
        });

        btnCancel.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                loadMainActivity();
            }
        });
        btnExport.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                btnExport.setEnabled(false);
                BowlingDataImportExportService bdies = new BowlingDataImportExportService();
                Gson gson = bdies.getGson();
                String json = gson.toJson(BowlingData.getInstance().getSessions());
                byte[] fileData = json.getBytes();
                String dateString = new SimpleDateFormat("yyyy-MM-dd_H-m-s").format(new Date());
                String fileName = String.format("BowlStat_Export_%s.json", dateString);
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                    // For Android 10 and above
                    saveFileToDownloadsScopedStorage(context, fileData, fileName);
                } else {
                    // For Android 9 and below
                    if (ContextCompat.checkSelfPermission(context, Manifest.permission.WRITE_EXTERNAL_STORAGE) == PackageManager.PERMISSION_GRANTED) {
                        saveFileToDownloadsLegacy(context, fileData, fileName);
                    } else {
                        // Request the permission if it's not already granted
                        ActivityCompat.requestPermissions((Activity) context, new String[]{Manifest.permission.WRITE_EXTERNAL_STORAGE}, 1);
                    }
                }
            }
        });

        btnImport.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                openFileSelector();
            }
        });

        filePickerLauncher = registerForActivityResult(
                new ActivityResultContracts.StartActivityForResult(),
                result -> {
//                    AppConfigService.lastAppContext = this.context;
                    if (result.getResultCode() == RESULT_OK && result.getData() != null) {
                        Uri selectedFileUri = result.getData().getData();
                        if (selectedFileUri != null) {
                            try {
//                                final File file = FileTool.getFileFromUri(this.context, selectedFileUri);
//                                final File file = new File(selectedFileUri.getPath());
                                File file = FileTool.getFileFromUri(this, selectedFileUri);
                                final BowlingDataService bds = new BowlingDataSerializerMode().getDataService();
                                final List<BowlingSession> sessions = bds.getData(file);
                                AlertDialog.Builder alert = new AlertDialog.Builder(context);
                                alert.setTitle(context.getResources().getString(R.string.dlg_import_data_title));
                                alert.setMessage(context.getResources().getString(R.string.dlg_import_data_description));
                                alert.setPositiveButton(context.getResources().getString(R.string.dlg_import_data_btn_merge), (dialog, whichButton) -> {
                                            BowlingData.getInstance().getSessions().addAll(sessions);
                                            try {
                                                BowlingData.getInstance().save();
                                            } catch (IOException e) {
                                                throw new RuntimeException(e);
                                            }
                                        }
                                );
                                alert.setNegativeButton(context.getResources().getString(R.string.dlg_import_data_btn_replace), (dialog, whichButton) -> {
                                    BowlingData.getInstance().getSessions().clear();
                                    BowlingData.getInstance().getSessions().addAll(sessions);
                                    try {
                                        BowlingData.getInstance().save();
                                    } catch (IOException e) {
                                        throw new RuntimeException(e);
                                    }

                                });
                                alert.setNeutralButton(android.R.string.cancel, (dialog, whichButton) -> {
                                });
                                alert.show();
                            } catch (DataLoadingException | IOException e) {
                                throw new RuntimeException(e);
                            }
                        }
                    }
                }
        );
    }

    private void openFileSelector() {
        Intent intent = new Intent(Intent.ACTION_GET_CONTENT);
        intent.setType("*/*"); // Optional: you can set a specific type e.g. "image/*" for images
        filePickerLauncher.launch(intent);
    }


    @RequiresApi(api = Build.VERSION_CODES.Q)
    private void saveFileToDownloadsScopedStorage(Context context, byte[] fileData, String fileName) {
        ContentValues values = new ContentValues();
        values.put(MediaStore.Downloads.DISPLAY_NAME, fileName);
        values.put(MediaStore.Downloads.MIME_TYPE, "application/octet-stream");
        values.put(MediaStore.Downloads.RELATIVE_PATH, Environment.DIRECTORY_DOWNLOADS);

        Uri uri = context.getContentResolver().insert(MediaStore.Downloads.EXTERNAL_CONTENT_URI, values);

        try (OutputStream out = context.getContentResolver().openOutputStream(uri)) {
            if (out != null) {
                out.write(fileData);
                Toast.makeText(context, getText(R.string.toast_export_save_success), Toast.LENGTH_SHORT).show();
            }
        } catch (IOException e) {
            e.printStackTrace();
            Toast.makeText(context, getText(R.string.toast_export_save_failed), Toast.LENGTH_SHORT).show();
        }
    }

    private void saveFileToDownloadsLegacy(Context context, byte[] fileData, String fileName) {
        File downloadsDir = Environment.getExternalStoragePublicDirectory(Environment.DIRECTORY_DOWNLOADS);
        File file = new File(downloadsDir, fileName);

        try (FileOutputStream out = new FileOutputStream(file)) {
            out.write(fileData);
            Toast.makeText(context, getText(R.string.toast_export_save_success), Toast.LENGTH_SHORT).show();
        } catch (IOException e) {
            e.printStackTrace();
            Toast.makeText(context, getText(R.string.toast_export_save_failed), Toast.LENGTH_SHORT).show();
        }
    }

    private void loadMainActivity() {
        Intent intent = new Intent(this, BowlStatActivity.class);
        intent.putExtra(IntentData.MAIN_ACTIVITY_OPEN_TAB_ID, IntentData.MAIN_ACTIVITY_DATA_TAB_ID);
        startActivity(intent);
    }

    private void assignViews() {
        setContentView(R.layout.activity_settings);
        btnApply = findViewById(R.id.settings_btnApply);
        btnCancel = findViewById(R.id.settings_btnCancel);
        btnExport = findViewById(R.id.settings_btnExport);
        btnImport = findViewById(R.id.settings_btnImport);
        spTheme = findViewById(R.id.settings_spTheme);
        spFdow = findViewById(R.id.settings_spFirstDayOfWeek);
    }

    private void setOnBackBehaviour() {

        getOnBackPressedDispatcher().addCallback(this, new OnBackPressedCallback(true) {
            @Override
            public void handleOnBackPressed() {
                loadMainActivity();
            }
        });
    }

    @Override
    public void onResume() {
        super.onResume();
        btnExport.setEnabled(true);
    }


}
